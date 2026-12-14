package com.hpote.backend.commerce.repository;
import com.hpote.backend.commerce.model.ServiceBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ServiceBookingRepository extends JpaRepository<ServiceBooking,String> {
 List<ServiceBooking> findByCustomerId(String customerId);
 List<ServiceBooking> findByProviderUserId(String providerUserId);
 boolean existsByQuoteId(String quoteId);
 boolean existsByRequestIdAndListingId(String requestId,String listingId);
}
