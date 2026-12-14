package com.hutech.badminton.dto;

import com.hutech.badminton.model.Booking;

import java.math.BigDecimal;
import java.util.List;

public record DashboardStatsDto(
        BigDecimal todayRevenue,
        BigDecimal monthRevenue,
        long todayBookings,
        long pendingBookings,
        double todayOccupancyPercent,
        long bookedSlotsToday,
        long totalCapacitySlotsToday,
        long activeCourts,
        long totalCourts,
        long totalCustomers,
        List<String> dailyLabels,
        List<BigDecimal> dailyRevenues,
        List<String> courtLabels,
        List<BigDecimal> courtRevenues,
        List<Booking> todayActiveBookings
) {
}
