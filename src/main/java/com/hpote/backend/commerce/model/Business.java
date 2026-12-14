package com.hpote.backend.commerce.model;
import com.hpote.backend.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name="ucp_business")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Business extends BaseEntity {
 @Column(nullable=false) private String ownerId;
 @Column(nullable=false) private String name;
 private String description;
 @Column(nullable=false) @Builder.Default private String status="ACTIVE";
 private Double latitude, longitude;
}
