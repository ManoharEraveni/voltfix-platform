package com.voltfix.dto;

import java.math.BigDecimal;

public record DashboardStatsDto(
        long totalBookings,
        long pendingBookings,
        long activeBookings,
        long completedBookings,
        long activeBranches,
        long activeMechanics,
        BigDecimal completedRevenue,
        BigDecimal projectedRevenue
) {
}
