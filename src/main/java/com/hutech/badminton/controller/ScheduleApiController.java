package com.hutech.badminton.controller;

import com.hutech.badminton.config.CustomUserDetails;
import com.hutech.badminton.dto.DailyScheduleDto;
import com.hutech.badminton.service.BookingService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/schedule")
public class ScheduleApiController {

    private final BookingService bookingService;

    public ScheduleApiController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public DailyScheduleDto getDailySchedule(
            @RequestParam(name = "date", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @AuthenticationPrincipal CustomUserDetails principal) {
        boolean isAdmin = principal != null && principal.isAdmin();
        return bookingService.getDailySchedule(date != null ? date : LocalDate.now(), isAdmin);
    }
}
