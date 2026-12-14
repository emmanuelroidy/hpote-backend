package com.hpote.backend.commerce.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;
import java.util.List;

public class CommerceDtos {
 public record CreateBusiness(@NotBlank String name, String description, @DecimalMin("-90") @DecimalMax("90") Double latitude, @DecimalMin("-180") @DecimalMax("180") Double longitude) {}
 public record CreateBranch(@NotBlank String name, String address, @DecimalMin("-90") @DecimalMax("90") Double latitude, @DecimalMin("-180") @DecimalMax("180") Double longitude) {}
 public record MemberRequest(@NotBlank String email, @NotBlank String role, List<String> branchIds) {}
 public record CreateProduct(@NotBlank String name, String description, String categoryId) {}
 public record CreateVariant(@NotBlank String name, String sku, @NotNull @DecimalMin("0") BigDecimal price, @NotBlank String currency) {}
 public record Adjustment(@NotBlank String variantId, @NotNull BigDecimal delta, @NotBlank String reason) {}
 public record CartItemRequest(@NotBlank String branchId, @NotBlank String variantId, @NotNull @DecimalMin("0.001") BigDecimal quantity) {}
 public record CheckoutRequest(String cartId, String deliveryAddressId, String fulfilmentPreference, String paymentMethod, @NotBlank String currency) {}
 public record TransportRequestDto(@NotBlank String cargo, String pickupAddress, Double pickupLat, Double pickupLng, String dropoffAddress, Double dropoffLat, Double dropoffLng) {}
 public record TransportQuoteDto(@NotBlank String requestId, @NotNull @DecimalMin("0") BigDecimal amount, @NotBlank String currency) {}
 public record PaymentRequest(String orderId, @NotNull @DecimalMin("0") BigDecimal amount, @NotBlank String currency, @NotBlank String provider) {}
 public record AddressRequest(@NotBlank String label, @NotBlank String address,
  @DecimalMin("-90") @DecimalMax("90") Double latitude,
  @DecimalMin("-180") @DecimalMax("180") Double longitude) {}
 public record VehicleRequest(@NotBlank String registrationNumber, @NotBlank String vehicleType, String capacity) {}
 public record TrackingRequest(@DecimalMin("-90") @DecimalMax("90") @NotNull Double latitude,
  @DecimalMin("-180") @DecimalMax("180") @NotNull Double longitude, String note) {}
 public record ProofRequest(@NotBlank String mediaUrl, String proofType, String note) {}
 public record FulfilmentRequest(@NotBlank String method, String transportBookingId) {}
 public record RefundRequest(@NotBlank String paymentId, @NotNull @DecimalMin("0.01") BigDecimal amount, @NotBlank String currency, @NotBlank String reason) {}
 public record ServiceListingRequest(@NotBlank String title, String description, @NotBlank String professionId,
  String pricingModel, BigDecimal price, String currency, String serviceMode, String coverage) {}
 public record ServiceQuoteSubmission(@NotNull @DecimalMin("0.01") BigDecimal amount, @NotBlank String currency, String description) {}
 public record ServiceQuoteRequest(@NotBlank String requestId, @NotNull @DecimalMin("0") BigDecimal amount, @NotBlank String currency) {}
 public record ServiceBookingRequest(String quoteId,@NotBlank String requestId,String listingId) {}
 public record ServiceUpdateRequest(@NotBlank String status,String note) {}
}
