package com.hpote.backend.commerce.repository;
import com.hpote.backend.commerce.model.ServiceQuote;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ServiceQuoteRepository extends JpaRepository<ServiceQuote,String> {
 List<ServiceQuote> findByRequestId(String requestId);
 List<ServiceQuote> findByRequestIdAndStatus(String requestId,String status);
}
