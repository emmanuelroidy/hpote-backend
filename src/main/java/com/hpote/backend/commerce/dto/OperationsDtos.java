package com.hpote.backend.commerce.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class OperationsDtos {
 public record CategoryView(String id,String name,String parentId,Boolean isActive) {}
 public record CategoryCreate(@NotBlank String name,String parentId) {}
 public record CategoryStatusUpdate(@NotNull Boolean active) {}
 public record VerificationView(String id,String type,String name,String status,LocalDateTime createdAt) {}
 public record VerificationDecision(@NotBlank String decision,@NotBlank String reason) {}
 public record DisputeCreate(@NotBlank String subject,String description,String orderId) {}
 public record DisputeDecision(@NotBlank String decision,@NotBlank String resolution) {}
 public record AuditView(String id,String actorId,String action,String resourceType,String resourceId,String details,LocalDateTime createdAt) {}
 public record ReportOverview(
  long users,long enabledUsers,long businesses,long activeBusinesses,
  long pendingVerifications,long professionalVerifications,long transportVerifications,
  long openDisputes,long serviceRequests,long transportRequests,long payments) {}
 public record PageResponse<T>(java.util.List<T> content,long totalElements,int totalPages,int number,int size) {
  public static <T> PageResponse<T> from(org.springframework.data.domain.Page<T> page) {
   return new PageResponse<>(page.getContent(),page.getTotalElements(),page.getTotalPages(),page.getNumber(),page.getSize());
  }
 }
}
