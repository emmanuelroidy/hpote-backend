package com.hpote.backend.commerce;

import com.hpote.backend.commerce.model.Category;
import com.hpote.backend.commerce.model.Dispute;
import com.hpote.backend.commerce.model.Business;
import com.hpote.backend.commerce.dto.OperationsDtos.*;
import com.hpote.backend.commerce.repository.*;
import com.hpote.backend.commerce.service.OperationsService;
import com.hpote.backend.common.ApiExceptionDto;
import com.hpote.backend.professional.repository.ProfessionalRepository;
import com.hpote.backend.service.repository.ServiceRequestRepository;
import com.hpote.backend.user.model.User;
import com.hpote.backend.user.model.UserRole;
import com.hpote.backend.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.ArgumentCaptor;

@ExtendWith(MockitoExtension.class)
class OperationsServiceTest {
 @Mock CategoryRepository categories;
 @Mock ProfessionalRepository professionals;
 @Mock TransportProviderRepository transportProviders;
 @Mock BusinessRepository businesses;
 @Mock DisputeRepository disputes;
 @Mock UserRepository users;
 @Mock ServiceRequestRepository serviceRequests;
 @Mock TransportRequestRepository transportRequests;
 @Mock PaymentRepository payments;
 @Mock AuditRecordRepository auditRecords;

 @InjectMocks OperationsService service;

 @Test void categoryListingIsPaged() {
  Category c=Category.builder().name("Electronics").isActive(true).build();
  c.setId("cat-1");
  Page<Category> page=new PageImpl<>(List.of(c),PageRequest.of(0,20),1);
  when(categories.findByIsActiveTrue(PageRequest.of(0,20))).thenReturn(page);

  var result=service.categories(PageRequest.of(0,20));

  assertEquals(1,result.totalElements());
  assertEquals("Electronics",result.content().get(0).name());
 }

 @Test void adminCanAddCategoryWithOptionalExistingParent() {
  User admin=User.builder().name("Admin").phone("255999").build();
  admin.setId("admin1");
  admin.setRole(UserRole.builder().name("ADMIN").build());
  Category parent=Category.builder().name("Home").isActive(true).build();
  parent.setId("parent-1");
  Category saved=Category.builder().name("Kitchen").parentId(parent.getId()).isActive(true).build();
  saved.setId("category-1");
  when(users.findByPhone("admin")).thenReturn(Optional.of(admin));
  when(categories.findByNameIgnoreCase("Kitchen")).thenReturn(Optional.empty());
  when(categories.findById(parent.getId())).thenReturn(Optional.of(parent));
  when(categories.save(any(Category.class))).thenReturn(saved);

  var result=service.createCategory("admin",new CategoryCreate(" Kitchen ",parent.getId()));

  assertEquals("Kitchen",result.name());
  assertEquals(parent.getId(),result.parentId());
  verify(auditRecords).save(any());
 }

 @Test void categoryCreationRejectsDuplicateNames() {
  User admin=User.builder().name("Admin").phone("255999").build();
  admin.setId("admin1");
  admin.setRole(UserRole.builder().name("ADMIN").build());
  when(users.findByPhone("admin")).thenReturn(Optional.of(admin));
  when(categories.findByNameIgnoreCase("Kitchen"))
   .thenReturn(Optional.of(Category.builder().name("Kitchen").isActive(true).build()));

  assertThrows(ApiExceptionDto.class,
   () -> service.createCategory("admin",new CategoryCreate("Kitchen",null)));
  verify(categories,never()).save(any(Category.class));
 }

 @Test void disputeQueueEnforcesAdmin() {
  User user=User.builder().name("Customer").phone("2551").build();
  user.setId("u1");
  user.setRole(UserRole.builder().name("NORMAL").build());
  when(users.findByPhone("customer")).thenReturn(Optional.of(user));

  assertThrows(org.springframework.security.access.AccessDeniedException.class,
   () -> service.disputes("customer",PageRequest.of(0,20)));
 }

 @Test void disputeCanBeCreatedByAuthenticatedCustomer() {
  User user=User.builder().name("Customer").phone("2551").build();
  user.setId("u1");
  when(users.findByPhone("customer")).thenReturn(Optional.of(user));
  Dispute saved=Dispute.builder().customerId("u1").subject("Damaged goods").status("OPEN").build();
  saved.setId("d1");
  when(disputes.save(any(Dispute.class))).thenReturn(saved);

  Dispute result=service.createDispute("customer",new com.hpote.backend.commerce.dto.OperationsDtos.DisputeCreate("Damaged goods","Box arrived damaged","o1"));
  assertEquals("OPEN",result.getStatus());
  assertEquals("u1",result.getCustomerId());
 }

 @Test void verificationDecisionPersistsReasonInAuditRecord() {
  User admin=User.builder().name("Admin").phone("255999").build();
  admin.setId("admin1");
  admin.setRole(UserRole.builder().name("ADMIN").build());
  Business business=Business.builder().ownerId("u1").name("Shop").status("PENDING").build();
  business.setId("b1");
  when(users.findByPhone("admin")).thenReturn(Optional.of(admin));
  when(businesses.findById("b1")).thenReturn(Optional.of(business));
  when(businesses.save(business)).thenReturn(business);

  service.decideVerification("admin","b1",new VerificationDecision("REJECT","Identity documents are incomplete"));

  ArgumentCaptor<com.hpote.backend.commerce.model.AuditRecord> audit=ArgumentCaptor.forClass(com.hpote.backend.commerce.model.AuditRecord.class);
  verify(auditRecords).save(audit.capture());
  assertEquals("admin1",audit.getValue().getActorId());
  assertEquals("BUSINESS",audit.getValue().getResourceType());
  assertEquals("b1",audit.getValue().getResourceId());
  assertTrue(audit.getValue().getDetails().contains("REJECTED"));
  assertTrue(audit.getValue().getDetails().contains("Identity documents are incomplete"));
 }

 @Test void disputeDecisionPersistsResolutionAndAudit() {
  User admin=User.builder().name("Admin").phone("255999").build();
  admin.setId("admin1");
  admin.setRole(UserRole.builder().name("ADMIN").build());
  Dispute dispute=Dispute.builder().customerId("u1").subject("Damaged goods").status("OPEN").build();
  dispute.setId("d1");
  when(users.findByPhone("admin")).thenReturn(Optional.of(admin));
  when(disputes.findById("d1")).thenReturn(Optional.of(dispute));
  when(disputes.save(dispute)).thenReturn(dispute);

  Dispute result=service.decideDispute("admin","d1",new DisputeDecision("RESOLVE","Refund approved"));

  assertEquals("RESOLVED",result.getStatus());
  assertEquals("Refund approved",result.getResolution());
  assertEquals("admin1",result.getResolvedBy());
  assertNotNull(result.getResolvedAt());
  ArgumentCaptor<com.hpote.backend.commerce.model.AuditRecord> audit=ArgumentCaptor.forClass(com.hpote.backend.commerce.model.AuditRecord.class);
  verify(auditRecords).save(audit.capture());
  assertEquals("DISPUTE",audit.getValue().getResourceType());
  assertEquals("d1",audit.getValue().getResourceId());
  assertTrue(audit.getValue().getDetails().contains("RESOLVED"));
  assertTrue(audit.getValue().getDetails().contains("Refund approved"));
 }
}
