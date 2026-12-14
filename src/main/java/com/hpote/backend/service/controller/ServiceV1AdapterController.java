package com.hpote.backend.service.controller;

import java.security.Principal;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.hpote.backend.common.ApiExceptionDto;
import com.hpote.backend.common.ApiResponseDto;
import com.hpote.backend.commerce.model.ServiceBooking;
import com.hpote.backend.commerce.repository.ServiceBookingRepository;
import com.hpote.backend.commerce.service.CommerceService;
import com.hpote.backend.professional.dto.ProfessionalProfileRequest;
import com.hpote.backend.professional.dto.ProfessionalProfileView;
import com.hpote.backend.professional.models.Profession;
import com.hpote.backend.professional.service.ProfessionalProfileService;
import com.hpote.backend.reviews.dto.CreateServiceReviewRequest;
import com.hpote.backend.reviews.dto.ServiceReviewView;
import com.hpote.backend.reviews.service.ServiceReviewService;
import com.hpote.backend.service.dto.CreateServiceRequest;
import com.hpote.backend.service.dto.ServiceRequestView;
import com.hpote.backend.service.service.ServiceMarketplaceService;
import com.hpote.backend.user.model.User;
import com.hpote.backend.user.repository.UserRepository;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Validated
public class ServiceV1AdapterController {
    private final ProfessionalProfileService profileService;
    private final ServiceMarketplaceService marketplaceService;
    private final CommerceService commerceService;
    private final ServiceBookingRepository bookingRepository;
    private final ServiceReviewService reviewService;
    private final UserRepository userRepository;

    @PostMapping("/service-providers/me")
    public ResponseEntity<ApiResponseDto<ProfessionalProfileView>> registerProvider(
            Principal principal, @Valid @RequestBody ProviderRegistrationRequest request) {
        return ResponseEntity.ok(new ApiResponseDto<>(true, 200, "Service provider registration submitted",
                profileService.registerProvider(principal.getName(), request.professionIds())));
    }

    @PatchMapping("/service-providers/me")
    public ResponseEntity<ApiResponseDto<ProfessionalProfileView>> updateProvider(
            Principal principal, @Valid @RequestBody ProfessionalProfileRequest request) {
        return ResponseEntity.ok(new ApiResponseDto<>(true, 200, "Service provider profile updated",
                profileService.updateProfile(principal.getName(), request)));
    }

    @GetMapping("/service-providers/me")
    public ResponseEntity<ApiResponseDto<ProfessionalProfileView>> getProvider(Principal principal) {
        return ResponseEntity.ok(new ApiResponseDto<>(true, 200, "Service provider profile retrieved",
                profileService.getMyProfile(principal.getName())));
    }

    @PostMapping("/service-providers/me/skills")
    public ResponseEntity<ApiResponseDto<Map<String, Object>>> addSkill(
            Principal principal, @Valid @RequestBody SkillRequest request) {
        Profession profession = profileService.addSkill(principal.getName(), request.professionId());
        return ResponseEntity.ok(new ApiResponseDto<>(true, 200, "Skill added",
                Map.of("id", profession.getId(), "name", profession.getName())));
    }

    @PostMapping("/service-requests")
    public ResponseEntity<ApiResponseDto<ServiceRequestView>> createServiceRequest(
            Principal principal, @Valid @RequestBody CreateServiceRequest request) {
        return ResponseEntity.ok(new ApiResponseDto<>(true, 200, "Service request created",
                marketplaceService.createRequest(principal.getName(), request)));
    }

    @GetMapping("/service-requests")
    public ResponseEntity<ApiResponseDto<java.util.List<ServiceRequestView>>> getServiceRequests(Principal principal) {
        return ResponseEntity.ok(new ApiResponseDto<>(true, 200, "Your service requests",
                marketplaceService.getMyRequests(principal.getName())));
    }

    @GetMapping("/service-requests/available")
    public ResponseEntity<ApiResponseDto<java.util.List<ServiceRequestView>>> getAvailableServiceRequests(
            Principal principal) {
        return ResponseEntity.ok(new ApiResponseDto<>(true, 200, "Available service requests",
                marketplaceService.getAvailableRequests(principal.getName())));
    }

    @PostMapping("/service-bookings/{id}/complete")
    public ResponseEntity<ApiResponseDto<Map<String, Object>>> completeBooking(
            Principal principal, @PathVariable String id) {
        ServiceBooking booking = commerceService.serviceBookingUpdate(principal.getName(), id, "COMPLETE", null);
        return ResponseEntity.ok(new ApiResponseDto<>(true, 200, "Service booking completed",
                Map.of("id", booking.getId(), "status", booking.getStatus())));
    }

    @PostMapping("/service-bookings/{id}/reviews")
    public ResponseEntity<ApiResponseDto<ServiceReviewView>> reviewBooking(
            Principal principal,
            @PathVariable String id,
            @Valid @RequestBody CreateServiceReviewRequest request) {
        User customer = userRepository.findByEmail(principal.getName())
                .or(() -> userRepository.findByPhone(principal.getName()))
                .orElseThrow(() -> new ApiExceptionDto("Authenticated user not found"));
        ServiceBooking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ApiExceptionDto("Service booking not found"));
        if (!booking.getCustomerId().equals(customer.getId())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Only the customer who booked this service may review it");
        }
        if (!"COMPLETE".equalsIgnoreCase(booking.getStatus())) {
            throw new ApiExceptionDto("Only completed service bookings can be reviewed");
        }
        ServiceReviewView review = reviewService.createForBooking(
                principal.getName(), booking.getRequestId(), booking.getProviderUserId(), request);
        return ResponseEntity.ok(new ApiResponseDto<>(true, 200, "Review submitted", review));
    }

    public record SkillRequest(@jakarta.validation.constraints.NotBlank String professionId) {}
    public record ProviderRegistrationRequest(
            @jakarta.validation.constraints.NotEmpty
            java.util.List<@jakarta.validation.constraints.NotBlank String> professionIds) {}
}
