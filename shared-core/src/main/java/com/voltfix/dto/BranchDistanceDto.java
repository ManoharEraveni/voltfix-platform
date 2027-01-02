package com.voltfix.dto;

import com.voltfix.entity.Branch;
import java.math.BigDecimal;

public record BranchDistanceDto(
        Branch branch,
        BigDecimal distanceKm,
        int estimatedArrivalMinutes,
        int activeMechanicsCount
) {
}
