package com.hpote.backend.commerce.model;
import com.hpote.backend.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="ucp_vehicle")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Vehicle extends BaseEntity {
 @Column(nullable=false) private String providerId;
 @Column(nullable=false) private String registrationNumber;
 private String vehicleType, capacity;
 @Column(nullable=false) @Builder.Default private String status="PENDING";
}
