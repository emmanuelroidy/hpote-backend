package com.hpote.backend.commerce.repository;
import com.hpote.backend.commerce.model.TransportProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface TransportProviderRepository extends JpaRepository<TransportProvider,String> {
 Optional<TransportProvider> findByUserId(String userId);
 java.util.List<TransportProvider> findByStatus(String status);
}
