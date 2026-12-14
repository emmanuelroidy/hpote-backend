package com.hpote.backend.commerce.model;
import com.hpote.backend.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name="ucp_branch")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Branch extends BaseEntity {
 @Column(nullable=false) private String businessId;
 @Column(nullable=false) private String name;
 private String address;
 private Double latitude, longitude;
 @Column(nullable=false) @Builder.Default private String status="ACTIVE";
}
