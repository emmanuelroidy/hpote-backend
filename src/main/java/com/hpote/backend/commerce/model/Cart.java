package com.hpote.backend.commerce.model;
import com.hpote.backend.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="ucp_cart")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Cart extends BaseEntity {
 @Column(nullable=false) private String userId;
 @Column(nullable=false) @Builder.Default private String currency="TZS";
 @Column(nullable=false) @Builder.Default private String status="ACTIVE";
}
