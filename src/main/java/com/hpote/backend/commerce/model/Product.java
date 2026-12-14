package com.hpote.backend.commerce.model;
import com.hpote.backend.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name="ucp_product")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Product extends BaseEntity {
 @Column(nullable=false) private String businessId;
 private String categoryId;
 @Column(nullable=false) private String name;
 private String description;
 @Column(nullable=false) @Builder.Default private String status="ACTIVE";
}
