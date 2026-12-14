package com.hpote.backend.commerce.model;
import com.hpote.backend.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="ucp_transport_request")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TransportRequest extends BaseEntity {
 @Column(nullable=false) private String customerId;
 private String cargo,pickupAddress,dropoffAddress;
 private Double pickupLat,pickupLng,dropoffLat,dropoffLng;
 @Column(nullable=false) @Builder.Default private String status="OPEN";
}
