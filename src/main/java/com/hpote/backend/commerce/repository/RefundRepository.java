package com.hpote.backend.commerce.repository;
import com.hpote.backend.commerce.model.Refund;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface RefundRepository extends JpaRepository<Refund,String> {
 Optional<Refund> findByRequesterIdAndIdempotencyKey(String requesterId,String idempotencyKey);
}
