package com.hpote.backend.commerce.repository;
import com.hpote.backend.commerce.model.PaymentWebhook;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface PaymentWebhookRepository extends JpaRepository<PaymentWebhook,String> {
 Optional<PaymentWebhook> findByProviderAndIdempotencyKey(String provider,String idempotencyKey);
}
