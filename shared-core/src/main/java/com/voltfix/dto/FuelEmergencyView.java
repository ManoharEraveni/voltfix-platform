package com.voltfix.dto;

import com.voltfix.entity.FuelEmergencyRequest;
import com.voltfix.entity.FuelEmergencyStatus;

import java.time.LocalDateTime;

public record FuelEmergencyView(
        Long id,
        String requestCode,
        String customerName,
        String customerPhone,
        String vehicleDetails,
        Integer litersRequested,
        String areaName,
        String addressLine,
        Double latitude,
        Double longitude,
        FuelEmergencyStatus status,
        String petrolBunkName,
        String petrolBunkPhone,
        Long assignedMemberId,
        String assignedMemberName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static FuelEmergencyView from(FuelEmergencyRequest request) {
        return new FuelEmergencyView(request.getId(), request.getRequestCode(), request.getCustomerName(),
                request.getCustomerPhone(), request.getVehicleDetails(), request.getLitersRequested(),
                request.getAreaName(), request.getAddressLine(), request.getLatitude(), request.getLongitude(),
                request.getStatus(), request.getPetrolBunk().getName(), request.getPetrolBunk().getPhone(),
                request.getAssignedMember() == null ? null : request.getAssignedMember().getId(),
                request.getAssignedMember() == null ? null : request.getAssignedMember().getFullName(),
                request.getCreatedAt(), request.getUpdatedAt());
    }
}
