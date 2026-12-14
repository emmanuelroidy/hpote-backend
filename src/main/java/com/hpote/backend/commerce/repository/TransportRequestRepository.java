package com.hpote.backend.commerce.repository;
import com.hpote.backend.commerce.model.TransportRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface TransportRequestRepository extends JpaRepository<TransportRequest,String> {
 List<TransportRequest> findByStatus(String status);
 List<TransportRequest> findByCustomerId(String customerId);
}
