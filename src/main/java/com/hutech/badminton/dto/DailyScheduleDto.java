package com.hutech.badminton.dto;

import java.time.LocalDate;
import java.util.List;

public record DailyScheduleDto(
        LocalDate date,
        String dayTypeLabel,
        int openHour,
        int closeHour,
        List<Integer> hours,
        List<CourtScheduleRowDto> courts
) {
}
