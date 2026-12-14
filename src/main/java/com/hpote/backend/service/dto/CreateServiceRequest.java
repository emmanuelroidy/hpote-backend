package com.hpote.backend.service.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class CreateServiceRequest {

    @NotBlank
    private String professionId;

    @NotBlank
    @Size(max = 1000)
    private String description;

    @Size(max = 200)
    private String title;

    @Size(max = 2048)
    private String pictureUrl;

    @Size(max = 5)
    private List<@NotBlank @Size(max = 2048) String> pictureUrls;

    private Boolean shareToCommunity;

    @Size(max = 8)
    private List<@NotBlank @Size(max = 30) String> tags;

    @NotNull
    @DecimalMin("-90.0")
    @DecimalMax("90.0")
    private Double latitude;

    @NotNull
    @DecimalMin("-180.0")
    @DecimalMax("180.0")
    private Double longitude;
}
