package com.voltfix.dto;

import com.voltfix.entity.RepairService;
import java.math.BigDecimal;

public record HubServiceView(
        RepairService service,
        BigDecimal effectivePrice,
        BigDecimal customPrice,
        boolean availableAtHub,
        boolean hasCustomRate
) {
}
