package com.voltfix.messaging;

import java.time.LocalDateTime;

public record BookingCreatedEvent(
        Long bookingId,
        String bookingCode,
        Long branchId,
        String customerName,
        String customerPhone,
        String customerEmail,
        LocalDateTime createdAt) {
}
