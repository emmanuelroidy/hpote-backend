package com.hpote.backend.commerce.model;
import com.hpote.backend.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity @Table(name="ucp_inventory", uniqueConstraints=@UniqueConstraint(columnNames={"branch_id","variant_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Inventory extends BaseEntity {
 @Column(name="branch_id",nullable=false) private String branchId;
 @Column(name="variant_id",nullable=false) private String variantId;
 @Column(nullable=false) @Builder.Default private BigDecimal quantity=BigDecimal.ZERO;
}
