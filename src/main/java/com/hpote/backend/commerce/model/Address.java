package com.hpote.backend.commerce.model;
import com.hpote.backend.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="ucp_address")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Address extends BaseEntity {
 @Column(nullable=false) private String userId;
 private String label;
 private String address;
 private Double latitude, longitude;
}
