package com.hpote.backend.commerce;

import com.hpote.backend.commerce.model.PaymentWebhook;
import com.hpote.backend.commerce.model.BusinessMember;
import com.hpote.backend.commerce.model.Business;
import com.hpote.backend.commerce.model.Product;
import com.hpote.backend.commerce.model.ProductVariant;
import com.hpote.backend.commerce.model.ServiceListing;
import com.hpote.backend.commerce.model.SellerOrder;
import com.hpote.backend.commerce.model.Address;
import com.hpote.backend.commerce.model.Cart;
import com.hpote.backend.commerce.model.CartItem;
import com.hpote.backend.commerce.model.Inventory;
import com.hpote.backend.commerce.model.ParentOrder;
import com.hpote.backend.commerce.model.ServiceQuote;
import com.hpote.backend.commerce.model.Branch;
import com.hpote.backend.commerce.repository.*;
import com.hpote.backend.commerce.service.CommerceService;
import com.hpote.backend.common.ApiExceptionDto;
import com.hpote.backend.service.models.ServiceRequest;
import com.hpote.backend.service.models.ServiceStatus;
import com.hpote.backend.professional.models.Profession;
import com.hpote.backend.service.repository.ServiceRequestRepository;
import com.hpote.backend.service.repository.ServiceStatusRepository;
import com.hpote.backend.user.model.User;
import com.hpote.backend.user.repository.UserRepository;
import com.hpote.backend.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;

import java.util.Optional;
import java.math.BigDecimal;
import com.hpote.backend.commerce.dto.CommerceDtos.AddressRequest;
import com.hpote.backend.commerce.dto.CommerceDtos.CheckoutRequest;
import com.hpote.backend.commerce.dto.CommerceDtos.ServiceBookingRequest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommerceServiceTest {
 @Mock UserRepository users;
 @Mock BusinessMemberRepository members;
 @Mock BranchRepository branches;
 @Mock BusinessRepository businesses;
 @Mock UserService userService;
 @Mock ProductRepository products;
 @Mock PaymentWebhookRepository webhooks;
 @Mock SellerOrderRepository sellerOrders;
 @Mock AddressRepository addressRepository;
 @Mock CartRepository carts;
 @Mock CartItemRepository cartItems;
 @Mock InventoryRepository inventory;
 @Mock ParentOrderRepository parentOrders;
 @Mock ProductVariantRepository variants;
 @Mock InventoryLedgerRepository ledger;
 @Mock OrderItemRepository orderItems;
 @Mock ServiceRequestRepository serviceRequests;
 @Mock ServiceQuoteRepository serviceQuotes;
 @Mock ServiceBookingRepository serviceBookings;
 @Mock ServiceListingRepository serviceListings;
 @Mock ServiceStatusRepository serviceStatuses;
 @Mock AuditRecordRepository auditRecords;
 @InjectMocks CommerceService service;

 @Test void webhookIsIdempotentByProviderAndKey() {
  PaymentWebhook existing=PaymentWebhook.builder().provider("test").idempotencyKey("key-1").status("PROCESSED").build();
  when(webhooks.findByProviderAndIdempotencyKey("test","key-1")).thenReturn(Optional.of(existing));
  PaymentWebhook result=service.webhook("test","key-1","{}");
  assertSame(existing,result);
  verify(webhooks,never()).save(any());
 }

 @Test void sellerTransitionRejectsInvalidState() {
  User actor=User.builder().name("Seller").phone("1").build();
  actor.setId("u1");
  Business business=Business.builder().ownerId("u1").name("Shop").build();
  business.setId("b1");
  Branch branch=Branch.builder().businessId("b1").name("Main").build();
  branch.setId("br1");
  SellerOrder order=SellerOrder.builder().businessId("b1").branchId("br1").status("REJECTED").currency("TZS").subtotal(java.math.BigDecimal.ONE).build();
  order.setId("s1");
  when(users.findByEmail("seller")).thenReturn(Optional.of(actor));
  when(sellerOrders.findById("s1")).thenReturn(Optional.of(order));
  when(branches.findById("br1")).thenReturn(Optional.of(branch));
  when(businesses.findById("b1")).thenReturn(Optional.of(business));
  assertThrows(ApiExceptionDto.class, () -> service.sellerTransition("seller","s1","accept",null));
 }

 @Test void addressBelongsToAuthenticatedUser() {
  User actor=User.builder().name("Customer").phone("255700").build();
  actor.setId("u1");
  when(users.findByPhone("customer")).thenReturn(Optional.of(actor));
  Address address=Address.builder().userId("u1").label("Home").address("Dar").latitude(-6.8).longitude(39.2).build();
  address.setId("a1");
  when(addressRepository.save(any(Address.class))).thenReturn(address);

  Address result=service.createAddress("customer",new AddressRequest("Home","Dar",-6.8,39.2));

  assertEquals("u1",result.getUserId());
  assertEquals("Home",result.getLabel());
 }

 @Test void addressCannotBeDeletedByAnotherUser() {
  User actor=User.builder().name("Customer").phone("255700").build();
  actor.setId("u1");
  Address address=Address.builder().userId("u2").label("Other").address("Dar").build();
  address.setId("a1");
  when(users.findByPhone("customer")).thenReturn(Optional.of(actor));
  when(addressRepository.findById("a1")).thenReturn(Optional.of(address));

  assertThrows(org.springframework.security.access.AccessDeniedException.class,
   () -> service.deleteAddress("customer","a1"));
 }

 @Test void staffInvitationResolvesEmailAndPersistsOnlySelectedBranchAccess() {
  User owner=User.builder().name("Owner").phone("owner").build();
  owner.setId("owner-1");
  User employee=User.builder().name("Employee").email("employee@example.com").phone("employee").build();
  employee.setId("employee-1");
  Business business=Business.builder().ownerId(owner.getId()).name("Shop").build();
  business.setId("business-1");
  Branch branch=Branch.builder().businessId(business.getId()).name("Main").build();
  branch.setId("branch-1");
  when(users.findByEmail("owner")).thenReturn(Optional.of(owner));
  when(users.findByEmail("employee@example.com")).thenReturn(Optional.of(employee));
  when(businesses.findById(business.getId())).thenReturn(Optional.of(business));
  when(branches.findById(branch.getId())).thenReturn(Optional.of(branch));
  when(members.findByBusinessIdAndUserId(business.getId(),employee.getId())).thenReturn(Optional.empty());
  when(members.save(any(BusinessMember.class))).thenAnswer(call -> call.getArgument(0));

  var invitation=service.invite("owner",business.getId(),
   new com.hpote.backend.commerce.dto.CommerceDtos.MemberRequest(
    employee.getEmail(),"STAFF",java.util.List.of(branch.getId())));

  assertEquals(employee.getId(),invitation.getUserId());
  assertEquals("INVITED",invitation.getStatus());
  assertEquals(java.util.Set.of(branch.getId()),invitation.getBranchIds());
 }

 @Test void staffCannotReadInventoryFromAnUnassignedBranch() {
  User employee=User.builder().name("Employee").email("employee@example.com").phone("employee").build();
  employee.setId("employee-1");
  Business business=Business.builder().ownerId("owner-1").name("Shop").build();
  business.setId("business-1");
  Branch branch=Branch.builder().businessId(business.getId()).name("Other").build();
  branch.setId("branch-2");
  BusinessMember membership=BusinessMember.builder().businessId(business.getId())
   .userId(employee.getId()).role("STAFF").status("ACTIVE")
   .branchIds(new java.util.HashSet<>(java.util.Set.of("branch-1"))).build();
  when(users.findByEmail("employee@example.com")).thenReturn(Optional.of(employee));
  when(branches.findById(branch.getId())).thenReturn(Optional.of(branch));
  when(businesses.findById(business.getId())).thenReturn(Optional.of(business));
  when(members.findByBusinessIdAndUserId(business.getId(),employee.getId())).thenReturn(Optional.of(membership));

  assertThrows(org.springframework.security.access.AccessDeniedException.class,
   () -> service.inventory("employee@example.com",branch.getId()));
  verify(inventory,never()).findByBranchId(branch.getId());
 }

 @Test void onlyTheInvitedUserCanAcceptABusinessInvitation() {
  User actor=User.builder().name("Other").email("other@example.com").phone("other").build();
  actor.setId("user-2");
  BusinessMember invitation=BusinessMember.builder().businessId("business-1")
   .userId("user-1").role("STAFF").status("INVITED").build();
  invitation.setId("member-1");
  when(users.findByEmail(actor.getEmail())).thenReturn(Optional.of(actor));
  when(members.findById(invitation.getId())).thenReturn(Optional.of(invitation));

  assertThrows(org.springframework.security.access.AccessDeniedException.class,
   () -> service.acceptInvitation(actor.getEmail(),invitation.getId()));
  verify(members,never()).save(any(BusinessMember.class));
 }

 @Test void marketplaceSearchReturnsPurchasableNearbyVariantsWithPagination() {
  Business business=Business.builder().ownerId("owner").name("Shop").status("ACTIVE").build();
  business.setId("business-1");
  Product product=Product.builder().businessId(business.getId()).name("Cement bag")
   .categoryId("building").status("ACTIVE").build();
  product.setId("product-1");
  ProductVariant variant=ProductVariant.builder().productId(product.getId()).name("25 kg")
   .price(new BigDecimal("15000")).currency("TZS").status("ACTIVE").build();
  variant.setId("variant-1");
  Branch nearby=Branch.builder().businessId(business.getId()).name("Main").status("ACTIVE")
   .latitude(-6.8).longitude(39.2).build();
  nearby.setId("branch-near");
  Branch distant=Branch.builder().businessId(business.getId()).name("Remote").status("ACTIVE")
   .latitude(-8.0).longitude(39.2).build();
  distant.setId("branch-far");
  when(businesses.findAll()).thenReturn(java.util.List.of(business));
  when(products.findAll()).thenReturn(java.util.List.of(product));
  when(variants.findAll()).thenReturn(java.util.List.of(variant));
  when(branches.findAll()).thenReturn(java.util.List.of(nearby,distant));
  when(inventory.findAll()).thenReturn(java.util.List.of(
   Inventory.builder().branchId(nearby.getId()).variantId(variant.getId())
    .quantity(new BigDecimal("4")).build(),
   Inventory.builder().branchId(distant.getId()).variantId(variant.getId())
    .quantity(BigDecimal.ONE).build()));

  var page=service.marketplaceSearch("cement","building",-6.8,39.2,25.0,0,20,null,null);

  var results=(java.util.List<java.util.Map<String,Object>>)page.get("content");
  assertEquals(1,results.size());
  assertEquals(product.getId(),results.get(0).get("productId"));
  assertEquals(variant.getId(),results.get(0).get("variantId"));
  assertEquals(nearby.getId(),results.get(0).get("branchId"));
  assertEquals(1L,page.get("totalElements"));
 }

 @Test void checkoutLocksInventoryBeforeCheckingAvailability() {
  User customer=User.builder().name("Customer").phone("255700").build();
  customer.setId("customer-1");
  Cart cart=Cart.builder().userId(customer.getId()).build();
  cart.setId("cart-1");
  CartItem item=CartItem.builder().cartId(cart.getId()).branchId("branch-1").variantId("variant-1")
   .quantity(new BigDecimal("2")).build();
  Branch branch=Branch.builder().businessId("business-1").name("Main").build();
  branch.setId("branch-1");
  Inventory stock=Inventory.builder().branchId(branch.getId()).variantId("variant-1")
   .quantity(BigDecimal.ONE).build();
  stock.setId("inventory-1");
  when(users.findByEmail("customer")).thenReturn(Optional.of(customer));
  when(carts.findById(cart.getId())).thenReturn(Optional.of(cart));
  when(cartItems.findByCartId(cart.getId())).thenReturn(java.util.List.of(item));
  when(parentOrders.save(any(ParentOrder.class))).thenAnswer(call -> call.getArgument(0));
  when(branches.findById(branch.getId())).thenReturn(Optional.of(branch));
  when(sellerOrders.save(any(SellerOrder.class))).thenAnswer(call -> call.getArgument(0));
  when(inventory.findByBranchIdAndVariantIdForUpdate(branch.getId(),item.getVariantId()))
   .thenReturn(Optional.of(stock));

  assertThrows(ApiExceptionDto.class,
   () -> service.checkout("customer",new CheckoutRequest(cart.getId(),"address-1",null,null,"TZS"),null));

  verify(inventory).findByBranchIdAndVariantIdForUpdate(branch.getId(),item.getVariantId());
  verify(inventory,never()).save(any(Inventory.class));
 }

 @Test void bookingUsesAcceptedQuoteAmountAndProviderInsteadOfClientValues() {
  User customer=User.builder().name("Customer").phone("255700").build();
  customer.setId("customer-1");
  ServiceStatus open=ServiceStatus.builder().name("OPEN").build();
  ServiceRequest request=ServiceRequest.builder().requester(customer).status(open).build();
  request.setId("request-1");
  ServiceQuote quote=ServiceQuote.builder().requestId(request.getId()).providerUserId("provider-1")
   .amount(new BigDecimal("25.00")).currency("TZS").status("ACCEPTED").build();
  quote.setId("quote-1");
  when(users.findByEmail("customer")).thenReturn(Optional.of(customer));
  when(serviceRequests.findByIdAndRequesterIdForUpdate(request.getId(),customer.getId()))
   .thenReturn(Optional.of(request));
  when(serviceQuotes.findById(quote.getId())).thenReturn(Optional.of(quote));
  when(serviceBookings.existsByQuoteId(quote.getId())).thenReturn(false);
  when(serviceBookings.save(any())).thenAnswer(call -> call.getArgument(0));

  var booking=service.createServiceBooking("customer",
   new ServiceBookingRequest(quote.getId(),request.getId(),null));

  assertEquals("provider-1",booking.getProviderUserId());
  assertEquals(new BigDecimal("25.00"),booking.getAmount());
  assertEquals("TZS",booking.getCurrency());
 }

 @Test void fixedPriceBookingUsesProviderListingAmountAndMatchesRequestProfession() {
  User customer=User.builder().name("Customer").phone("255700").build();
  customer.setId("customer-1");
  Profession profession=Profession.builder().name("Mechanic").isActive(true).build();
  profession.setId("profession-1");
  ServiceStatus open=ServiceStatus.builder().name("OPEN").build();
  ServiceStatus accepted=ServiceStatus.builder().name("ACCEPTED").build();
  ServiceRequest request=ServiceRequest.builder().requester(customer).profession(profession).status(open).build();
  request.setId("request-1");
  ServiceListing listing=ServiceListing.builder().providerUserId("provider-1")
   .professionId(profession.getId()).title("Engine diagnosis").pricingModel("FIXED_PRICE")
   .price(new BigDecimal("25000")).currency("TZS").status("ACTIVE").build();
  listing.setId("listing-1");
  when(users.findByEmail("customer")).thenReturn(Optional.of(customer));
  when(serviceRequests.findByIdAndRequesterIdForUpdate(request.getId(),customer.getId()))
   .thenReturn(Optional.of(request));
  when(serviceListings.findById(listing.getId())).thenReturn(Optional.of(listing));
  when(serviceBookings.existsByRequestIdAndListingId(request.getId(),listing.getId())).thenReturn(false);
  when(serviceStatuses.findByName("ACCEPTED")).thenReturn(Optional.of(accepted));
  when(serviceBookings.save(any())).thenAnswer(call -> call.getArgument(0));

  var booking=service.createServiceBooking("customer",
   new ServiceBookingRequest(null,request.getId(),listing.getId()));

  assertEquals(listing.getPrice(),booking.getAmount());
  assertEquals(listing.getCurrency(),booking.getCurrency());
  assertEquals(listing.getProviderUserId(),booking.getProviderUserId());
  assertEquals(listing.getId(),booking.getListingId());
  assertEquals("ACCEPTED",request.getStatus().getName());
 }

 @Test void providerCanPublishFixedPriceOnlyForAnAssignedProfession() {
  Profession profession=Profession.builder().name("Mechanic").isActive(true).build();
  profession.setId("profession-1");
  User provider=User.builder().name("Fundi").phone("provider")
   .role(com.hpote.backend.user.model.UserRole.builder().name("PROFESSIONAL").build())
   .professions(new java.util.HashSet<>(java.util.Set.of(profession))).build();
  provider.setId("provider-1");
  when(users.findByEmail("provider")).thenReturn(Optional.of(provider));
  when(serviceListings.save(any(ServiceListing.class))).thenAnswer(call -> call.getArgument(0));

  var listing=service.createServiceListing("provider",
   new com.hpote.backend.commerce.dto.CommerceDtos.ServiceListingRequest(
    "Engine diagnosis","Diagnostics",profession.getId(),"FIXED_PRICE",
    new BigDecimal("25000"),"TZS","ONSITE","Dar es Salaam"));

  assertEquals("FIXED_PRICE",listing.getPricingModel());
  assertEquals(new BigDecimal("25000"),listing.getPrice());
  assertEquals("TZS",listing.getCurrency());
 }

 @Test void quoteAcceptanceIsRestrictedToRequestOwner() {
  User attacker=User.builder().name("Attacker").phone("255700").build();
  attacker.setId("attacker-1");
  ServiceQuote quote=ServiceQuote.builder().requestId("request-1").providerUserId("provider-1")
   .amount(BigDecimal.TEN).currency("TZS").status("PENDING").build();
  quote.setId("quote-1");
  when(serviceQuotes.findById(quote.getId())).thenReturn(Optional.of(quote));
  when(users.findByEmail("attacker")).thenReturn(Optional.of(attacker));
  when(serviceRequests.findByIdAndRequesterIdForUpdate("request-1",attacker.getId()))
   .thenReturn(Optional.empty());

  assertThrows(org.springframework.security.access.AccessDeniedException.class,
   () -> service.acceptServiceQuote("attacker",quote.getId()));
  verify(serviceQuotes,never()).save(any(ServiceQuote.class));
 }

 @Test void quoteAcceptanceClosesTheRequestForFurtherQuotes() {
  User customer=User.builder().name("Customer").phone("255700").build();
  customer.setId("customer-1");
  ServiceStatus open=ServiceStatus.builder().name("OPEN").build();
  ServiceStatus accepted=ServiceStatus.builder().name("ACCEPTED").build();
  ServiceRequest request=ServiceRequest.builder().requester(customer).status(open).build();
  request.setId("request-1");
  ServiceQuote quote=ServiceQuote.builder().requestId(request.getId()).providerUserId("provider-1")
   .amount(BigDecimal.TEN).currency("TZS").status("PENDING").build();
  quote.setId("quote-1");
  when(serviceQuotes.findById(quote.getId())).thenReturn(Optional.of(quote));
  when(users.findByEmail("customer")).thenReturn(Optional.of(customer));
  when(serviceRequests.findByIdAndRequesterIdForUpdate(request.getId(),customer.getId()))
   .thenReturn(Optional.of(request));
  when(serviceStatuses.findByName("ACCEPTED")).thenReturn(Optional.of(accepted));
  when(serviceQuotes.findByRequestIdAndStatus(request.getId(),"ACCEPTED")).thenReturn(java.util.List.of());
  when(serviceRequests.save(request)).thenReturn(request);
  when(serviceQuotes.save(quote)).thenReturn(quote);

  var result=service.acceptServiceQuote("customer",quote.getId());

  assertEquals("ACCEPTED",request.getStatus().getName());
  assertEquals("ACCEPTED",result.getStatus());
 }
}
