package com.hpote.backend.commerce.model;
import com.hpote.backend.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="ucp_transport_booking")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TransportBooking extends BaseEntity {
 @Column(nullable=false) private String requestId,quoteId,providerId,customerId;
 @Column(nullable=false) @Builder.Default private String status="BOOKED";
}
