package com.hpote.backend.commerce.model;
import com.hpote.backend.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
@Entity @Table(name="ucp_service_listing")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ServiceListing extends BaseEntity {
 @Column(nullable=false) private String providerUserId;
 private String professionId;
 @Column(nullable=false) private String title;
 private String description;
 @Column(name="pricing_model",nullable=false) @Builder.Default private String pricingModel="QUOTE";
 private BigDecimal price;
 private String currency;
 @Column(name="service_mode",nullable=false) @Builder.Default private String serviceMode="ONSITE";
 private String coverage;
 @Column(nullable=false) @Builder.Default private String status="ACTIVE";
}
