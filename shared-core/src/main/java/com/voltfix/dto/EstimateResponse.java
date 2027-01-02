package com.voltfix.dto;

import java.math.BigDecimal;
import java.util.List;

public record EstimateResponse(
        Long branchId,
        String branchCode,
        String branchName,
        String branchArea,
        String branchPhone,
        String branchWhatsapp,
        BigDecimal distanceKm,
        int estimatedArrivalMinutes,
        int estimatedRepairMinutes,
        List<ServiceLineItem> services,
        BigDecimal serviceSubtotal,
        BigDecimal doorstepCharge,
        BigDecimal expressCharge,
        BigDecimal taxableAmount,
        BigDecimal gstAmount,
        BigDecimal totalAmount,
        String distanceNote,
        boolean withinServiceRadius
) {
    public record ServiceLineItem(Long id, String name, BigDecimal price, int warrantyDays) {}
}
