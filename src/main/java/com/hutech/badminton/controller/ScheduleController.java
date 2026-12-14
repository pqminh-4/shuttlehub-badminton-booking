package com.hutech.badminton.controller;

import com.hutech.badminton.config.CustomUserDetails;
import com.hutech.badminton.dto.DailyScheduleDto;
import com.hutech.badminton.model.enums.PaymentMethod;
import com.hutech.badminton.service.AddonServiceManager;
import com.hutech.badminton.service.BookingService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Controller
public class ScheduleController {

    private final BookingService bookingService;
    private final AddonServiceManager addonServiceManager;

    public ScheduleController(BookingService bookingService,
                              AddonServiceManager addonServiceManager) {
        this.bookingService = bookingService;
        this.addonServiceManager = addonServiceManager;
    }

    @GetMapping("/schedule")
    public String showSchedule(@RequestParam(name = "date", required = false)
                               @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                               @AuthenticationPrincipal CustomUserDetails principal,
                               Model model) {
        LocalDate today = LocalDate.now();
        LocalDate selectedDate = (date == null || date.isBefore(today)) ? today : date;
        if (selectedDate.isAfter(today.plusDays(30))) {
            selectedDate = today.plusDays(30);
        }

        boolean isAdmin = principal != null && principal.isAdmin();
        DailyScheduleDto schedule = bookingService.getDailySchedule(selectedDate, isAdmin);

        List<LocalDate> quickDates = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            quickDates.add(today.plusDays(i));
        }

        model.addAttribute("schedule", schedule);
        model.addAttribute("selectedDate", selectedDate);
        model.addAttribute("today", today);
        model.addAttribute("maxDate", today.plusDays(30));
        model.addAttribute("quickDates", quickDates);
        model.addAttribute("addonServices", addonServiceManager.findAvailableForBooking());
        model.addAttribute("paymentMethods", PaymentMethod.values());
        model.addAttribute("cancelCutoffHours", bookingService.getCancelCutoffHours());
        model.addAttribute("activeNav", "schedule");
        return "schedule/index";
    }
}
