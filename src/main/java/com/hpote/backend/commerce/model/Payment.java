package com.hpote.backend.commerce.model;
import com.hpote.backend.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
@Entity @Table(name="ucp_payment")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Payment extends BaseEntity {
 private String orderId, externalReference;
 @Column(nullable=false) private String customerId, provider, currency;
 @Column(nullable=false) private BigDecimal amount;
 @Column(nullable=false) @Builder.Default private String status="INITIATED";
 private String idempotencyKey;
}
