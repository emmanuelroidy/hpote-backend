package com.hpote.backend.commerce.model;
import com.hpote.backend.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
@Entity @Table(name="ucp_refund")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Refund extends BaseEntity {
 @Column(nullable=false) private String paymentId, requesterId;
 @Column(nullable=false) private BigDecimal amount;
 @Column(nullable=false) private String currency;
 private String reason;
 @Column(nullable=false) @Builder.Default private String status="REQUESTED";
 private String idempotencyKey;
}
