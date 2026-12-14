package com.hpote.backend.commerce.model;
import com.hpote.backend.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.util.HashSet;
import java.util.Set;

@Entity @Table(name="ucp_business_member",
 uniqueConstraints=@UniqueConstraint(columnNames={"business_id","user_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BusinessMember extends BaseEntity {
 @Column(name="business_id",nullable=false) private String businessId;
 @Column(name="user_id",nullable=false) private String userId;
 @Column(nullable=false) private String role;
 @Column(nullable=false) @Builder.Default private String status="ACTIVE";
 @Builder.Default
 @ElementCollection(fetch=FetchType.EAGER)
 @CollectionTable(name="ucp_business_member_branch", joinColumns=@JoinColumn(name="business_member_id"))
 @Column(name="branch_id", nullable=false)
 private Set<String> branchIds=new HashSet<>();
}
