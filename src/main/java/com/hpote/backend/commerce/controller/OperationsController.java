package com.hpote.backend.commerce.controller;

import com.hpote.backend.commerce.dto.OperationsDtos.*;
import com.hpote.backend.commerce.model.Dispute;
import com.hpote.backend.commerce.service.OperationsService;
import com.hpote.backend.common.ApiResponseDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class OperationsController {
 private final OperationsService operations;

 @GetMapping("/admin/reports/overview")
 public ResponseEntity<ApiResponseDto<ReportOverview>> reportOverview(Principal principal) {
  return ResponseEntity.ok(new ApiResponseDto<>(true,200,"Admin report overview",operations.overview(principal.getName())));
 }

 @GetMapping("/admin/verifications")
 public ResponseEntity<ApiResponseDto<PageResponse<VerificationView>>> verifications(
  Principal principal,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size) {
  return ResponseEntity.ok(new ApiResponseDto<>(true,200,"Verification queue",
   operations.verifications(principal.getName(),PageRequest.of(page,Math.min(size,100)))));
 }

 @PostMapping("/admin/verifications/{id}/decision")
 public ResponseEntity<ApiResponseDto<VerificationView>> verificationDecision(
  Principal principal,@PathVariable String id,@Valid @RequestBody VerificationDecision request) {
  return ResponseEntity.ok(new ApiResponseDto<>(true,200,"Verification decision recorded",
   operations.decideVerification(principal.getName(),id,request)));
 }

 @GetMapping("/categories")
 public ResponseEntity<ApiResponseDto<PageResponse<CategoryView>>> categories(
  @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size) {
  return ResponseEntity.ok(new ApiResponseDto<>(true,200,"Categories",
   operations.categories(PageRequest.of(page,Math.min(size,100)))));
 }

 @GetMapping("/admin/categories")
 public ResponseEntity<ApiResponseDto<PageResponse<CategoryView>>> adminCategories(
  Principal principal,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size) {
  return ResponseEntity.ok(new ApiResponseDto<>(true,200,"Admin categories",
   operations.adminCategories(principal.getName(),PageRequest.of(page,Math.min(size,100)))));
 }

 @PostMapping("/admin/categories")
 public ResponseEntity<ApiResponseDto<CategoryView>> createCategory(
  Principal principal,@Valid @RequestBody CategoryCreate request) {
  return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponseDto<>(true,201,"Category created",
   operations.createCategory(principal.getName(),request)));
 }

 @PatchMapping("/admin/categories/{id}/status")
 public ResponseEntity<ApiResponseDto<CategoryView>> updateCategoryStatus(
  Principal principal,@PathVariable String id,@Valid @RequestBody CategoryStatusUpdate request) {
  return ResponseEntity.ok(new ApiResponseDto<>(true,200,"Category status updated",
   operations.updateCategoryStatus(principal.getName(),id,request)));
 }

 @GetMapping("/admin/disputes")
 public ResponseEntity<ApiResponseDto<PageResponse<Dispute>>> disputes(
  Principal principal,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size) {
  return ResponseEntity.ok(new ApiResponseDto<>(true,200,"Dispute queue",
   operations.disputes(principal.getName(),PageRequest.of(page,Math.min(size,100)))));
 }

 @PostMapping("/disputes")
 public ResponseEntity<ApiResponseDto<Dispute>> createDispute(
  Principal principal,@Valid @RequestBody DisputeCreate request) {
  return ResponseEntity.ok(new ApiResponseDto<>(true,200,"Dispute opened",operations.createDispute(principal.getName(),request)));
 }

 @PostMapping("/admin/disputes/{id}/decision")
 public ResponseEntity<ApiResponseDto<Dispute>> disputeDecision(
  Principal principal,@PathVariable String id,@Valid @RequestBody DisputeDecision request) {
  return ResponseEntity.ok(new ApiResponseDto<>(true,200,"Dispute decision recorded",operations.decideDispute(principal.getName(),id,request)));
 }

 @GetMapping("/admin/audit")
 public ResponseEntity<ApiResponseDto<PageResponse<AuditView>>> audit(
  Principal principal,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size) {
  return ResponseEntity.ok(new ApiResponseDto<>(true,200,"Audit records",
   operations.audit(principal.getName(),PageRequest.of(page,Math.min(size,100)))));
 }
}
