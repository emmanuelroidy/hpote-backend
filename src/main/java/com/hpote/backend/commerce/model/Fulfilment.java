package com.hpote.backend.commerce.model;
import com.hpote.backend.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="ucp_fulfilment")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Fulfilment extends BaseEntity {
 @Column(nullable=false) private String sellerOrderId, method;
 @Column(nullable=false) @Builder.Default private String status="REQUESTED";
 private String transportBookingId;
}
