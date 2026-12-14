package com.hpote.backend.commerce.model;
import com.hpote.backend.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="ucp_transport_proof")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TransportProof extends BaseEntity {
 @Column(nullable=false) private String bookingId, mediaUrl;
 @Column(nullable=false) @Builder.Default private String proofType="DELIVERY";
 private String note;
}
