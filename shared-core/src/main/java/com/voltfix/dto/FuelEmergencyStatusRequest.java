package com.voltfix.dto;

import com.voltfix.entity.FuelEmergencyStatus;
import jakarta.validation.constraints.NotNull;

public record FuelEmergencyStatusRequest(@NotNull FuelEmergencyStatus status) {
}
