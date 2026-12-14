package com.hutech.badminton.dto;

import java.math.BigDecimal;
import java.util.List;

public record CourtScheduleRowDto(
        Long courtId,
        String courtCode,
        String courtName,
        String courtType,
        String courtTypeLabel,
        String surfaceType,
        BigDecimal basePrice,
        String courtStatus,
        List<ScheduleSlotDto> slots
) {
}
