package com.hpote.backend.commerce.service;

import com.hpote.backend.commerce.dto.CommerceDtos.*;
import com.hpote.backend.commerce.model.*;
import com.hpote.backend.commerce.repository.*;
import com.hpote.backend.common.ApiExceptionDto;
import com.hpote.backend.professional.repository.ProfessionalRepository;
import com.hpote.backend.service.models.ServiceRequest;
import com.hpote.backend.service.repository.ServiceRequestRepository;
import com.hpote.backend.service.repository.ServiceStatusRepository;
import com.hpote.backend.user.model.User;
import com.hpote.backend.user.repository.UserRepository;
import com.hpote.backend.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service @RequiredArgsConstructor
public class CommerceService {
 private final UserRepository users;
 private final UserService userService;
 private final BusinessRepository businesses;
 private final BranchRepository branches;
 private final BusinessMemberRepository members;
 private final ProductRepository products;
 private final ProductVariantRepository variants;
 private final InventoryRepository inventory;
 private final InventoryLedgerRepository ledger;
 private final CartRepository carts;
 private final CartItemRepository cartItems;
 private final ParentOrderRepository parentOrders;
 private final SellerOrderRepository sellerOrders;
 private final OrderItemRepository orderItems;
 private final TransportRequestRepository transportRequests;
 private final TransportProviderRepository transportProviders;
 private final TransportQuoteRepository transportQuotes;
 private final TransportBookingRepository transportBookings;
 private final PaymentRepository payments;
 private final PaymentWebhookRepository webhooks;
 private final AddressRepository addressRepository;
 private final VehicleRepository vehicleRepository;
 private final TransportTrackingRepository transportTrackingRepository;
 private final TransportProofRepository transportProofRepository;
 private final FulfilmentRepository fulfilmentRepository;
 private final RefundRepository refundRepository;
 private final AuditRecordRepository auditRecordRepository;
 private final ServiceListingRepository serviceListingRepository;
 private final ServiceQuoteRepository serviceQuoteRepository;
 private final ServiceBookingRepository serviceBookingRepository;
 private final ServiceRequestRepository serviceRequestRepository;
 private final ServiceStatusRepository serviceStatusRepository;
 private final ProfessionalRepository professionalRepository;

 private User actor(String principal) {
  return users.findByEmail(principal).or(() -> users.findByPhone(principal))
   .orElseThrow(() -> new AccessDeniedException("Unknown authenticated actor"));
 }
 private void manage(User actor, String businessId) {
  Business b=businesses.findById(businessId).orElseThrow(() -> new ApiExceptionDto("Business not found"));
  if (b.getOwnerId().equals(actor.getId()) || isAdmin(actor)) return;
  BusinessMember m=members.findByBusinessIdAndUserId(businessId,actor.getId())
   .orElseThrow(() -> new AccessDeniedException("No business membership"));
  if (!"ACTIVE".equals(m.getStatus())
      || !Set.of("OWNER","MANAGER").contains(m.getRole())
      || !m.getBranchIds().isEmpty()) throw new AccessDeniedException("Business-wide role required");
 }
 private void manageBranch(User actor,String businessId,String branchId,boolean write) {
  Branch branch=branches.findById(branchId).orElseThrow(() -> new ApiExceptionDto("Branch not found"));
  if (!branch.getBusinessId().equals(businessId)) throw new ApiExceptionDto("Branch does not belong to business");
  Business business=businesses.findById(businessId).orElseThrow(() -> new ApiExceptionDto("Business not found"));
  if (business.getOwnerId().equals(actor.getId()) || isAdmin(actor)) return;
  BusinessMember member=members.findByBusinessIdAndUserId(businessId,actor.getId())
      .filter(m -> "ACTIVE".equals(m.getStatus()))
      .orElseThrow(() -> new AccessDeniedException("Active business membership required"));
  boolean assigned=member.getBranchIds().isEmpty()
      ? Set.of("OWNER","MANAGER").contains(member.getRole())
      : member.getBranchIds().contains(branchId);
  boolean allowedRole=Set.of("OWNER","MANAGER").contains(member.getRole())
      || (!write && Set.of("STAFF","VIEWER").contains(member.getRole()))
      || (write && "STAFF".equals(member.getRole()));
  if (!assigned || !allowedRole) throw new AccessDeniedException("Branch permission required");
 }
 private boolean hasBranchReadAccess(User actor,SellerOrder order) {
  if(isAdmin(actor)) return true;
  Business business=businesses.findById(order.getBusinessId()).orElse(null);
  if(business==null) return false;
  if(business.getOwnerId().equals(actor.getId())) return true;
  return members.findByBusinessIdAndUserId(order.getBusinessId(),actor.getId())
      .filter(m -> "ACTIVE".equals(m.getStatus()))
      .filter(m -> Set.of("OWNER","MANAGER","STAFF","VIEWER").contains(m.getRole()))
      .filter(m -> m.getBranchIds().isEmpty()
          ? Set.of("OWNER","MANAGER").contains(m.getRole())
          : m.getBranchIds().contains(order.getBranchId()))
      .isPresent();
 }
 private boolean isAdmin(User u) { return u.hasRole("ADMIN"); }

 @Transactional public Business createBusiness(String principal, CreateBusiness r) {
  User u=actor(principal);
  userService.assignWorkspaceRole(u,"BUSINESS_OWNER");
  Business b=Business.builder().ownerId(u.getId()).name(r.name()).description(r.description()).latitude(r.latitude()).longitude(r.longitude()).status("PENDING").build();
  b=businesses.save(b);
  members.save(BusinessMember.builder().businessId(b.getId()).userId(u.getId()).role("OWNER").status("ACTIVE").build());
  return b;
 }
 public List<Business> myBusinesses(String principal) {
  User u=actor(principal);
  Set<String> ids=new HashSet<>();
  ids.addAll(businesses.findByOwnerId(u.getId()).stream().map(Business::getId).toList());
  members.findByUserIdAndStatus(u.getId(),"ACTIVE").stream().map(BusinessMember::getBusinessId).forEach(ids::add);
  return ids.stream().map(businesses::findById).flatMap(Optional::stream).toList();
 }
 public List<Branch> branches(String principal,String businessId) {
  User u=actor(principal);
  Business business=businesses.findById(businessId).orElseThrow(() -> new ApiExceptionDto("Business not found"));
  if(business.getOwnerId().equals(u.getId())||isAdmin(u)) return branches.findByBusinessId(businessId);
  BusinessMember member=members.findByBusinessIdAndUserId(businessId,u.getId())
      .filter(m -> "ACTIVE".equals(m.getStatus()))
      .orElseThrow(() -> new AccessDeniedException("No active business membership"));
  if(!Set.of("OWNER","MANAGER","STAFF","VIEWER").contains(member.getRole())) throw new AccessDeniedException("Branch access required");
  List<Branch> businessBranches=branches.findByBusinessId(businessId);
  return member.getBranchIds().isEmpty()?businessBranches:
      businessBranches.stream().filter(branch -> member.getBranchIds().contains(branch.getId())).toList();
 }
 public List<Product> products(String principal,String businessId) {
  User u=actor(principal);
  Business business=businesses.findById(businessId).orElseThrow(() -> new ApiExceptionDto("Business not found"));
  if(!business.getOwnerId().equals(u.getId())&&!isAdmin(u)) {
   members.findByBusinessIdAndUserId(businessId,u.getId())
       .filter(m -> "ACTIVE".equals(m.getStatus())&&Set.of("OWNER","MANAGER","STAFF","VIEWER").contains(m.getRole()))
       .orElseThrow(() -> new AccessDeniedException("Business membership required"));
  }
  return products.findByBusinessId(businessId);
 }
 public List<ProductVariant> productVariants(String principal,String productId) {
  Product product=products.findById(productId).orElseThrow(() -> new ApiExceptionDto("Product not found"));
  manage(actor(principal),product.getBusinessId());
  return variants.findByProductId(productId);
 }
 public List<SellerOrder> sellerOrders(String principal) {
  List<String> businessIds=myBusinesses(principal).stream().map(Business::getId).toList();
  if(businessIds.isEmpty()) return List.of();
  User u=actor(principal);
  return sellerOrders.findByBusinessIdIn(businessIds).stream().filter(order -> hasBranchReadAccess(u,order)).toList();
 }
 public List<Map<String,Object>> workspaces(String principal) {
  User u=actor(principal);
  List<Map<String,Object>> result=new ArrayList<>();
  Map<String,Object> personal=new LinkedHashMap<>();
  personal.put("id","personal-"+u.getId()); personal.put("type","PERSONAL"); personal.put("name","Personal"); personal.put("role","CUSTOMER");
  result.add(personal);
  if(u.hasRole("PROFESSIONAL")) {
   Map<String,Object> professional=new LinkedHashMap<>();
   professional.put("id","professional-"+u.getId()); professional.put("type","PROFESSIONAL"); professional.put("name","Professional"); professional.put("role","PROVIDER");
   result.add(professional);
  }
  if(u.hasRole("TRANSPORT_PROVIDER")
   ||transportProviders.findByUserId(u.getId()).isPresent()) {
   Map<String,Object> transport=new LinkedHashMap<>();
   transport.put("id","transport-"+u.getId()); transport.put("type","TRANSPORT"); transport.put("name","Transport provider"); transport.put("role","TRANSPORT_PROVIDER");
   result.add(transport);
  }
  if(u.hasRole("BUSINESS_OWNER")
   &&result.stream().noneMatch(w->"BUSINESS".equals(w.get("type")))) {
   Map<String,Object> businessOwner=new LinkedHashMap<>();
   businessOwner.put("id","business-owner-"+u.getId()); businessOwner.put("type","BUSINESS_OWNER"); businessOwner.put("name","Business owner"); businessOwner.put("role","BUSINESS_OWNER");
   result.add(businessOwner);
  }
  for(Business b:myBusinesses(principal)) {
   Map<String,Object> workspace=new LinkedHashMap<>();
   workspace.put("id",b.getId()); workspace.put("type","BUSINESS"); workspace.put("name",b.getName()); workspace.put("role",b.getOwnerId().equals(u.getId())?"OWNER":"MEMBER");
   result.add(workspace);
  }
  return result;
 }
 @Transactional public Branch createBranch(String principal,String businessId,CreateBranch r) {
  User u=actor(principal); manage(u,businessId);
  return branches.save(Branch.builder().businessId(businessId).name(r.name()).address(r.address()).latitude(r.latitude()).longitude(r.longitude()).status("ACTIVE").build());
 }
 public List<BusinessMember> members(String principal,String businessId) { manage(actor(principal),businessId); return members.findByBusinessId(businessId); }
 @Transactional public BusinessMember invite(String principal,String businessId,MemberRequest r) {
  User actor=actor(principal); manage(actor,businessId);
  String role=r.role().toUpperCase(Locale.ROOT);
  if (!Set.of("OWNER","MANAGER","STAFF","VIEWER").contains(role)) throw new ApiExceptionDto("Invalid business role");
  if(role.equals("OWNER")) {
   Business ownerBusiness=businesses.findById(businessId).orElseThrow(() -> new ApiExceptionDto("Business not found"));
   if(!ownerBusiness.getOwnerId().equals(actor.getId())&&!isAdmin(actor)) throw new ApiExceptionDto("Only the business owner or admin may grant OWNER");
  }
  User invitee=users.findByEmail(r.email()).or(() -> users.findByPhone(r.email()))
      .orElseThrow(() -> new ApiExceptionDto("Register this user before inviting them"));
  Set<String> assignedBranches=r.branchIds()==null?Set.of():new HashSet<>(r.branchIds());
  if(assignedBranches.size()!=(r.branchIds()==null?0:r.branchIds().size())) throw new ApiExceptionDto("Duplicate branch assignments are not allowed");
  if(Set.of("STAFF","VIEWER").contains(role)&&assignedBranches.isEmpty()) throw new ApiExceptionDto("Select at least one branch for this role");
  for(String branchId:assignedBranches) {
   Branch branch=branches.findById(branchId).orElseThrow(() -> new ApiExceptionDto("Branch not found"));
   if(!branch.getBusinessId().equals(businessId)) throw new ApiExceptionDto("Branch does not belong to business");
  }
  if (members.findByBusinessIdAndUserId(businessId,invitee.getId()).isPresent()) throw new ApiExceptionDto("Member already exists");
  return members.save(BusinessMember.builder().businessId(businessId).userId(invitee.getId()).role(role).status("INVITED").branchIds(assignedBranches).build());
 }
 public List<Map<String,Object>> myInvitations(String principal) {
  return members.findByUserIdAndStatus(actor(principal).getId(),"INVITED").stream().map(invitation -> {
   Business business=businesses.findById(invitation.getBusinessId())
       .orElseThrow(() -> new ApiExceptionDto("Inviting business no longer exists"));
   return Map.<String,Object>of("id",invitation.getId(),"businessId",business.getId(),
       "businessName",business.getName(),"role",invitation.getRole(),"branchIds",invitation.getBranchIds());
  }).toList();
 }
 @Transactional public BusinessMember acceptInvitation(String principal,String memberId) {
  User u=actor(principal);
  BusinessMember invitation=members.findById(memberId).orElseThrow(() -> new ApiExceptionDto("Invitation not found"));
  if(!invitation.getUserId().equals(u.getId())) throw new AccessDeniedException("This invitation belongs to another user");
  if(!"INVITED".equals(invitation.getStatus())) throw new ApiExceptionDto("Invitation is no longer pending");
  invitation.setStatus("ACTIVE");
  return members.save(invitation);
 }
 @Transactional public Product createProduct(String principal,String businessId,CreateProduct r) {
  manage(actor(principal),businessId);
  return products.save(Product.builder().businessId(businessId).categoryId(r.categoryId()).name(r.name()).description(r.description()).status("ACTIVE").build());
 }
 @Transactional public ProductVariant createVariant(String principal,String productId,CreateVariant r) {
  Product p=products.findById(productId).orElseThrow(() -> new ApiExceptionDto("Product not found"));
  manage(actor(principal),p.getBusinessId());
  return variants.save(ProductVariant.builder().productId(productId).name(r.name()).sku(r.sku()).price(r.price()).currency(r.currency().toUpperCase()).status("ACTIVE").build());
 }
 @Transactional public Inventory adjust(String principal,String branchId,String variantId,Adjustment r) {
  Branch b=branches.findById(branchId).orElseThrow(() -> new ApiExceptionDto("Branch not found"));
  User u=actor(principal); manageBranch(u,b.getBusinessId(),branchId,true);
  if (r.delta().compareTo(BigDecimal.ZERO)==0) throw new ApiExceptionDto("Adjustment must be non-zero");
  Inventory i=inventory.findByBranchIdAndVariantIdForUpdate(branchId,variantId).orElseGet(() -> Inventory.builder().branchId(branchId).variantId(variantId).quantity(BigDecimal.ZERO).build());
  BigDecimal balance=i.getQuantity().add(r.delta());
  if (balance.compareTo(BigDecimal.ZERO)<0) throw new ApiExceptionDto("Insufficient stock");
  i.setQuantity(balance); i=inventory.save(i);
  ledger.save(InventoryLedger.builder().inventoryId(i.getId()).actorId(u.getId()).delta(r.delta()).balanceAfter(balance).reason(r.reason()).build());
  return i;
 }
 public List<Inventory> inventory(String principal,String branchId) {
  Branch b=branches.findById(branchId).orElseThrow(() -> new ApiExceptionDto("Branch not found"));
  User actor=actor(principal); manageBranch(actor,b.getBusinessId(),branchId,false); return inventory.findByBranchId(branchId);
 }
 @Transactional public CartItem addCart(String principal,CartItemRequest r) {
  User u=actor(principal);
  Cart c=carts.findByUserIdAndStatus(u.getId(),"ACTIVE").orElseGet(() -> carts.save(Cart.builder().userId(u.getId()).currency("TZS").status("ACTIVE").build()));
  if (!inventory.findByBranchIdAndVariantId(r.branchId(),r.variantId()).filter(i->i.getQuantity().compareTo(r.quantity())>=0).isPresent()) throw new ApiExceptionDto("Insufficient stock");
  return cartItems.save(CartItem.builder().cartId(c.getId()).branchId(r.branchId()).variantId(r.variantId()).quantity(r.quantity()).build());
 }
 @Transactional public CartItem updateCartItem(String principal,String itemId,BigDecimal quantity) {
  User u=actor(principal);
  CartItem item=cartItems.findById(itemId).orElseThrow(() -> new ApiExceptionDto("Cart item not found"));
  Cart cart=carts.findById(item.getCartId()).orElseThrow(() -> new ApiExceptionDto("Cart not found"));
  if(!cart.getUserId().equals(u.getId())) throw new AccessDeniedException("Cart not owned by actor");
  if(quantity.compareTo(BigDecimal.ZERO)<=0) throw new ApiExceptionDto("Quantity must be positive");
  if(!inventory.findByBranchIdAndVariantId(item.getBranchId(),item.getVariantId()).filter(i->i.getQuantity().compareTo(quantity)>=0).isPresent()) throw new ApiExceptionDto("Insufficient stock");
  item.setQuantity(quantity); return cartItems.save(item);
 }
 @Transactional public void removeCartItem(String principal,String itemId) {
  User u=actor(principal);
  CartItem item=cartItems.findById(itemId).orElseThrow(() -> new ApiExceptionDto("Cart item not found"));
  Cart cart=carts.findById(item.getCartId()).orElseThrow(() -> new ApiExceptionDto("Cart not found"));
  if(!cart.getUserId().equals(u.getId())) throw new AccessDeniedException("Cart not owned by actor");
  cartItems.delete(item);
 }
 @Transactional public ParentOrder checkout(String principal,CheckoutRequest r,String idem) {
  User u=actor(principal);
  if (r.cartId()==null) throw new ApiExceptionDto("cartId is required");
  if (idem!=null) {
   Optional<ParentOrder> existing=parentOrders.findByCustomerIdAndIdempotencyKey(u.getId(),idem);
   if(existing.isPresent()) return existing.get();
  }
  Cart c=carts.findById(r.cartId()).orElseThrow(() -> new ApiExceptionDto("Cart not found"));
  if (!c.getUserId().equals(u.getId())) throw new AccessDeniedException("Cart not owned by actor");
  List<CartItem> items=cartItems.findByCartId(c.getId()).stream()
   .sorted(Comparator.comparing(CartItem::getBranchId).thenComparing(CartItem::getVariantId))
   .toList();
  if(items.isEmpty()) throw new ApiExceptionDto("Cart is empty");
  Map<String,List<CartItem>> byBranch=new LinkedHashMap<>();
  items.forEach(i->byBranch.computeIfAbsent(i.getBranchId(),k->new ArrayList<>()).add(i));
  ParentOrder po=parentOrders.save(ParentOrder.builder().customerId(u.getId()).currency(r.currency().toUpperCase()).total(BigDecimal.ZERO).status("CREATED").deliveryAddressId(r.deliveryAddressId()).idempotencyKey(idem).build());
  BigDecimal grand=BigDecimal.ZERO;
  for (var entry:byBranch.entrySet()) {
   Branch b=branches.findById(entry.getKey()).orElseThrow(() -> new ApiExceptionDto("Branch not found"));
   SellerOrder so=sellerOrders.save(SellerOrder.builder().parentOrderId(po.getId()).businessId(b.getBusinessId()).branchId(b.getId()).status("PENDING_ACCEPTANCE").currency(po.getCurrency()).subtotal(BigDecimal.ZERO).build());
   BigDecimal subtotal=BigDecimal.ZERO;
   for(CartItem ci:entry.getValue()) {
    Inventory inv=inventory.findByBranchIdAndVariantIdForUpdate(ci.getBranchId(),ci.getVariantId()).orElseThrow(() -> new ApiExceptionDto("Inventory missing"));
    if(inv.getQuantity().compareTo(ci.getQuantity())<0) throw new ApiExceptionDto("Insufficient stock");
    ProductVariant v=variants.findById(ci.getVariantId()).orElseThrow(() -> new ApiExceptionDto("Variant not found"));
    if(!v.getCurrency().equalsIgnoreCase(po.getCurrency())) throw new ApiExceptionDto("Currency mismatch");
    BigDecimal line=v.getPrice().multiply(ci.getQuantity());
    subtotal=subtotal.add(line);
    inv.setQuantity(inv.getQuantity().subtract(ci.getQuantity())); inventory.save(inv);
    ledger.save(InventoryLedger.builder().inventoryId(inv.getId()).actorId(u.getId()).delta(ci.getQuantity().negate()).balanceAfter(inv.getQuantity()).reason("CHECKOUT").build());
    orderItems.save(OrderItem.builder().sellerOrderId(so.getId()).variantId(v.getId()).quantity(ci.getQuantity()).unitPrice(v.getPrice()).build());
   }
   so.setSubtotal(subtotal); sellerOrders.save(so); grand=grand.add(subtotal);
  }
  po.setTotal(grand); po=parentOrders.save(po); c.setStatus("CHECKED_OUT"); carts.save(c); return po;
 }
 public List<ParentOrder> orders(String principal) { User u=actor(principal); return parentOrders.findByCustomerId(u.getId()); }
 @Transactional public SellerOrder sellerTransition(String principal,String id,String action,String reason) {
  SellerOrder so=sellerOrders.findById(id).orElseThrow(() -> new ApiExceptionDto("Seller order not found"));
  manageBranch(actor(principal),so.getBusinessId(),so.getBranchId(),true);
  String next=so.getStatus();
  if("accept".equals(action)&&next.equals("PENDING_ACCEPTANCE")) next="ACCEPTED";
  else if("reject".equals(action)&&next.equals("PENDING_ACCEPTANCE")) next="REJECTED";
  else if("ready".equals(action)&&next.equals("ACCEPTED")) next="READY";
  else throw new ApiExceptionDto("Invalid seller order state transition");
  so.setStatus(next); return sellerOrders.save(so);
 }

 @Transactional public TransportRequest createTransport(String principal,TransportRequestDto r) {
  return transportRequests.save(TransportRequest.builder().customerId(actor(principal).getId()).cargo(r.cargo()).pickupAddress(r.pickupAddress()).pickupLat(r.pickupLat()).pickupLng(r.pickupLng()).dropoffAddress(r.dropoffAddress()).dropoffLat(r.dropoffLat()).dropoffLng(r.dropoffLng()).status("OPEN").build());
 }
 @Transactional public TransportProvider registerTransportProvider(String principal,String name) {
  User u=actor(principal);
  if(isAdmin(u)) throw new ApiExceptionDto("Administrator accounts cannot register as transport providers");
  userService.assignWorkspaceRole(u,"TRANSPORT_PROVIDER");
  return transportProviders.findByUserId(u.getId()).orElseGet(() ->
   transportProviders.save(TransportProvider.builder().userId(u.getId()).name(name).status("PENDING").build()));
 }
 public TransportProvider transportProviderDetails(String principal) {
  return transportProviders.findByUserId(actor(principal).getId()).orElseThrow(() -> new ApiExceptionDto("Transport provider profile not found"));
 }
 public List<TransportRequest> availableTransport(String principal) {
  TransportProvider provider=transportProviders.findByUserId(actor(principal).getId())
   .orElseThrow(() -> new ApiExceptionDto("Transport provider profile required"));
  if(!"ACTIVE".equalsIgnoreCase(provider.getStatus())) throw new ApiExceptionDto("Transport provider verification is pending");
  return transportRequests.findByStatus("OPEN");
 }
 public List<TransportRequest> myTransportRequests(String principal) {
  return transportRequests.findByCustomerId(actor(principal).getId());
 }
 @Transactional(readOnly=true) public List<TransportQuote> transportQuotesForCustomer(String principal,String requestId) {
  User u=actor(principal);
  TransportRequest request=transportRequests.findById(requestId).orElseThrow(() -> new ApiExceptionDto("Transport request not found"));
  if(!request.getCustomerId().equals(u.getId())) throw new AccessDeniedException("Only the customer who created the request may view its quotes");
  return transportQuotes.findByRequestId(requestId);
 }
 public List<TransportBooking> transportBookings(String principal) {
  User u=actor(principal);
  List<TransportBooking> result=new ArrayList<>(transportBookings.findByCustomerId(u.getId()));
  transportProviders.findByUserId(u.getId()).ifPresent(provider ->
   result.addAll(transportBookings.findByProviderId(provider.getId())));
  return result;
 }
 @Transactional public TransportQuote quoteTransport(String principal,TransportQuoteDto r) {
  TransportProvider p=transportProviders.findByUserId(actor(principal).getId()).orElseThrow(() -> new ApiExceptionDto("Transport provider profile required"));
  if(!p.getStatus().equals("ACTIVE")) throw new ApiExceptionDto("Provider not active");
  TransportRequest tr=transportRequests.findById(r.requestId()).orElseThrow(() -> new ApiExceptionDto("Request not found"));
  if(!tr.getStatus().equals("OPEN")) throw new ApiExceptionDto("Request is closed");
  return transportQuotes.save(TransportQuote.builder().requestId(tr.getId()).providerId(p.getId()).amount(r.amount()).currency(r.currency().toUpperCase()).status("PENDING").build());
 }
 @Transactional public TransportBooking acceptTransportQuote(String principal,String quoteId) {
  TransportQuote q=transportQuotes.findById(quoteId).orElseThrow(() -> new ApiExceptionDto("Quote not found"));
  TransportRequest tr=transportRequests.findById(q.getRequestId()).orElseThrow(() -> new ApiExceptionDto("Request not found"));
  if(!tr.getCustomerId().equals(actor(principal).getId())) throw new AccessDeniedException("Request not owned by actor");
  if(!q.getStatus().equals("PENDING")) throw new ApiExceptionDto("Quote is not pending");
  q.setStatus("ACCEPTED"); transportQuotes.save(q); tr.setStatus("BOOKED"); transportRequests.save(tr);
  return transportBookings.save(TransportBooking.builder().requestId(tr.getId()).quoteId(q.getId()).providerId(q.getProviderId()).customerId(tr.getCustomerId()).status("BOOKED").build());
 }
 @Transactional public Payment initiatePayment(String principal,PaymentRequest r,String idem) {
  User u=actor(principal); if(idem!=null){Optional<Payment> e=payments.findByCustomerIdAndIdempotencyKey(u.getId(),idem);if(e.isPresent())return e.get();}
  return payments.save(Payment.builder().orderId(r.orderId()).customerId(u.getId()).provider(r.provider()).amount(r.amount()).currency(r.currency().toUpperCase()).status("INITIATED").idempotencyKey(idem).build());
 }
 @Transactional public PaymentWebhook webhook(String provider,String key,String payload) {
  Optional<PaymentWebhook> existing=webhooks.findByProviderAndIdempotencyKey(provider,key);
  if(existing.isPresent()) return existing.get();
  PaymentWebhook w=webhooks.save(PaymentWebhook.builder().provider(provider).idempotencyKey(key).payload(payload).status("RECEIVED").build());
  w.setStatus("PROCESSED"); return webhooks.save(w);
 }

 @Transactional public Address createAddress(String principal,AddressRequest r) {
  return addressRepository.save(Address.builder().userId(actor(principal).getId()).label(r.label()).address(r.address()).latitude(r.latitude()).longitude(r.longitude()).build());
 }
 public List<Address> addresses(String principal) { return addressRepository.findByUserId(actor(principal).getId()); }
 @Transactional public void deleteAddress(String principal,String id) {
  Address a=addressRepository.findById(id).orElseThrow(() -> new ApiExceptionDto("Address not found"));
  if(!a.getUserId().equals(actor(principal).getId())) throw new AccessDeniedException("Address not owned by actor");
  addressRepository.delete(a);
 }

 public Business businessDetails(String principal,String id) {
  User u=actor(principal); Business b=businesses.findById(id).orElseThrow(() -> new ApiExceptionDto("Business not found"));
  if(!b.getStatus().equals("ACTIVE")&&!b.getOwnerId().equals(u.getId())&&!isAdmin(u)) throw new ApiExceptionDto("Business not available");
  if(!b.getStatus().equals("ACTIVE")) manage(u,id);
  return b;
 }
 public Business publicBusinessDetails(String id) {
  Business b=businesses.findById(id).orElseThrow(() -> new ApiExceptionDto("Business not found"));
  if(!"ACTIVE".equals(b.getStatus())) throw new ApiExceptionDto("Business not available");
  return b;
 }
 @Transactional public Business updateBusiness(String principal,String id,CreateBusiness r) {
  User u=actor(principal); manage(u,id);
  Business b=businesses.findById(id).orElseThrow(() -> new ApiExceptionDto("Business not found"));
  b.setName(r.name()); b.setDescription(r.description()); b.setLatitude(r.latitude()); b.setLongitude(r.longitude());
  audit(u,"UPDATE","BUSINESS",id,r.name()); return businesses.save(b);
 }
 @Transactional public BusinessMember updateMember(String principal,String businessId,String memberId,String role,String status) {
  return updateMember(principal,businessId,memberId,role,status,null);
 }
 @Transactional public BusinessMember updateMember(String principal,String businessId,String memberId,String role,String status,List<String> branchIds) {
  User actor=actor(principal); manage(actor,businessId);
  BusinessMember m=members.findById(memberId).orElseThrow(() -> new ApiExceptionDto("Member not found"));
  if(!m.getBusinessId().equals(businessId)) throw new ApiExceptionDto("Member does not belong to business");
  if(role!=null) {
  if(!Set.of("OWNER","MANAGER","STAFF","VIEWER").contains(role.toUpperCase(Locale.ROOT))) throw new ApiExceptionDto("Invalid business role");
  if(role.equalsIgnoreCase("OWNER")) {
   Business ownerBusiness=businesses.findById(businessId).orElseThrow(() -> new ApiExceptionDto("Business not found"));
   if(!ownerBusiness.getOwnerId().equals(actor.getId())&&!isAdmin(actor)) throw new ApiExceptionDto("Only the business owner or admin may grant OWNER");
  }
  m.setRole(role.toUpperCase(Locale.ROOT));
  }
  if(status!=null) {
  if(!Set.of("ACTIVE","INVITED","SUSPENDED").contains(status.toUpperCase(Locale.ROOT))) throw new ApiExceptionDto("Invalid member status");
  m.setStatus(status.toUpperCase(Locale.ROOT));
  }
  if(branchIds!=null || role!=null) {
   Set<String> assigned=branchIds==null?new HashSet<>(m.getBranchIds()):new HashSet<>(branchIds);
   if(branchIds!=null&&assigned.size()!=branchIds.size()) throw new ApiExceptionDto("Duplicate branch assignments are not allowed");
   String effectiveRole=role==null?m.getRole():role.toUpperCase(Locale.ROOT);
   if(Set.of("STAFF","VIEWER").contains(effectiveRole)&&assigned.isEmpty()) throw new ApiExceptionDto("Select at least one branch for this role");
   for(String branchId:assigned) {
    Branch branch=branches.findById(branchId).orElseThrow(() -> new ApiExceptionDto("Branch not found"));
    if(!branch.getBusinessId().equals(businessId)) throw new ApiExceptionDto("Branch does not belong to business");
   }
   m.setBranchIds(assigned);
  }
  audit(actor(principal),"UPDATE_MEMBER","BUSINESS_MEMBER",memberId,m.getRole()+"/"+m.getStatus());
  return members.save(m);
 }

 public Product productDetails(String principal,String id) {
  Product p=products.findById(id).orElseThrow(() -> new ApiExceptionDto("Product not found"));
  Business business=businesses.findById(p.getBusinessId()).orElseThrow(() -> new ApiExceptionDto("Business not found"));
  if(!"ACTIVE".equals(p.getStatus())||!"ACTIVE".equals(business.getStatus())) manage(actor(principal),p.getBusinessId());
  return p;
 }
 @Transactional public Product updateProduct(String principal,String id,CreateProduct r) {
  Product p=products.findById(id).orElseThrow(() -> new ApiExceptionDto("Product not found"));
  manage(actor(principal),p.getBusinessId());
  p.setName(r.name()); p.setDescription(r.description()); p.setCategoryId(r.categoryId());
  audit(actor(principal),"UPDATE","PRODUCT",id,r.name()); return products.save(p);
 }
 public List<Product> productsByBusiness(String principal,String businessId) {
  return products(principal,businessId);
 }
 public List<CartItem> cartItems(String principal) {
  User u=actor(principal);
  Cart c=carts.findByUserIdAndStatus(u.getId(),"ACTIVE").orElse(null);
  return c==null?List.of():cartItems.findByCartId(c.getId());
 }
 public Map<String,Object> marketplaceSearch(String query,String categoryId,Double latitude,Double longitude,
     Double radiusKm,int page,int size,BigDecimal minPrice,BigDecimal maxPrice) {
  if(page<0||size<1||size>100) throw new ApiExceptionDto("Page must be non-negative and size must be between 1 and 100");
  if((latitude==null)!=(longitude==null)) throw new ApiExceptionDto("Latitude and longitude must be provided together");
  if(latitude!=null&&(latitude < -90||latitude > 90||longitude < -180||longitude > 180)) throw new ApiExceptionDto("Invalid search coordinates");
  if(radiusKm!=null&&(radiusKm<=0||radiusKm>500)) throw new ApiExceptionDto("Search radius must be between 0 and 500 km");
  if(minPrice!=null&&maxPrice!=null&&minPrice.compareTo(maxPrice)>0) throw new ApiExceptionDto("Minimum price cannot exceed maximum price");

  String q=query==null?"":query.trim().toLowerCase(Locale.ROOT);
  Map<String,Business> businessById=businesses.findAll().stream()
      .collect(Collectors.toMap(Business::getId,business->business,(a,b)->a));
  Map<String,Branch> branchById=branches.findAll().stream()
      .collect(Collectors.toMap(Branch::getId,branch->branch,(a,b)->a));
  Map<String,List<ProductVariant>> variantsByProduct=variants.findAll().stream()
      .filter(variant -> "ACTIVE".equalsIgnoreCase(variant.getStatus()))
      .collect(Collectors.groupingBy(ProductVariant::getProductId));
  Map<String,List<Inventory>> inventoryByVariant=inventory.findAll().stream()
      .filter(stock -> stock.getQuantity().compareTo(BigDecimal.ZERO)>0)
      .collect(Collectors.groupingBy(Inventory::getVariantId));

  List<Map<String,Object>> results=new ArrayList<>();
  for(Product product:products.findAll()) {
   if(!"ACTIVE".equalsIgnoreCase(product.getStatus())) continue;
   if(categoryId!=null&&!categoryId.equals(product.getCategoryId())) continue;
   if(!q.isEmpty()&&!product.getName().toLowerCase(Locale.ROOT).contains(q)
       &&!(product.getDescription()!=null&&product.getDescription().toLowerCase(Locale.ROOT).contains(q))) continue;
   Business business=businessById.get(product.getBusinessId());
   if(business==null||!"ACTIVE".equalsIgnoreCase(business.getStatus())) continue;
   for(ProductVariant variant:variantsByProduct.getOrDefault(product.getId(),List.of())) {
    if(minPrice!=null&&variant.getPrice().compareTo(minPrice)<0) continue;
    if(maxPrice!=null&&variant.getPrice().compareTo(maxPrice)>0) continue;
    for(Inventory stock:inventoryByVariant.getOrDefault(variant.getId(),List.of())) {
     Branch branch=branchById.get(stock.getBranchId());
     if(branch==null||!"ACTIVE".equalsIgnoreCase(branch.getStatus())
         ||!business.getId().equals(branch.getBusinessId())) continue;
     Double distance=latitude==null||branch.getLatitude()==null||branch.getLongitude()==null
         ?null:distanceKm(latitude,longitude,branch.getLatitude(),branch.getLongitude());
     if(radiusKm!=null&&(distance==null||distance>radiusKm)) continue;
     Map<String,Object> item=new LinkedHashMap<>();
     item.put("id",variant.getId()); item.put("productId",product.getId());
     item.put("variantId",variant.getId()); item.put("branchId",branch.getId());
     item.put("title",product.getName()); item.put("name",product.getName());
     item.put("variantName",variant.getName()); item.put("businessId",business.getId());
     item.put("businessName",business.getName()); item.put("categoryId",product.getCategoryId());
     item.put("description",product.getDescription()); item.put("price",variant.getPrice());
     item.put("currency",variant.getCurrency()); item.put("availableQuantity",stock.getQuantity());
     if(distance!=null) item.put("distanceKm",distance);
     results.add(item);
    }
   }
  }
  Comparator<Map<String,Object>> sort=Comparator
      .comparing((Map<String,Object> item)->item.get("title").toString(),String.CASE_INSENSITIVE_ORDER)
      .thenComparing(item->item.get("variantId").toString())
      .thenComparing(item->item.get("branchId").toString());
  if(latitude!=null) sort=Comparator
      .comparing((Map<String,Object> item)->(Double)item.getOrDefault("distanceKm",Double.MAX_VALUE))
      .thenComparing(sort);
  results.sort(sort);
  long total=results.size();
  int from=(int)Math.min((long)page*size,results.size());
  int to=Math.min(from+size,results.size());
  return Map.of("content",results.subList(from,to),"page",page,"size",size,"totalElements",total,
      "totalPages",(int)Math.ceil((double)total/size));
 }
 private double distanceKm(double latitude1,double longitude1,double latitude2,double longitude2) {
  double dLat=Math.toRadians(latitude2-latitude1);
  double dLon=Math.toRadians(longitude2-longitude1);
  double a=Math.sin(dLat/2)*Math.sin(dLat/2)
      +Math.cos(Math.toRadians(latitude1))*Math.cos(Math.toRadians(latitude2))
      *Math.sin(dLon/2)*Math.sin(dLon/2);
  return 6371*2*Math.atan2(Math.sqrt(a),Math.sqrt(1-a));
 }
 public Map<String,Object> parentOrderDetails(String principal,String id) {
  User u=actor(principal); ParentOrder po=parentOrders.findById(id).orElseThrow(() -> new ApiExceptionDto("Order not found"));
  if(!po.getCustomerId().equals(u.getId())&&!isAdmin(u)) throw new AccessDeniedException("Order not owned by actor");
  List<Map<String,Object>> seller=sellerOrders.findByParentOrderId(id).stream().map(s->{
   Map<String,Object> m=new LinkedHashMap<>(); m.put("id",s.getId()); m.put("businessId",s.getBusinessId()); m.put("branchId",s.getBranchId()); m.put("status",s.getStatus()); m.put("subtotal",s.getSubtotal()); m.put("currency",s.getCurrency()); return m;
  }).collect(Collectors.toList());
  return Map.of("id",po.getId(),"customerId",po.getCustomerId(),"total",po.getTotal(),"currency",po.getCurrency(),"status",po.getStatus(),"sellerOrders",seller);
 }
 public Map<String,Object> sellerOrderDetails(String principal,String id) {
  SellerOrder s=sellerOrders.findById(id).orElseThrow(() -> new ApiExceptionDto("Seller order not found"));
  ParentOrder parent=parentOrders.findById(s.getParentOrderId()).orElseThrow(() -> new ApiExceptionDto("Parent order not found"));
  User u=actor(principal);
  if(!parent.getCustomerId().equals(u.getId())&&!isAdmin(u)) {
  manageBranch(u,s.getBusinessId(),s.getBranchId(),false);
  }
  List<Map<String,Object>> items=orderItems.findBySellerOrderId(id).stream().map(i->{
   Map<String,Object> m=new LinkedHashMap<>(); m.put("id",i.getId()); m.put("variantId",i.getVariantId()); m.put("quantity",i.getQuantity()); m.put("unitPrice",i.getUnitPrice()); return m;
  }).collect(Collectors.toList());
  return Map.of("id",s.getId(),"parentOrderId",s.getParentOrderId(),"businessId",s.getBusinessId(),"branchId",s.getBranchId(),"status",s.getStatus(),"subtotal",s.getSubtotal(),"currency",s.getCurrency(),"items",items);
 }
 @Transactional public Fulfilment fulfilment(String principal,String sellerOrderId,FulfilmentRequest r) {
  SellerOrder s=sellerOrders.findById(sellerOrderId).orElseThrow(() -> new ApiExceptionDto("Seller order not found"));
  manageBranch(actor(principal),s.getBusinessId(),s.getBranchId(),true);
  if(!Set.of("PICKUP","SELLER_DELIVERY","TRANSPORT").contains(r.method().toUpperCase(Locale.ROOT))) throw new ApiExceptionDto("Invalid fulfilment method");
  if(!Set.of("ACCEPTED","READY").contains(s.getStatus())) throw new ApiExceptionDto("Seller order is not ready for fulfilment");
  Fulfilment f=Fulfilment.builder().sellerOrderId(sellerOrderId).method(r.method().toUpperCase(Locale.ROOT)).transportBookingId(r.transportBookingId()).status("REQUESTED").build();
  audit(actor(principal),"CREATE_FULFILMENT","SELLER_ORDER",sellerOrderId,r.method()); return fulfilmentRepository.save(f);
 }
 @Transactional public Fulfilment dispatch(String principal,String fulfilmentId) {
  Fulfilment f=fulfilmentRepository.findById(fulfilmentId).orElseThrow(() -> new ApiExceptionDto("Fulfilment not found"));
  SellerOrder s=sellerOrders.findById(f.getSellerOrderId()).orElseThrow(() -> new ApiExceptionDto("Seller order not found"));
  manageBranch(actor(principal),s.getBusinessId(),s.getBranchId(),true);
  if(!f.getStatus().equals("REQUESTED")) throw new ApiExceptionDto("Invalid fulfilment state transition");
  f.setStatus("DISPATCHED"); s.setStatus("DISPATCHED"); sellerOrders.save(s);
  audit(actor(principal),"DISPATCH","FULFILMENT",fulfilmentId,"DISPATCHED"); return fulfilmentRepository.save(f);
 }

 @Transactional public Vehicle registerVehicle(String principal,VehicleRequest r) {
  TransportProvider p=transportProviders.findByUserId(actor(principal).getId()).orElseThrow(() -> new ApiExceptionDto("Transport provider profile required"));
  Vehicle v=Vehicle.builder().providerId(p.getId()).registrationNumber(r.registrationNumber()).vehicleType(r.vehicleType()).capacity(r.capacity()).status("PENDING").build();
  audit(actor(principal),"REGISTER_VEHICLE","TRANSPORT_PROVIDER",p.getId(),r.registrationNumber()); return vehicleRepository.save(v);
 }
 public List<Vehicle> vehicles(String principal) {
  TransportProvider p=transportProviders.findByUserId(actor(principal).getId()).orElseThrow(() -> new ApiExceptionDto("Transport provider profile required"));
  return vehicleRepository.findByProviderId(p.getId());
 }
 public Map<String,Object> transportBookingDetails(String principal,String id) {
  TransportBooking b=transportBookings.findById(id).orElseThrow(() -> new ApiExceptionDto("Booking not found"));
  User u=actor(principal); TransportProvider p=transportProviders.findById(b.getProviderId()).orElse(null);
  if(!b.getCustomerId().equals(u.getId())&&(p==null||!p.getUserId().equals(u.getId()))&&!isAdmin(u)) throw new AccessDeniedException("Booking not accessible");
  return Map.of("id",b.getId(),"requestId",b.getRequestId(),"quoteId",b.getQuoteId(),"providerId",b.getProviderId(),"customerId",b.getCustomerId(),"status",b.getStatus());
 }
 @Transactional public TransportTracking addTracking(String principal,String bookingId,TrackingRequest r) {
  TransportBooking b=transportBookings.findById(bookingId).orElseThrow(() -> new ApiExceptionDto("Booking not found"));
  TransportProvider p=transportProviders.findById(b.getProviderId()).orElseThrow(() -> new ApiExceptionDto("Provider not found"));
  if(!p.getUserId().equals(actor(principal).getId())&&!isAdmin(actor(principal))) throw new AccessDeniedException("Only assigned provider may track");
  audit(actor(principal),"TRACK","TRANSPORT_BOOKING",bookingId,r.latitude()+","+r.longitude());
  return transportTrackingRepository.save(TransportTracking.builder().bookingId(bookingId).latitude(r.latitude()).longitude(r.longitude()).note(r.note()).build());
 }
 @Transactional public TransportProof addProof(String principal,String bookingId,ProofRequest r) {
  TransportBooking b=transportBookings.findById(bookingId).orElseThrow(() -> new ApiExceptionDto("Booking not found"));
  TransportProvider p=transportProviders.findById(b.getProviderId()).orElseThrow(() -> new ApiExceptionDto("Provider not found"));
  if(!p.getUserId().equals(actor(principal).getId())&&!isAdmin(actor(principal))) throw new AccessDeniedException("Only assigned provider may submit proof");
  audit(actor(principal),"PROOF","TRANSPORT_BOOKING",bookingId,r.mediaUrl());
  return transportProofRepository.save(TransportProof.builder().bookingId(bookingId).mediaUrl(r.mediaUrl()).proofType(r.proofType()==null?"DELIVERY":r.proofType()).note(r.note()).build());
 }

 @Transactional public ServiceListing createServiceListing(String principal,ServiceListingRequest r) {
  User u=actor(principal);
  if(!u.hasRole("PROFESSIONAL")) throw new ApiExceptionDto("A service provider workspace is required");
  boolean ownsProfession=u.getProfessions()!=null&&u.getProfessions().stream()
      .anyMatch(profession->profession.getId().equals(r.professionId())&&Boolean.TRUE.equals(profession.getIsActive()));
  if(!ownsProfession) throw new AccessDeniedException("Select an active profession assigned to your provider profile");
  String pricingModel=r.pricingModel()==null
      ?(r.price()==null?"QUOTE":"FIXED_PRICE"):r.pricingModel().toUpperCase(Locale.ROOT);
  if(!Set.of("QUOTE","FIXED_PRICE").contains(pricingModel)) throw new ApiExceptionDto("Invalid service pricing model");
  if("FIXED_PRICE".equals(pricingModel)
      &&(r.price()==null||r.price().compareTo(BigDecimal.ZERO)<=0||r.currency()==null||!r.currency().matches("[A-Za-z]{3}"))) {
   throw new ApiExceptionDto("Fixed-price listings require a positive price and three-letter currency");
  }
  String serviceMode=r.serviceMode()==null?"ONSITE":r.serviceMode().toUpperCase(Locale.ROOT);
  if(!Set.of("ONSITE","REMOTE","HYBRID").contains(serviceMode)) throw new ApiExceptionDto("Invalid service mode");
  return serviceListingRepository.save(ServiceListing.builder().providerUserId(u.getId()).professionId(r.professionId())
      .title(r.title().trim()).description(r.description()).pricingModel(pricingModel)
      .price("FIXED_PRICE".equals(pricingModel)?r.price():null)
      .currency("FIXED_PRICE".equals(pricingModel)?r.currency().toUpperCase(Locale.ROOT):null)
      .serviceMode(serviceMode).coverage(r.coverage()).status("ACTIVE").build());
 }
 public List<ServiceListing> searchServiceListings(String professionId) {
  return professionId==null?serviceListingRepository.findByStatus("ACTIVE"):serviceListingRepository.findByStatusAndProfessionId("ACTIVE",professionId);
 }
 @Transactional public ServiceQuote createServiceQuote(String principal,ServiceQuoteRequest r) {
  User u=actor(principal);
  ServiceRequest request=serviceRequestRepository.findByIdForUpdate(r.requestId())
   .orElseThrow(() -> new ApiExceptionDto("Service request not found"));
  if(request.getRequester().getId().equals(u.getId())) throw new AccessDeniedException("Customers cannot quote their own requests");
  if(request.getStatus()==null||!"OPEN".equalsIgnoreCase(request.getStatus().getName())) throw new ApiExceptionDto("Service request is not open");
  if(request.getProfession()==null||u.getProfessions().stream().noneMatch(p->p.getId().equals(request.getProfession().getId()))) {
   throw new AccessDeniedException("Provider is not eligible for this service request");
  }
  var profile=professionalRepository.findByUserId(u.getId())
   .filter(p->Boolean.TRUE.equals(p.getIsAvailable()))
   .orElseThrow(() -> new ApiExceptionDto("An available professional profile is required"));
  return serviceQuoteRepository.save(ServiceQuote.builder().requestId(r.requestId()).providerUserId(u.getId()).amount(r.amount()).currency(r.currency().toUpperCase()).status("PENDING").build());
 }
 @Transactional public ServiceQuote acceptServiceQuote(String principal,String quoteId) {
  ServiceQuote q=serviceQuoteRepository.findById(quoteId).orElseThrow(() -> new ApiExceptionDto("Service quote not found"));
  User customer=actor(principal);
  ServiceRequest request=serviceRequestRepository.findByIdAndRequesterIdForUpdate(q.getRequestId(),customer.getId())
   .orElseThrow(() -> new AccessDeniedException("Only the customer who created the request may accept a quote"));
  if(request.getStatus()==null||!"OPEN".equalsIgnoreCase(request.getStatus().getName())) throw new ApiExceptionDto("Service request is not open");
  if(!q.getStatus().equals("PENDING")) throw new ApiExceptionDto("Quote is not pending");
  if(!serviceQuoteRepository.findByRequestIdAndStatus(q.getRequestId(),"ACCEPTED").isEmpty()) throw new ApiExceptionDto("A quote has already been accepted for this request");
  q.setStatus("ACCEPTED");
  request.setStatus(serviceStatusRepository.findByName("ACCEPTED")
   .orElseThrow(() -> new ApiExceptionDto("Service status ACCEPTED is not configured")));
  serviceRequestRepository.save(request);
  return serviceQuoteRepository.save(q);
 }
 @Transactional public ServiceBooking createServiceBooking(String principal,ServiceBookingRequest r) {
  User u=actor(principal);
  boolean quoteBooking=r.quoteId()!=null&&!r.quoteId().isBlank();
  boolean fixedBooking=r.listingId()!=null&&!r.listingId().isBlank();
  if(quoteBooking==fixedBooking) throw new ApiExceptionDto("Choose exactly one accepted quote or fixed-price listing");
  ServiceRequest request=serviceRequestRepository.findByIdAndRequesterIdForUpdate(r.requestId(),u.getId())
   .orElseThrow(() -> new AccessDeniedException("Only the customer who created the request may book a service"));
  ServiceBooking.ServiceBookingBuilder booking=ServiceBooking.builder().requestId(request.getId())
      .customerId(u.getId()).status("BOOKED");
  if(quoteBooking) {
   ServiceQuote q=serviceQuoteRepository.findById(r.quoteId()).orElseThrow(() -> new ApiExceptionDto("Quote not found"));
   if(!q.getRequestId().equals(request.getId())||!"ACCEPTED".equals(q.getStatus())) throw new ApiExceptionDto("An accepted quote for this request is required");
   if(serviceBookingRepository.existsByQuoteId(q.getId())) throw new ApiExceptionDto("This quote already has a booking");
   booking.providerUserId(q.getProviderUserId()).quoteId(q.getId()).amount(q.getAmount()).currency(q.getCurrency());
  } else {
   ServiceListing listing=serviceListingRepository.findById(r.listingId())
       .filter(item -> "ACTIVE".equals(item.getStatus())&&"FIXED_PRICE".equals(item.getPricingModel()))
       .orElseThrow(() -> new ApiExceptionDto("Active fixed-price service listing not found"));
   if(request.getProfession()==null||!Objects.equals(listing.getProfessionId(),request.getProfession().getId()))
    throw new ApiExceptionDto("The listing does not match the requested profession");
   if(serviceBookingRepository.existsByRequestIdAndListingId(request.getId(),listing.getId()))
    throw new ApiExceptionDto("This listing already has a booking for this request");
   if(request.getStatus()==null||!"OPEN".equalsIgnoreCase(request.getStatus().getName()))
    throw new ApiExceptionDto("Service request is no longer open");
   request.setStatus(serviceStatusRepository.findByName("ACCEPTED")
       .orElseThrow(() -> new IllegalStateException("Service status ACCEPTED is not configured")));
   serviceRequestRepository.save(request);
   booking.providerUserId(listing.getProviderUserId()).listingId(listing.getId())
       .amount(listing.getPrice()).currency(listing.getCurrency());
  }
  ServiceBooking b=booking.build();
  audit(u,"CREATE","SERVICE_BOOKING",null,r.requestId());
  return serviceBookingRepository.save(b);
 }
 @Transactional(readOnly=true) public List<ServiceQuote> serviceQuotesForCustomer(String principal,String requestId) {
  User u=actor(principal);
  serviceRequestRepository.findByIdAndRequesterId(requestId,u.getId())
   .orElseThrow(() -> new AccessDeniedException("Only the customer who created the request may view its quotes"));
  return serviceQuoteRepository.findByRequestId(requestId);
 }
 public List<ServiceBooking> serviceBookings(String principal) {
  User u=actor(principal);
  return u.hasRole("PROFESSIONAL")
   ?serviceBookingRepository.findByProviderUserId(u.getId())
   :serviceBookingRepository.findByCustomerId(u.getId());
 }
 @Transactional public ServiceBooking serviceBookingUpdate(String principal,String id,String status,String note) {
  ServiceBooking b=serviceBookingRepository.findById(id).orElseThrow(() -> new ApiExceptionDto("Service booking not found"));
  User u=actor(principal);
  if(!b.getCustomerId().equals(u.getId())&&!b.getProviderUserId().equals(u.getId())&&!isAdmin(u)) throw new AccessDeniedException("Booking not accessible");
  String next=status.toUpperCase(Locale.ROOT);
  if(Set.of("IN_PROGRESS","COMPLETE").contains(next)&&!b.getProviderUserId().equals(u.getId())&&!isAdmin(u))
   throw new AccessDeniedException("Only the assigned provider may update job progress");
  if("CANCELLED".equals(next)&&!b.getCustomerId().equals(u.getId())&&!isAdmin(u))
   throw new AccessDeniedException("Only the customer may cancel this service booking");
  boolean validTransition=("BOOKED".equals(b.getStatus())&&Set.of("IN_PROGRESS","CANCELLED").contains(next))
   ||("IN_PROGRESS".equals(b.getStatus())&&Set.of("COMPLETE","CANCELLED").contains(next));
  if(!validTransition) throw new ApiExceptionDto("Invalid service booking state transition");
  if("COMPLETE".equals(next)) {
   ServiceRequest request=serviceRequestRepository.findById(b.getRequestId())
       .orElseThrow(() -> new ApiExceptionDto("Service request not found"));
   request.setStatus(serviceStatusRepository.findByName("COMPLETED")
       .orElseThrow(() -> new IllegalStateException("Service status COMPLETED is not configured")));
   serviceRequestRepository.save(request);
  }
  b.setStatus(next); audit(u,"UPDATE_STATUS","SERVICE_BOOKING",id,next+(note==null?"":" "+note)); return serviceBookingRepository.save(b);
 }

 public Payment paymentStatus(String principal,String id) {
   Payment p=payments.findById(id).orElseThrow(() -> new ApiExceptionDto("Payment not found"));
   User u=actor(principal);
   if(!p.getCustomerId().equals(u.getId())&&!isAdmin(u)) throw new AccessDeniedException("Payment not owned by actor");
   return p;
 }

 @Transactional public Refund refund(String principal,RefundRequest r,String idem) {
  User u=actor(principal); Optional<Payment> existing=idem==null?Optional.empty():payments.findByCustomerIdAndIdempotencyKey(u.getId(),idem);
  if(existing.isPresent()) throw new ApiExceptionDto("Payment idempotency key reused for refund");
  if(idem!=null) {
  Optional<Refund> prior=refundRepository.findByRequesterIdAndIdempotencyKey(u.getId(),idem);
  if(prior.isPresent()) return prior.get();
  }
  Payment p=payments.findById(r.paymentId()).orElseThrow(() -> new ApiExceptionDto("Payment not found"));
  if(!p.getCustomerId().equals(u.getId())&&!isAdmin(u)) throw new AccessDeniedException("Payment not owned by actor");
  if(p.getAmount().compareTo(r.amount())<0) throw new ApiExceptionDto("Refund exceeds payment amount");
  if(!p.getCurrency().equalsIgnoreCase(r.currency())) throw new ApiExceptionDto("Refund currency mismatch");
  Refund refund=Refund.builder().paymentId(p.getId()).requesterId(u.getId()).amount(r.amount()).currency(r.currency().toUpperCase()).reason(r.reason()).status("REQUESTED").idempotencyKey(idem).build();
  audit(u,"REQUEST_REFUND","PAYMENT",p.getId(),r.reason()); return refundRepository.save(refund);
 }
 @Transactional public Object submitProviderDocument(String principal,java.util.Map<String,Object> r) {
   User u=actor(principal);
   if(!u.hasRole("PROFESSIONAL")) throw new AccessDeniedException("Professional profile required");
   String type=(String)r.getOrDefault("type","ID");
   String url=(String)r.getOrDefault("url","");
   audit(u,"SUBMIT_DOCUMENT","PROVIDER_DOCUMENT",u.getId(),type+":"+url);
   return java.util.Map.of("id",java.util.UUID.randomUUID().toString(),"userId",u.getId(),"type",type,"status","SUBMITTED");
 }

 @Transactional public Object inviteProviders(String principal,String requestId,java.util.Map<String,Object> r) {
   User u=actor(principal);
   com.hpote.backend.service.models.ServiceRequest req=serviceRequestRepository.findById(requestId)
    .orElseThrow(() -> new ApiExceptionDto("Service request not found"));
   if(!req.getRequester().getId().equals(u.getId())) throw new AccessDeniedException("Only the requester may invite providers");
   audit(u,"INVITE_PROVIDERS","SERVICE_REQUEST",requestId,"invited providers");
   return java.util.Map.of("id",java.util.UUID.randomUUID().toString(),"requestId",requestId,"status","INVITED");
 }

 private void audit(User u,String action,String type,String id,String details) {
  auditRecordRepository.save(AuditRecord.builder().actorId(u.getId()).action(action).resourceType(type).resourceId(id).details(details).build());
 }
}
