package com.hpote.backend.commerce.model;
import com.hpote.backend.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity @Table(name="ucp_variant")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductVariant extends BaseEntity {
 @Column(nullable=false) private String productId;
 private String sku, name;
 @Column(nullable=false) private BigDecimal price;
 @Column(nullable=false) @Builder.Default private String currency="TZS";
 @Column(nullable=false) @Builder.Default private String status="ACTIVE";
}
