package com.hpote.backend.commerce.model;
import com.hpote.backend.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
@Entity @Table(name="ucp_inventory_ledger")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class InventoryLedger extends BaseEntity {
 @Column(nullable=false) private String inventoryId, actorId;
 @Column(nullable=false) private BigDecimal delta, balanceAfter;
 private String reason;
}
