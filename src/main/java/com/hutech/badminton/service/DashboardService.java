package com.hutech.badminton.service;

import com.hutech.badminton.dto.DashboardStatsDto;
import com.hutech.badminton.model.Booking;
import com.hutech.badminton.model.enums.BookingStatus;
import com.hutech.badminton.model.enums.CourtStatus;
import com.hutech.badminton.model.enums.PaymentStatus;
import com.hutech.badminton.model.enums.Role;
import com.hutech.badminton.repository.BookingRepository;
import com.hutech.badminton.repository.BookingSlotRepository;
import com.hutech.badminton.repository.CourtRepository;
import com.hutech.badminton.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private static final DateTimeFormatter SHORT_DATE_FMT = DateTimeFormatter.ofPattern("dd/MM");

    private final BookingRepository bookingRepository;
    private final BookingSlotRepository bookingSlotRepository;
    private final CourtRepository courtRepository;
    private final UserRepository userRepository;
    private final BookingService bookingService;

    public DashboardService(BookingRepository bookingRepository,
                            BookingSlotRepository bookingSlotRepository,
                            CourtRepository courtRepository,
                            UserRepository userRepository,
                            BookingService bookingService) {
        this.bookingRepository = bookingRepository;
        this.bookingSlotRepository = bookingSlotRepository;
        this.courtRepository = courtRepository;
        this.userRepository = userRepository;
        this.bookingService = bookingService;
    }

    @Transactional(readOnly = true)
    public DashboardStatsDto getStats() {
        LocalDate today = LocalDate.now();
        LocalDate startOfMonth = today.withDayOfMonth(1);
        LocalDate sevenDaysAgo = today.minusDays(6);
        LocalDate thirtyDaysAgo = today.minusDays(29);

        BigDecimal todayRevenue = bookingRepository.sumPaidRevenueBetween(
                today, today, PaymentStatus.PAID, BookingStatus.CANCELLED);
        BigDecimal monthRevenue = bookingRepository.sumPaidRevenueBetween(
                startOfMonth, today.plusDays(30), PaymentStatus.PAID, BookingStatus.CANCELLED);

        long todayBookings = bookingRepository.countByBookingDateAndStatusNot(today, BookingStatus.CANCELLED);
        long pendingBookings = bookingRepository.countByStatus(BookingStatus.PENDING);

        long activeCourts = courtRepository.countByStatus(CourtStatus.ACTIVE);
        long totalCourts = courtRepository.count();
        long totalCustomers = userRepository.countByRole(Role.CUSTOMER);

        int slotsPerCourtPerDay = bookingService.getCloseHour() - bookingService.getOpenHour();
        long totalCapacitySlotsToday = activeCourts * slotsPerCourtPerDay;
        long bookedSlotsToday = bookingSlotRepository.countActiveSlotsByDate(today);
        double occupancyPercent = totalCapacitySlotsToday == 0
                ? 0.0
                : Math.round((bookedSlotsToday * 1000.0) / totalCapacitySlotsToday) / 10.0;

        Map<LocalDate, BigDecimal> dailyMap = new LinkedHashMap<>();
        for (int i = 0; i < 7; i++) {
            dailyMap.put(sevenDaysAgo.plusDays(i), BigDecimal.ZERO);
        }
        for (Object[] row : bookingRepository.sumDailyRevenueBetween(
                sevenDaysAgo, today, PaymentStatus.PAID, BookingStatus.CANCELLED)) {
            LocalDate d = (LocalDate) row[0];
            BigDecimal amount = (BigDecimal) row[1];
            dailyMap.put(d, amount);
        }

        List<String> dailyLabels = new ArrayList<>();
        List<BigDecimal> dailyRevenues = new ArrayList<>();
        for (Map.Entry<LocalDate, BigDecimal> entry : dailyMap.entrySet()) {
            dailyLabels.add(entry.getKey().format(SHORT_DATE_FMT));
            dailyRevenues.add(entry.getValue());
        }

        List<String> courtLabels = new ArrayList<>();
        List<BigDecimal> courtRevenues = new ArrayList<>();
        for (Object[] row : bookingRepository.sumRevenueByCourtBetween(
                thirtyDaysAgo, today.plusDays(30), PaymentStatus.PAID, BookingStatus.CANCELLED)) {
            courtLabels.add((String) row[0]);
            courtRevenues.add((BigDecimal) row[1]);
        }

        List<Booking> todayActiveBookings = bookingRepository
                .findByBookingDateAndStatusNotOrderByCreatedAtDesc(today, BookingStatus.CANCELLED);
        bookingService.hydrateSlots(todayActiveBookings);

        return new DashboardStatsDto(
                todayRevenue,
                monthRevenue,
                todayBookings,
                pendingBookings,
                occupancyPercent,
                bookedSlotsToday,
                totalCapacitySlotsToday,
                activeCourts,
                totalCourts,
                totalCustomers,
                dailyLabels,
                dailyRevenues,
                courtLabels,
                courtRevenues,
                todayActiveBookings
        );
    }
}
