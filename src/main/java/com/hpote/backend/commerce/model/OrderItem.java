package com.hpote.backend.commerce.model;
import com.hpote.backend.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
@Entity @Table(name="ucp_order_item")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderItem extends BaseEntity {
 @Column(nullable=false) private String sellerOrderId, variantId;
 @Column(nullable=false) private BigDecimal quantity, unitPrice;
}
