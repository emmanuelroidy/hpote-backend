package com.hpote.backend.commerce.model;

import com.hpote.backend.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name="ucp_dispute")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Dispute extends BaseEntity {
 @Column(nullable=false) private String customerId;
 private String orderId;
 @Column(nullable=false) private String subject;
 private String description;
 @Column(nullable=false) @Builder.Default private String status="OPEN";
 private String resolution;
 private String resolvedBy;
 private LocalDateTime resolvedAt;
}
