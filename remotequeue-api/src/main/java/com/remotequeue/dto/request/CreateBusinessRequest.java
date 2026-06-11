package com.remotequeue.dto.request;

import com.remotequeue.enums.BusinessType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateBusinessRequest {

    @NotBlank(message = "Business name is required")
    @Size(min = 2, max = 200, message = "Name must be 2-200 characters")
    private String name;

    @NotNull(message = "Business type is required")
    private BusinessType type;

    @Size(max = 1000, message = "Description max 1000 characters")
    private String description;

    private String address;
    private String city;
    private Double latitude;
    private Double longitude;
    private String phone;
    private String operatingHours;
    private String imageUrl;
}
