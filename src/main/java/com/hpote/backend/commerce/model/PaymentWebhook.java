package com.hpote.backend.commerce.model;
import com.hpote.backend.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="ucp_payment_webhook")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PaymentWebhook extends BaseEntity {
 @Column(nullable=false) private String provider, idempotencyKey;
 @Column(columnDefinition="text") private String payload;
 @Column(nullable=false) @Builder.Default private String status="RECEIVED";
 private String paymentId;
}
