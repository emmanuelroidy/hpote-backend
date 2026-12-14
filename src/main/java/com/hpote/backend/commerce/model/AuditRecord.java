package com.hpote.backend.commerce.model;
import com.hpote.backend.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name="ucp_audit")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuditRecord extends BaseEntity {
 @Column(nullable=false) private String actorId, action, resourceType;
 private String resourceId, details;
}
