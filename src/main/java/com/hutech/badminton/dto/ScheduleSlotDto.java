package com.hutech.badminton.dto;

import java.math.BigDecimal;

public record ScheduleSlotDto(
        int hour,
        String timeLabel,
        String status,
        BigDecimal price,
        String pricingLabel,
        String bookingCode,
        String customerName
) {
}
