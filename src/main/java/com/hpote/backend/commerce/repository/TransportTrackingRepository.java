package com.hpote.backend.commerce.repository;
import com.hpote.backend.commerce.model.TransportTracking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface TransportTrackingRepository extends JpaRepository<TransportTracking,String> { List<TransportTracking> findByBookingIdOrderByCreatedAtAsc(String bookingId); }
