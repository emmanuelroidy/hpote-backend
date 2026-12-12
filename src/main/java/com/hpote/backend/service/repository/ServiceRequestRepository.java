package com.hpote.backend.service.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hpote.backend.service.models.ServiceRequest;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, String> {

    List<ServiceRequest> findAllByOrderByCreatedAtDesc();

    List<ServiceRequest> findBySharedToCommunityTrueOrderByCreatedAtDesc(Pageable pageable);

    List<ServiceRequest> findByRequesterIdOrderByCreatedAtDesc(String requesterId);

    List<ServiceRequest> findByStatus_NameAndProfession_IdOrderByCreatedAtDesc(
            String status, String professionId);

    Optional<ServiceRequest> findByIdAndRequesterId(String id, String requesterId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select request
            from ServiceRequest request
            where request.id = :requestId and request.requester.id = :requesterId
            """)
    Optional<ServiceRequest> findByIdAndRequesterIdForUpdate(
            @Param("requestId") String requestId,
            @Param("requesterId") String requesterId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select request from ServiceRequest request where request.id = :requestId")
    Optional<ServiceRequest> findByIdForUpdate(@Param("requestId") String requestId);
}
