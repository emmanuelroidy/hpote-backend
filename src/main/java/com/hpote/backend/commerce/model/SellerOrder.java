package com.hpote.backend.commerce.model;
import com.hpote.backend.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
@Entity @Table(name="ucp_seller_order")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SellerOrder extends BaseEntity {
 @Column(nullable=false) private String parentOrderId, businessId, branchId;
 @Column(nullable=false) private String status, currency;
 @Column(nullable=false) private BigDecimal subtotal;
}
