package com.hpote.backend.commerce.model;
import com.hpote.backend.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
@Entity @Table(name="ucp_parent_order")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ParentOrder extends BaseEntity {
 @Column(nullable=false) private String customerId;
 @Column(nullable=false) private String currency;
 @Column(nullable=false) private BigDecimal total;
 @Column(nullable=false) private String status;
 private String deliveryAddressId, idempotencyKey;
}
