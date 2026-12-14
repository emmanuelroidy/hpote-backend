package com.hpote.backend.commerce.model;
import com.hpote.backend.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
@Entity @Table(name="ucp_transport_quote")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TransportQuote extends BaseEntity {
 @Column(nullable=false) private String requestId,providerId;
 @Column(nullable=false) private BigDecimal amount;
 @Column(nullable=false) private String currency;
 @Column(nullable=false) @Builder.Default private String status="PENDING";
}
