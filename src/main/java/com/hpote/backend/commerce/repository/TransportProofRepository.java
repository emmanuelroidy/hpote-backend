package com.hpote.backend.commerce.repository;
import com.hpote.backend.commerce.model.TransportProof;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface TransportProofRepository extends JpaRepository<TransportProof,String> { List<TransportProof> findByBookingId(String bookingId); }
