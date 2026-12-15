package com.hpote.backend.commerce.controller;

import com.hpote.backend.commerce.dto.CommerceDtos.*;
import com.hpote.backend.commerce.service.CommerceService;
import com.hpote.backend.common.ApiResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;
import java.util.LinkedHashMap;
import java.math.BigDecimal;
import jakarta.validation.Valid;

@RestController @RequestMapping("/api/v1") @RequiredArgsConstructor
public class CommerceController {
 private final CommerceService commerce;

 @PostMapping("/businesses")
 public ResponseEntity<?> createBusiness(Principal p,@Valid @RequestBody CreateBusiness r){ var b=commerce.createBusiness(p.getName(),r); return ResponseEntity.ok(Map.of("id",b.getId(),"name",b.getName(),"status",b.getStatus())); }
 @GetMapping("/businesses")
 public ResponseEntity<?> businesses(Principal p){ return ResponseEntity.ok(commerce.myBusinesses(p.getName()).stream().map(b->Map.of("id",b.getId(),"name",b.getName(),"status",b.getStatus())).toList()); }
 @GetMapping("/businesses/{businessId}/branches")
 public ResponseEntity<?> branches(Principal p,@PathVariable String businessId){return ResponseEntity.ok(commerce.branches(p.getName(),businessId).stream().map(b->Map.of("id",b.getId(),"businessId",b.getBusinessId(),"name",b.getName(),"address",b.getAddress()==null?"":b.getAddress(),"status",b.getStatus())).toList());}
 @GetMapping("/businesses/{businessId}/products")
 public ResponseEntity<?> products(Principal p,@PathVariable String businessId){return ResponseEntity.ok(commerce.products(p.getName(),businessId).stream().map(v->Map.of("id",v.getId(),"name",v.getName(),"description",v.getDescription()==null?"":v.getDescription(),"categoryId",v.getCategoryId()==null?"":v.getCategoryId(),"status",v.getStatus(),"variants",commerce.productVariants(p.getName(),v.getId()).stream().map(x->Map.of("id",x.getId(),"name",x.getName(),"sku",x.getSku()==null?"":x.getSku(),"price",x.getPrice(),"currency",x.getCurrency())).toList())).toList());}
 @GetMapping("/users/me/workspaces")
 public ResponseEntity<?> workspaces(Principal p){ return ResponseEntity.ok(commerce.workspaces(p.getName())); }
 @PostMapping("/businesses/{businessId}/branches")
 public ResponseEntity<?> branch(Principal p,@PathVariable String businessId,@Valid @RequestBody CreateBranch r){var b=commerce.createBranch(p.getName(),businessId,r);return ResponseEntity.ok(Map.of("id",b.getId(),"name",b.getName()));}
 @GetMapping("/businesses/{businessId}/members")
 public ResponseEntity<?> members(Principal p,@PathVariable String businessId){return ResponseEntity.ok(commerce.members(p.getName(),businessId).stream().map(m->Map.of("id",m.getId(),"userId",m.getUserId(),"role",m.getRole(),"status",m.getStatus(),"branchIds",m.getBranchIds())).toList());}
 @PostMapping("/businesses/{businessId}/members/invitations")
 public ResponseEntity<?> invite(Principal p,@PathVariable String businessId,@Valid @RequestBody MemberRequest r){var m=commerce.invite(p.getName(),businessId,r);return ResponseEntity.ok(Map.of("id",m.getId(),"role",m.getRole(),"status",m.getStatus(),"branchIds",m.getBranchIds()));}
 @GetMapping("/business-invitations")
 public ResponseEntity<?> invitations(Principal p){return ResponseEntity.ok(commerce.myInvitations(p.getName()));}
 @PostMapping("/business-invitations/{memberId}/accept")
 public ResponseEntity<?> acceptInvitation(Principal p,@PathVariable String memberId){var m=commerce.acceptInvitation(p.getName(),memberId);return ResponseEntity.ok(Map.of("id",m.getId(),"businessId",m.getBusinessId(),"role",m.getRole(),"status",m.getStatus()));}
 @PostMapping("/businesses/{businessId}/products")
 public ResponseEntity<?> product(Principal p,@PathVariable String businessId,@Valid @RequestBody CreateProduct r){var v=commerce.createProduct(p.getName(),businessId,r);return ResponseEntity.ok(Map.of("id",v.getId(),"name",v.getName(),"status",v.getStatus()));}
 @PostMapping("/products/{productId}/variants")
 public ResponseEntity<?> variant(Principal p,@PathVariable String productId,@Valid @RequestBody CreateVariant r){var v=commerce.createVariant(p.getName(),productId,r);return ResponseEntity.ok(Map.of("id",v.getId(),"price",v.getPrice(),"currency",v.getCurrency()));}
 @PostMapping("/branches/{branchId}/inventory/adjustments")
 public ResponseEntity<?> adjust(Principal p,@PathVariable String branchId,@Valid @RequestBody Adjustment r){var i=commerce.adjust(p.getName(),branchId,r.variantId(),r);return ResponseEntity.ok(Map.of("id",i.getId(),"quantity",i.getQuantity()));}
 @GetMapping("/branches/{branchId}/inventory")
 public ResponseEntity<?> inventory(Principal p,@PathVariable String branchId){return ResponseEntity.ok(commerce.inventory(p.getName(),branchId).stream().map(i->Map.of("variantId",i.getVariantId(),"quantity",i.getQuantity())).toList());}
 @PostMapping("/cart/items")
 public ResponseEntity<?> cart(Principal p,@Valid @RequestBody CartItemRequest r){var i=commerce.addCart(p.getName(),r);return ResponseEntity.ok(Map.of("id",i.getId(),"quantity",i.getQuantity()));}
 @PatchMapping("/cart/items/{itemId}")
 public ResponseEntity<?> cartUpdate(Principal p,@PathVariable String itemId,@RequestBody Map<String,Object> r){var i=commerce.updateCartItem(p.getName(),itemId,new java.math.BigDecimal(r.get("quantity").toString()));return ResponseEntity.ok(Map.of("id",i.getId(),"quantity",i.getQuantity()));}
 @DeleteMapping("/cart/items/{itemId}")
 public ResponseEntity<?> cartDelete(Principal p,@PathVariable String itemId){commerce.removeCartItem(p.getName(),itemId);return ResponseEntity.ok(Map.of("deleted",true));}
 @PostMapping("/checkout")
 public ResponseEntity<?> checkout(Principal p,@RequestHeader(value="Idempotency-Key",required=false) String idem,@Valid @RequestBody CheckoutRequest r){var o=commerce.checkout(p.getName(),r,idem);return ResponseEntity.ok(Map.of("id",o.getId(),"total",o.getTotal(),"currency",o.getCurrency(),"status",o.getStatus()));}
 @GetMapping("/orders")
 public ResponseEntity<?> orders(Principal p){return ResponseEntity.ok(commerce.orders(p.getName()).stream().map(o->Map.of("id",o.getId(),"total",o.getTotal(),"currency",o.getCurrency(),"status",o.getStatus())).toList());}
 @GetMapping("/seller-orders")
 public ResponseEntity<?> sellerOrders(Principal p){return ResponseEntity.ok(commerce.sellerOrders(p.getName()).stream().map(o->Map.of("id",o.getId(),"parentOrderId",o.getParentOrderId(),"businessId",o.getBusinessId(),"branchId",o.getBranchId(),"subtotal",o.getSubtotal(),"currency",o.getCurrency(),"status",o.getStatus())).toList());}
 @GetMapping("/service-requests/{id}/quotes")
 public ResponseEntity<?> serviceQuotes(Principal p,@PathVariable String id){return ResponseEntity.ok(commerce.serviceQuotesForCustomer(p.getName(),id).stream().map(q->Map.of("id",q.getId(),"requestId",q.getRequestId(),"providerUserId",q.getProviderUserId(),"amount",q.getAmount(),"currency",q.getCurrency(),"status",q.getStatus())).toList());}
 @GetMapping("/service-bookings")
 public ResponseEntity<?> serviceBookings(Principal p){return ResponseEntity.ok(commerce.serviceBookings(p.getName()).stream().map(b->Map.of("id",b.getId(),"requestId",b.getRequestId(),"providerUserId",b.getProviderUserId(),"amount",b.getAmount(),"currency",b.getCurrency(),"status",b.getStatus())).toList());}
 @PostMapping("/seller-orders/{id}/{action}")
 public ResponseEntity<?> seller(Principal p,@PathVariable String id,@PathVariable String action,@RequestParam(required=false) String reason){var o=commerce.sellerTransition(p.getName(),id,action,reason);return ResponseEntity.ok(Map.of("id",o.getId(),"status",o.getStatus()));}
 @PostMapping("/seller-orders/{id}/accept")
 public ResponseEntity<?> sellerAccept(Principal p,@PathVariable String id){var o=commerce.sellerTransition(p.getName(),id,"accept",null);return ResponseEntity.ok(Map.of("id",o.getId(),"status",o.getStatus()));}
 @PostMapping("/seller-orders/{id}/reject")
 public ResponseEntity<?> sellerReject(Principal p,@PathVariable String id,@RequestParam(required=false) String reason){var o=commerce.sellerTransition(p.getName(),id,"reject",reason);return ResponseEntity.ok(Map.of("id",o.getId(),"status",o.getStatus()));}
 @PostMapping("/seller-orders/{id}/ready")
 public ResponseEntity<?> sellerReady(Principal p,@PathVariable String id){var o=commerce.sellerTransition(p.getName(),id,"ready",null);return ResponseEntity.ok(Map.of("id",o.getId(),"status",o.getStatus()));}
 @PostMapping("/transport-providers/me")
 public ResponseEntity<?> transportProvider(Principal p,@RequestBody Map<String,Object> r){var v=commerce.registerTransportProvider(p.getName(),r.getOrDefault("name","").toString());return ResponseEntity.ok(Map.of("id",v.getId(),"status",v.getStatus()));}
 @PostMapping("/transport-providers")
 public ResponseEntity<?> transportProviderRegister(Principal p,@RequestBody Map<String,Object> r){var v=commerce.registerTransportProvider(p.getName(),r.getOrDefault("name","").toString());return ResponseEntity.ok(Map.of("id",v.getId(),"status",v.getStatus()));}
 @GetMapping("/transport-providers/me")
 public ResponseEntity<?> transportProviderDetail(Principal p){var v=commerce.transportProviderDetails(p.getName());return ResponseEntity.ok(Map.of("id",v.getId(),"name",v.getName()==null?"":v.getName(),"status",v.getStatus()));}
 @PostMapping("/transport-requests")
 public ResponseEntity<?> transport(Principal p,@Valid @RequestBody TransportRequestDto r){var t=commerce.createTransport(p.getName(),r);return ResponseEntity.ok(Map.of("id",t.getId(),"status",t.getStatus()));}
 @GetMapping("/transport-requests/available")
 public ResponseEntity<?> availableTransport(Principal p){return ResponseEntity.ok(commerce.availableTransport(p.getName()).stream().map(t->Map.of("id",t.getId(),"cargo",t.getCargo(),"status",t.getStatus())).toList());}
 @GetMapping("/transport-requests")
 public ResponseEntity<?> myTransportRequests(Principal p){return ResponseEntity.ok(commerce.myTransportRequests(p.getName()).stream().map(t->Map.of("id",t.getId(),"cargo",t.getCargo(),"status",t.getStatus())).toList());}
 @GetMapping("/transport-requests/{id}/quotes")
 public ResponseEntity<?> transportQuotes(Principal p,@PathVariable String id){return ResponseEntity.ok(commerce.transportQuotesForCustomer(p.getName(),id).stream().map(q->Map.of("id",q.getId(),"requestId",q.getRequestId(),"amount",q.getAmount(),"currency",q.getCurrency(),"status",q.getStatus())).toList());}
 @GetMapping("/transport-bookings")
 public ResponseEntity<?> transportBookings(Principal p){return ResponseEntity.ok(commerce.transportBookings(p.getName()).stream().map(b->Map.of("id",b.getId(),"requestId",b.getRequestId(),"status",b.getStatus())).toList());}
 @PostMapping("/transport-requests/{id}/quotes")
 public ResponseEntity<?> quote(Principal p,@PathVariable String id,@RequestBody Map<String,Object> r){var amount=new java.math.BigDecimal(r.get("amount").toString());var currency=r.getOrDefault("currency","TZS").toString();var q=commerce.quoteTransport(p.getName(),new TransportQuoteDto(id,amount,currency));return ResponseEntity.ok(Map.of("id",q.getId(),"amount",q.getAmount(),"status",q.getStatus()));}
 @PostMapping("/transport-quotes/{id}/accept")
 public ResponseEntity<?> acceptTransport(Principal p,@PathVariable String id){var b=commerce.acceptTransportQuote(p.getName(),id);return ResponseEntity.ok(Map.of("id",b.getId(),"status",b.getStatus()));}
 @PostMapping("/payments")
 public ResponseEntity<?> payment(Principal p,@RequestHeader(value="Idempotency-Key",required=false) String idem,@RequestBody PaymentRequest r){var v=commerce.initiatePayment(p.getName(),r,idem);return ResponseEntity.ok(Map.of("id",v.getId(),"status",v.getStatus(),"provider",v.getProvider()));}
 @GetMapping("/payments/{id}")
 public ResponseEntity<?> paymentStatus(Principal p,@PathVariable String id){var v=commerce.paymentStatus(p.getName(),id);return ResponseEntity.ok(Map.of("id",v.getId(),"status",v.getStatus(),"provider",v.getProvider(),"amount",v.getAmount(),"currency",v.getCurrency()));}
 @PostMapping("/payments/webhooks/{provider}")
 public ResponseEntity<?> webhook(@PathVariable String provider,@RequestHeader(value="Idempotency-Key",required=true) String key,@RequestBody(required=false) String payload){var w=commerce.webhook(provider,key,payload==null?"":payload);return ResponseEntity.ok(Map.of("id",w.getId(),"status",w.getStatus()));}

 @PostMapping("/customer/addresses")
 public ResponseEntity<?> createAddress(Principal p,@Valid @RequestBody AddressRequest r){var a=commerce.createAddress(p.getName(),r);return ResponseEntity.ok(Map.of("id",a.getId(),"label",a.getLabel(),"address",a.getAddress()));}
 @GetMapping("/customer/addresses")
 public ResponseEntity<?> addresses(Principal p){return ResponseEntity.ok(commerce.addresses(p.getName()).stream().map(a->Map.of("id",a.getId(),"label",a.getLabel(),"address",a.getAddress())).toList());}
 @DeleteMapping("/customer/addresses/{id}")
 public ResponseEntity<?> deleteAddress(Principal p,@PathVariable String id){commerce.deleteAddress(p.getName(),id);return ResponseEntity.ok(Map.of("deleted",true));}

 @GetMapping("/businesses/{businessId}")
 public ResponseEntity<?> business(Principal p,@PathVariable String businessId){var b=commerce.businessDetails(p.getName(),businessId);return ResponseEntity.ok(Map.of("id",b.getId(),"name",b.getName(),"description",b.getDescription()==null?"":b.getDescription(),"status",b.getStatus()));}
 @GetMapping("/businesses/{businessId}/public-profile")
 public ResponseEntity<?> publicBusiness(@PathVariable String businessId){var b=commerce.publicBusinessDetails(businessId);return ResponseEntity.ok(Map.of("id",b.getId(),"name",b.getName(),"description",b.getDescription()==null?"":b.getDescription(),"status",b.getStatus()));}
 @PatchMapping("/businesses/{businessId}")
 public ResponseEntity<?> updateBusiness(Principal p,@PathVariable String businessId,@Valid @RequestBody CreateBusiness r){var b=commerce.updateBusiness(p.getName(),businessId,r);return ResponseEntity.ok(Map.of("id",b.getId(),"name",b.getName(),"status",b.getStatus()));}
 @PatchMapping("/businesses/{businessId}/members/{memberId}")
 public ResponseEntity<?> updateMember(Principal p,@PathVariable String businessId,@PathVariable String memberId,@RequestBody Map<String,Object> r){java.util.List<String> branchIds=r.get("branchIds") instanceof java.util.List<?> list?list.stream().map(Object::toString).toList():null;var m=commerce.updateMember(p.getName(),businessId,memberId,r.get("role")==null?null:r.get("role").toString(),r.get("status")==null?null:r.get("status").toString(),branchIds);return ResponseEntity.ok(Map.of("id",m.getId(),"role",m.getRole(),"status",m.getStatus(),"branchIds",m.getBranchIds()));}
 @GetMapping("/products/{productId}")
 public ResponseEntity<?> product(Principal p,@PathVariable String productId){var v=commerce.productDetails(p.getName(),productId);return ResponseEntity.ok(Map.of("id",v.getId(),"businessId",v.getBusinessId(),"name",v.getName(),"description",v.getDescription()==null?"":v.getDescription(),"status",v.getStatus()));}
 @PatchMapping("/products/{productId}")
 public ResponseEntity<?> updateProduct(Principal p,@PathVariable String productId,@Valid @RequestBody CreateProduct r){var v=commerce.updateProduct(p.getName(),productId,r);return ResponseEntity.ok(Map.of("id",v.getId(),"name",v.getName(),"status",v.getStatus()));}
 @GetMapping("/cart")
 public ResponseEntity<?> cartRead(Principal p){return ResponseEntity.ok(commerce.cartItems(p.getName()).stream().map(i->Map.of("id",i.getId(),"branchId",i.getBranchId(),"variantId",i.getVariantId(),"quantity",i.getQuantity())).toList());}
 @GetMapping("/marketplace/search")
 public ResponseEntity<?> marketplace(@RequestParam(required=false) String q,
   @RequestParam(required=false,name="query") String query,@RequestParam(required=false) String categoryId,
   @RequestParam(required=false) Double latitude,@RequestParam(required=false) Double longitude,
   @RequestParam(required=false) Double radiusKm,@RequestParam(defaultValue="0") int page,
   @RequestParam(defaultValue="20") int size,@RequestParam(required=false) BigDecimal minPrice,
   @RequestParam(required=false) BigDecimal maxPrice){
  return ResponseEntity.ok(commerce.marketplaceSearch(q!=null?q:query,categoryId,latitude,longitude,radiusKm,page,size,minPrice,maxPrice));}
 @GetMapping("/marketplace/nearby")
 public ResponseEntity<?> marketplaceNearby(@RequestParam Double latitude,@RequestParam Double longitude,
   @RequestParam(required=false) Double radiusKm,@RequestParam(required=false) String categoryId,
   @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){
  return ResponseEntity.ok(commerce.marketplaceSearch(null,categoryId,latitude,longitude,radiusKm,page,size,null,null));}

 @GetMapping("/orders/{orderId}")
 public ResponseEntity<?> order(Principal p,@PathVariable String orderId){return ResponseEntity.ok(commerce.parentOrderDetails(p.getName(),orderId));}
 @GetMapping("/seller-orders/{id}")
 public ResponseEntity<?> sellerOrder(Principal p,@PathVariable String id){return ResponseEntity.ok(commerce.sellerOrderDetails(p.getName(),id));}
 @PostMapping("/seller-orders/{id}/fulfilments")
 public ResponseEntity<?> fulfilment(Principal p,@PathVariable String id,@Valid @RequestBody FulfilmentRequest r){var f=commerce.fulfilment(p.getName(),id,r);return ResponseEntity.ok(Map.of("id",f.getId(),"method",f.getMethod(),"status",f.getStatus()));}
 @PostMapping("/fulfilments/{id}/dispatch")
 public ResponseEntity<?> dispatch(Principal p,@PathVariable String id){var f=commerce.dispatch(p.getName(),id);return ResponseEntity.ok(Map.of("id",f.getId(),"status",f.getStatus()));}

 @PostMapping("/transport-providers/me/vehicles")
 public ResponseEntity<?> vehicle(Principal p,@Valid @RequestBody VehicleRequest r){var v=commerce.registerVehicle(p.getName(),r);return ResponseEntity.ok(Map.of("id",v.getId(),"registrationNumber",v.getRegistrationNumber(),"status",v.getStatus()));}
 @GetMapping("/transport-providers/me/vehicles")
 public ResponseEntity<?> vehicles(Principal p){return ResponseEntity.ok(commerce.vehicles(p.getName()).stream().map(v->Map.of("id",v.getId(),"registrationNumber",v.getRegistrationNumber(),"vehicleType",v.getVehicleType(),"status",v.getStatus())).toList());}
 @GetMapping("/transport-bookings/{id}")
 public ResponseEntity<?> transportBooking(Principal p,@PathVariable String id){return ResponseEntity.ok(commerce.transportBookingDetails(p.getName(),id));}
 @PostMapping("/transport-bookings/{id}/tracking")
 public ResponseEntity<?> tracking(Principal p,@PathVariable String id,@Valid @RequestBody TrackingRequest r){var t=commerce.addTracking(p.getName(),id,r);return ResponseEntity.ok(Map.of("id",t.getId(),"latitude",t.getLatitude(),"longitude",t.getLongitude()));}
 @PostMapping("/transport-bookings/{id}/proofs")
 public ResponseEntity<?> proof(Principal p,@PathVariable String id,@Valid @RequestBody ProofRequest r){var t=commerce.addProof(p.getName(),id,r);return ResponseEntity.ok(Map.of("id",t.getId(),"mediaUrl",t.getMediaUrl(),"proofType",t.getProofType()));}

 @PostMapping("/service-listings")
 public ResponseEntity<?> listing(Principal p,@Valid @RequestBody ServiceListingRequest r){var s=commerce.createServiceListing(p.getName(),r);return ResponseEntity.ok(serviceListingView(s));}
 @GetMapping("/service-providers/search")
 public ResponseEntity<?> listingSearch(@RequestParam(required=false) String professionId){return ResponseEntity.ok(commerce.searchServiceListings(professionId).stream().map(this::serviceListingView).toList());}
 @PostMapping("/service-requests/{id}/quotes")
 public ResponseEntity<?> serviceQuote(Principal p,@PathVariable String id,@Valid @RequestBody ServiceQuoteSubmission r){var q=commerce.createServiceQuote(p.getName(),new ServiceQuoteRequest(id,r.amount(),r.currency()));return ResponseEntity.ok(Map.of("id",q.getId(),"amount",q.getAmount(),"currency",q.getCurrency(),"status",q.getStatus()));}
 @PostMapping("/service-quotes/{id}/accept")
 public ResponseEntity<?> acceptServiceQuote(Principal p,@PathVariable String id){var q=commerce.acceptServiceQuote(p.getName(),id);return ResponseEntity.ok(Map.of("id",q.getId(),"status",q.getStatus()));}
 @PostMapping("/service-bookings")
 public ResponseEntity<?> serviceBooking(Principal p,@Valid @RequestBody ServiceBookingRequest r){var b=commerce.createServiceBooking(p.getName(),r);return ResponseEntity.ok(Map.of("id",b.getId(),"status",b.getStatus(),"amount",b.getAmount(),"currency",b.getCurrency()));}
 @PostMapping("/service-bookings/{id}/updates")
 public ResponseEntity<?> serviceBookingUpdate(Principal p,@PathVariable String id,@Valid @RequestBody ServiceUpdateRequest r){var b=commerce.serviceBookingUpdate(p.getName(),id,r.status(),r.note());return ResponseEntity.ok(Map.of("id",b.getId(),"status",b.getStatus()));}
 @PostMapping("/service-providers/me/documents")
 public ResponseEntity<?> providerDocuments(Principal p,@RequestBody Map<String,Object> r){var d=commerce.submitProviderDocument(p.getName(),r);var doc=(Map<String, Object>)d;return ResponseEntity.ok(Map.of("id",doc.getOrDefault("id",""), "status",doc.getOrDefault("status","")));}
 @PostMapping("/service-requests/{id}/invitations")
 public ResponseEntity<?> inviteProviders(Principal p,@PathVariable String id,@RequestBody Map<String,Object> r){var inv=commerce.inviteProviders(p.getName(),id,r);var inve=(Map<String, Object>)inv;return ResponseEntity.ok(Map.of("id",inve.getOrDefault("id",""), "status",inve.getOrDefault("status","")));}

 private Map<String,Object> serviceListingView(com.hpote.backend.commerce.model.ServiceListing s) {
  Map<String,Object> result=new LinkedHashMap<>();
  result.put("id",s.getId()); result.put("providerUserId",s.getProviderUserId());
  result.put("professionId",s.getProfessionId()); result.put("title",s.getTitle());
  result.put("description",s.getDescription()); result.put("pricingModel",s.getPricingModel());
  result.put("price",s.getPrice()); result.put("currency",s.getCurrency());
  result.put("serviceMode",s.getServiceMode()); result.put("coverage",s.getCoverage());
  result.put("status",s.getStatus());
  return result;
 }

 @PostMapping("/payments/{id}/refunds")
 public ResponseEntity<?> refund(Principal p,@PathVariable String id,@RequestHeader(value="Idempotency-Key",required=false) String idem,@RequestBody Map<String,Object> r){var amount=new java.math.BigDecimal(r.get("amount").toString());var currency=r.getOrDefault("currency","TZS").toString();var reason=r.getOrDefault("reason","Refund requested").toString();var v=commerce.refund(p.getName(),new RefundRequest(id,amount,currency,reason),idem);return ResponseEntity.ok(Map.of("id",v.getId(),"status",v.getStatus(),"amount",v.getAmount(),"currency",v.getCurrency()));}
}
