package com.hpote.backend.commerce.model;
import com.hpote.backend.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="ucp_transport_tracking")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TransportTracking extends BaseEntity {
 @Column(nullable=false) private String bookingId;
 @Column(nullable=false) private Double latitude, longitude;
 private String note;
}
