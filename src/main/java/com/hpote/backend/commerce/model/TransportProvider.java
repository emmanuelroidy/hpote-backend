package com.hpote.backend.commerce.model;
import com.hpote.backend.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="ucp_transport_provider")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TransportProvider extends BaseEntity {
 @Column(nullable=false) private String userId;
 private String name;
 @Column(nullable=false) @Builder.Default private String status="PENDING";
}
