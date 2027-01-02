package com.voltfix.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record FuelEmergencyCreateRequest(
        @NotBlank @Size(max = 100) String customerName,
        @NotBlank @Pattern(regexp = "^[6-9]\\d{9}$") String customerPhone,
        @Size(max = 120) String vehicleDetails,
        @NotNull @Min(1) @Max(20) Integer litersRequested,
        @NotBlank @Size(max = 100) String areaName,
        @NotBlank @Size(max = 255) String addressLine,
        Double latitude,
        Double longitude) {
}
