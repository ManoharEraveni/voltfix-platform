package com.voltfix.dto;

import com.voltfix.entity.ServiceCategory;
import com.voltfix.entity.VehicleType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record HubServiceCreateRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 500) String description,
        @NotNull ServiceCategory category,
        @NotNull VehicleType vehicleType,
        @NotNull @DecimalMin("0.01") BigDecimal basePrice,
        @Min(10) int estimatedMinutes,
        @Min(0) int warrantyDays,
        boolean doorstepEligible) {
}
