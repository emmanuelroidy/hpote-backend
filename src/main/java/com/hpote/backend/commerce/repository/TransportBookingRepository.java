package com.hpote.backend.commerce.repository;
import com.hpote.backend.commerce.model.TransportBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface TransportBookingRepository extends JpaRepository<TransportBooking,String> {
 List<TransportBooking> findByCustomerId(String customerId);
 List<TransportBooking> findByProviderId(String providerId);
}
