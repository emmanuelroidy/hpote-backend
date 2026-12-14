package com.hpote.backend.commerce.service;

import com.hpote.backend.commerce.dto.OperationsDtos.*;
import com.hpote.backend.commerce.model.*;
import com.hpote.backend.commerce.repository.*;
import com.hpote.backend.common.ApiExceptionDto;
import com.hpote.backend.professional.models.ProfessionalProfile;
import com.hpote.backend.professional.repository.ProfessionalRepository;
import com.hpote.backend.service.repository.ServiceRequestRepository;
import com.hpote.backend.user.model.User;
import com.hpote.backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service @RequiredArgsConstructor
public class OperationsService {
 private final CategoryRepository categories;
 private final ProfessionalRepository professionals;
 private final TransportProviderRepository transportProviders;
 private final BusinessRepository businesses;
 private final DisputeRepository disputes;
 private final UserRepository users;
 private final ServiceRequestRepository serviceRequests;
 private final TransportRequestRepository transportRequests;
 private final PaymentRepository payments;
 private final AuditRecordRepository auditRecords;

 private User actor(String principal) {
  return users.findByEmail(principal).or(() -> users.findByPhone(principal))
   .orElseThrow(() -> new AccessDeniedException("Unknown authenticated actor"));
 }
 private void requireAdmin(User u) {
  if(u.getRole()==null || !"ADMIN".equalsIgnoreCase(u.getRole().getName())) throw new AccessDeniedException("Administrator role required");
 }

 @Transactional(readOnly=true)
 public ReportOverview overview(String principal) {
  requireAdmin(actor(principal));
  long professional=professionals.findByIsVerifiedFalse().size();
  long transport=transportProviders.findByStatus("PENDING").size();
  long business=businesses.findByStatus("PENDING").size();
  long open=disputes.findByStatusIn(List.of("OPEN","UNDER_REVIEW"),Pageable.unpaged()).getTotalElements();
  return new ReportOverview(
   users.count(),users.countByEnabled(true),businesses.count(),businesses.countByStatus("ACTIVE"),
   professional+transport+business,professional,transport,open,
   serviceRequests.count(),transportRequests.count(),payments.count());
 }

 @Transactional(readOnly=true)
 public PageResponse<CategoryView> categories(Pageable pageable) {
  Page<Category> page=categories.findByIsActiveTrue(pageable);
  return PageResponse.from(page.map(c->new CategoryView(c.getId(),c.getName(),c.getParentId(),c.getIsActive())));
 }

 @Transactional(readOnly=true)
 public PageResponse<CategoryView> adminCategories(String principal,Pageable pageable) {
  requireAdmin(actor(principal));
  return PageResponse.from(categories.findAll(pageable)
   .map(c->new CategoryView(c.getId(),c.getName(),c.getParentId(),c.getIsActive())));
 }

 @Transactional
 public CategoryView createCategory(String principal,CategoryCreate request) {
  User admin=actor(principal); requireAdmin(admin);
  String name=request.name().trim();
  if(categories.findByNameIgnoreCase(name).isPresent()) throw new ApiExceptionDto("A category with this name already exists");
  if(request.parentId()!=null&&!request.parentId().isBlank()) {
   categories.findById(request.parentId()).orElseThrow(() -> new ApiExceptionDto("Parent category not found"));
  }
  Category saved=categories.save(Category.builder().name(name)
   .parentId(request.parentId()==null||request.parentId().isBlank()?null:request.parentId())
   .isActive(true).build());
  audit(admin,"CREATE_CATEGORY","CATEGORY",saved.getId(),"ACTIVE",name);
  return new CategoryView(saved.getId(),saved.getName(),saved.getParentId(),saved.getIsActive());
 }

 @Transactional
 public CategoryView updateCategoryStatus(String principal,String id,CategoryStatusUpdate request) {
  User admin=actor(principal); requireAdmin(admin);
  Category category=categories.findById(id).orElseThrow(() -> new ApiExceptionDto("Category not found"));
  category.setIsActive(request.active());
  Category saved=categories.save(category);
  audit(admin,"UPDATE_CATEGORY_STATUS","CATEGORY",id,request.active()?"ACTIVE":"INACTIVE",saved.getName());
  return new CategoryView(saved.getId(),saved.getName(),saved.getParentId(),saved.getIsActive());
 }

 @Transactional(readOnly=true)
 public PageResponse<VerificationView> verifications(String principal,Pageable pageable) {
  requireAdmin(actor(principal));
  List<VerificationView> all=new ArrayList<>();
  professionals.findByIsVerifiedFalse().forEach(p->all.add(new VerificationView(p.getId(),"PROFESSIONAL",
   p.getUser()==null?null:p.getUser().getName(),"PENDING",p.getCreatedAt())));
  transportProviders.findByStatus("PENDING").forEach(p->all.add(new VerificationView(p.getId(),"TRANSPORT_PROVIDER",
   p.getName(),"PENDING",p.getCreatedAt())));
  businesses.findByStatus("PENDING").forEach(b->all.add(new VerificationView(b.getId(),"BUSINESS",b.getName(),"PENDING",b.getCreatedAt())));
  all.sort(Comparator.comparing(VerificationView::createdAt,Comparator.nullsLast(Comparator.reverseOrder())));
  int start=(int)Math.min((long)pageable.getPageNumber()*pageable.getPageSize(),all.size());
  int end=(int)Math.min((long)start+pageable.getPageSize(),all.size());
  List<VerificationView> content=all.subList(start,end);
  Page<VerificationView> page=new PageImpl<>(content,PageRequest.of(pageable.getPageNumber(),pageable.getPageSize()),all.size());
  return PageResponse.from(page);
 }

 @Transactional
 public VerificationView decideVerification(String principal,String id,VerificationDecision decision) {
  User admin=actor(principal); requireAdmin(admin);
  String normalized=decision.decision().trim().toUpperCase(Locale.ROOT);
  if(!Set.of("APPROVE","APPROVED","REJECT","REJECTED").contains(normalized)) throw new ApiExceptionDto("Decision must be APPROVE or REJECT");
  String outcome=normalized.startsWith("APPROVE")?"APPROVED":"REJECTED";
  Optional<ProfessionalProfile> professional=professionals.findById(id);
  if(professional.isPresent()) {
   ProfessionalProfile p=professional.get();
   p.setIsVerified(normalized.startsWith("APPROVE"));
   professionals.save(p);
   audit(admin,"VERIFY_PROFESSIONAL","PROFESSIONAL",id,outcome,decision.reason().trim());
   return new VerificationView(id,"PROFESSIONAL",p.getUser()==null?null:p.getUser().getName(),outcome,p.getCreatedAt());
  }
  Optional<TransportProvider> transport=transportProviders.findById(id);
  if(transport.isPresent()) {
   TransportProvider p=transport.get();
   p.setStatus(normalized.startsWith("APPROVE")?"ACTIVE":"REJECTED"); transportProviders.save(p);
   audit(admin,"VERIFY_TRANSPORT_PROVIDER","TRANSPORT_PROVIDER",id,outcome,decision.reason().trim());
   return new VerificationView(id,"TRANSPORT_PROVIDER",p.getName(),p.getStatus(),p.getCreatedAt());
  }
  Optional<Business> business=businesses.findById(id);
  if(business.isPresent()) {
   Business b=business.get();
   b.setStatus(normalized.startsWith("APPROVE")?"ACTIVE":"REJECTED"); businesses.save(b);
   audit(admin,"VERIFY_BUSINESS","BUSINESS",id,outcome,decision.reason().trim());
   return new VerificationView(id,"BUSINESS",b.getName(),b.getStatus(),b.getCreatedAt());
  }
  throw new ApiExceptionDto("Verification record not found");
 }

 @Transactional(readOnly=true)
 public PageResponse<Dispute> disputes(String principal,Pageable pageable) {
  requireAdmin(actor(principal));
  Page<Dispute> page=disputes.findByStatusIn(List.of("OPEN","UNDER_REVIEW"),pageable);
  return PageResponse.from(page);
 }

 @Transactional
 public Dispute createDispute(String principal,DisputeCreate r) {
  User u=actor(principal);
  return disputes.save(Dispute.builder().customerId(u.getId()).orderId(r.orderId()).subject(r.subject()).description(r.description()).status("OPEN").build());
 }

 @Transactional
 public Dispute decideDispute(String principal,String id,DisputeDecision r) {
  User admin=actor(principal); requireAdmin(admin);
  Dispute d=disputes.findById(id).orElseThrow(() -> new ApiExceptionDto("Dispute not found"));
  String normalized=r.decision().trim().toUpperCase(Locale.ROOT);
  if(!Set.of("RESOLVE","REJECT").contains(normalized)) throw new ApiExceptionDto("Decision must be RESOLVE or REJECT");
  d.setStatus(normalized.equals("RESOLVE")?"RESOLVED":"REJECTED");
  d.setResolution(r.resolution().trim());
  d.setResolvedBy(admin.getId());
  d.setResolvedAt(LocalDateTime.now());
  Dispute saved=disputes.save(d);
  audit(admin,"DECIDE_DISPUTE","DISPUTE",id,d.getStatus(),d.getResolution());
  return saved;
 }
 @Transactional(readOnly=true)
 public PageResponse<AuditView> audit(String principal,Pageable pageable) {
  requireAdmin(actor(principal));
  Page<AuditRecord> page=auditRecords.findAll(pageable);
  return PageResponse.from(page.map(a->new AuditView(a.getId(),a.getActorId(),a.getAction(),a.getResourceType(),a.getResourceId(),a.getDetails(),a.getCreatedAt())));
 }

 private void audit(User actor,String action,String resourceType,String resourceId,String outcome,String reason) {
  String details="outcome="+outcome+"; reason="+reason;
  auditRecords.save(AuditRecord.builder()
   .actorId(actor.getId()).action(action).resourceType(resourceType)
   .resourceId(resourceId).details(details).build());
 }
}
