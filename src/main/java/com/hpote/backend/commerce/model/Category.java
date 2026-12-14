package com.hpote.backend.commerce.model;

import com.hpote.backend.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="ucp_category")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Category extends BaseEntity {
 @Column(nullable=false) private String name;
 private String parentId;
 @Column(nullable=false) @Builder.Default private Boolean isActive=true;
}
