package com.hpote.backend.commerce.repository;
import com.hpote.backend.commerce.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface PaymentRepository extends JpaRepository<Payment,String> {
 Optional<Payment> findByCustomerIdAndIdempotencyKey(String customerId,String idempotencyKey);
}
