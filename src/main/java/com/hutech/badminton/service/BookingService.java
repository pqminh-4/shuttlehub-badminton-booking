package com.hutech.badminton.service;

import com.hutech.badminton.dto.BookingCreateForm;
import com.hutech.badminton.dto.CourtScheduleRowDto;
import com.hutech.badminton.dto.DailyScheduleDto;
import com.hutech.badminton.dto.ScheduleSlotDto;
import com.hutech.badminton.dto.SlotPriceQuote;
import com.hutech.badminton.exception.BusinessException;
import com.hutech.badminton.exception.ResourceNotFoundException;
import com.hutech.badminton.model.AddonService;
import com.hutech.badminton.model.Booking;
import com.hutech.badminton.model.BookingServiceItem;
import com.hutech.badminton.model.BookingSlot;
import com.hutech.badminton.model.Court;
import com.hutech.badminton.model.PricingRule;
import com.hutech.badminton.model.User;
import com.hutech.badminton.model.enums.BookingStatus;
import com.hutech.badminton.model.enums.CourtStatus;
import com.hutech.badminton.model.enums.PaymentMethod;
import com.hutech.badminton.model.enums.PaymentStatus;
import com.hutech.badminton.repository.AddonServiceRepository;
import com.hutech.badminton.repository.BookingRepository;
import com.hutech.badminton.repository.BookingSlotRepository;
import com.hutech.badminton.repository.CourtRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class BookingService {

    private static final DateTimeFormatter CODE_DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final BookingRepository bookingRepository;
    private final BookingSlotRepository bookingSlotRepository;
    private final CourtRepository courtRepository;
    private final AddonServiceRepository addonServiceRepository;
    private final PricingService pricingService;

    private final int openHour;
    private final int closeHour;
    private final int cancelCutoffHours;

    public BookingService(BookingRepository bookingRepository,
                          BookingSlotRepository bookingSlotRepository,
                          CourtRepository courtRepository,
                          AddonServiceRepository addonServiceRepository,
                          PricingService pricingService,
                          @Value("${app.booking.open-hour:5}") int openHour,
                          @Value("${app.booking.close-hour:23}") int closeHour,
                          @Value("${app.booking.cancel-cutoff-hours:2}") int cancelCutoffHours) {
        this.bookingRepository = bookingRepository;
        this.bookingSlotRepository = bookingSlotRepository;
        this.courtRepository = courtRepository;
        this.addonServiceRepository = addonServiceRepository;
        this.pricingService = pricingService;
        this.openHour = openHour;
        this.closeHour = closeHour;
        this.cancelCutoffHours = cancelCutoffHours;
    }

    public int getOpenHour() {
        return openHour;
    }

    public int getCloseHour() {
        return closeHour;
    }

    public int getCancelCutoffHours() {
        return cancelCutoffHours;
    }

    @Transactional(readOnly = true)
    public DailyScheduleDto getDailySchedule(LocalDate date, boolean includeAdminMeta) {
        LocalDate targetDate = (date == null) ? LocalDate.now() : date;
        LocalDateTime now = LocalDateTime.now();

        List<Court> courts = courtRepository.findAllByOrderByDisplayOrderAscIdAsc();
        List<PricingRule> activeRules = pricingService.findActiveRules();
        List<BookingSlot> activeSlots = bookingSlotRepository.findActiveSlotsByDate(targetDate);

        Map<String, BookingSlot> lockMap = new HashMap<>();
        for (BookingSlot slot : activeSlots) {
            if (slot.getSlotLockKey() != null) {
                lockMap.put(slot.getSlotLockKey(), slot);
            }
        }

        List<Integer> hours = new ArrayList<>();
        for (int h = openHour; h < closeHour; h++) {
            hours.add(h);
        }

        List<CourtScheduleRowDto> rows = new ArrayList<>();
        for (Court court : courts) {
            List<ScheduleSlotDto> slotDtos = new ArrayList<>();
            for (int h : hours) {
                SlotPriceQuote quote = pricingService.quoteSlot(court, targetDate, h, activeRules);
                String lockKey = BookingSlot.buildLockKey(court.getId(), targetDate, h);
                BookingSlot booked = lockMap.get(lockKey);

                String status;
                String bookingCode = null;
                String customerName = null;

                if (court.getStatus() == CourtStatus.MAINTENANCE) {
                    status = "MAINTENANCE";
                } else if (booked != null) {
                    status = "BOOKED";
                    if (includeAdminMeta && booked.getBooking() != null) {
                        bookingCode = booked.getBooking().getBookingCode();
                        customerName = booked.getBooking().getCustomerName();
                    }
                } else {
                    LocalDateTime slotStart = LocalDateTime.of(targetDate, LocalTime.of(h, 0));
                    status = slotStart.isBefore(now) ? "PAST" : "AVAILABLE";
                }

                slotDtos.add(new ScheduleSlotDto(
                        h,
                        String.format("%02d:00–%02d:00", h, h + 1),
                        status,
                        quote.unitPrice(),
                        quote.pricingLabel(),
                        bookingCode,
                        customerName
                ));
            }
            rows.add(new CourtScheduleRowDto(
                    court.getId(),
                    court.getCode(),
                    court.getName(),
                    court.getCourtType().name(),
                    court.getCourtType().getDisplayName(),
                    court.getSurfaceType(),
                    court.getBasePrice(),
                    court.getStatus().name(),
                    slotDtos
            ));
        }

        return new DailyScheduleDto(
                targetDate,
                pricingService.resolveDayType(targetDate).getDisplayName(),
                openHour,
                closeHour,
                hours,
                rows
        );
    }

    @Transactional
    public Booking createCustomerBooking(BookingCreateForm form, User customer) {
        if (customer == null) {
            throw new BusinessException("Bạn cần đăng nhập để đặt sân.");
        }
        return createBookingInternal(form, customer, false, LocalDateTime.now());
    }

    @Transactional
    public Booking createWalkInBooking(BookingCreateForm form) {
        if (form.getCustomerName() == null || form.getCustomerName().isBlank()) {
            throw new BusinessException("Vui lòng nhập họ tên khách hàng vãng lai.");
        }
        if (form.getCustomerPhone() == null || !form.getCustomerPhone().trim().matches("^0\\d{9,10}$")) {
            throw new BusinessException("Số điện thoại khách hàng phải gồm 10–11 chữ số và bắt đầu bằng số 0.");
        }
        return createBookingInternal(form, null, true, LocalDateTime.now());
    }

    Booking createBookingInternal(BookingCreateForm form, User customer, boolean walkIn, LocalDateTime now) {
        Court court = courtRepository.findById(form.getCourtId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sân cầu lông đã chọn."));
        if (court.getStatus() != CourtStatus.ACTIVE) {
            throw new BusinessException("Sân '" + court.getName() + "' hiện đang bảo trì, không thể đặt lịch.");
        }

        LocalDate bookingDate = form.getBookingDate();
        if (bookingDate == null) {
            throw new BusinessException("Vui lòng chọn ngày đặt sân.");
        }
        if (bookingDate.isBefore(now.toLocalDate())) {
            throw new BusinessException("Không thể đặt sân cho ngày trong quá khứ.");
        }
        if (bookingDate.isAfter(now.toLocalDate().plusDays(30))) {
            throw new BusinessException("Hệ thống chỉ hỗ trợ đặt trước tối đa 30 ngày.");
        }

        if (form.getSelectedHours() == null || form.getSelectedHours().isEmpty()) {
            throw new BusinessException("Vui lòng chọn ít nhất 1 khung giờ chơi.");
        }

        TreeSet<Integer> uniqueHours = new TreeSet<>(form.getSelectedHours());
        if (uniqueHours.size() > 6) {
            throw new BusinessException("Mỗi đơn chỉ được đặt tối đa 6 khung giờ.");
        }

        List<PricingRule> activeRules = pricingService.findActiveRules();
        Booking booking = new Booking();
        booking.setBookingCode(generateUniqueBookingCode(bookingDate));
        booking.setCourt(court);
        booking.setBookingDate(bookingDate);

        if (walkIn) {
            booking.setUser(null);
            booking.setCustomerName(form.getCustomerName().trim());
            booking.setCustomerPhone(form.getCustomerPhone().trim());
            booking.setStatus(BookingStatus.CONFIRMED);
            booking.setPaymentStatus(form.isPaidImmediately() ? PaymentStatus.PAID : PaymentStatus.UNPAID);
        } else {
            booking.setUser(customer);
            booking.setCustomerName((form.getCustomerName() != null && !form.getCustomerName().isBlank())
                    ? form.getCustomerName().trim() : customer.getFullName());
            booking.setCustomerPhone((form.getCustomerPhone() != null && !form.getCustomerPhone().isBlank())
                    ? form.getCustomerPhone().trim() : customer.getPhone());
            booking.setStatus(BookingStatus.PENDING);
            booking.setPaymentStatus(PaymentStatus.UNPAID);
        }

        booking.setPaymentMethod(form.getPaymentMethod() != null ? form.getPaymentMethod() : PaymentMethod.CASH);
        booking.setNotes(form.getNotes() != null ? form.getNotes().trim() : null);

        BigDecimal courtAmount = BigDecimal.ZERO;
        for (int hour : uniqueHours) {
            if (hour < openHour || hour >= closeHour) {
                throw new BusinessException("Khung giờ " + hour + ":00 nằm ngoài giờ hoạt động ("
                        + openHour + ":00 – " + closeHour + ":00).");
            }
            LocalDateTime slotStart = LocalDateTime.of(bookingDate, LocalTime.of(hour, 0));
            if (slotStart.isBefore(now)) {
                throw new BusinessException(String.format("Khung giờ %02d:00–%02d:00 đã qua, không thể đặt.", hour, hour + 1));
            }

            String lockKey = BookingSlot.buildLockKey(court.getId(), bookingDate, hour);
            if (bookingSlotRepository.existsBySlotLockKey(lockKey)) {
                throw new BusinessException(String.format(
                        "Khung giờ %02d:00–%02d:00 tại %s ngày %s đã có người đặt. Vui lòng chọn khung giờ khác.",
                        hour, hour + 1, court.getName(), bookingDate));
            }

            SlotPriceQuote quote = pricingService.quoteSlot(court, bookingDate, hour, activeRules);
            BookingSlot slot = new BookingSlot(court, bookingDate, hour, quote.unitPrice(), quote.pricingLabel());
            booking.addSlot(slot);
            courtAmount = courtAmount.add(quote.unitPrice());
        }

        BigDecimal serviceAmount = BigDecimal.ZERO;
        if (form.getServiceQuantities() != null && !form.getServiceQuantities().isEmpty()) {
            for (Map.Entry<Long, Integer> entry : form.getServiceQuantities().entrySet()) {
                Integer qty = entry.getValue();
                if (qty == null || qty <= 0) {
                    continue;
                }
                if (qty > 20) {
                    throw new BusinessException("Số lượng mỗi dịch vụ tối đa là 20 cho một đơn.");
                }
                AddonService service = addonServiceRepository.findById(entry.getKey())
                        .orElseThrow(() -> new ResourceNotFoundException("Dịch vụ phụ trợ #" + entry.getKey() + " không tồn tại."));
                if (!service.isActive()) {
                    throw new BusinessException("Dịch vụ '" + service.getName() + "' hiện tạm ngưng phục vụ.");
                }
                if (service.getStockQuantity() < qty) {
                    throw new BusinessException("Dịch vụ '" + service.getName() + "' chỉ còn "
                            + service.getStockQuantity() + " " + service.getUnit() + " trong kho.");
                }
                service.setStockQuantity(service.getStockQuantity() - qty);
                addonServiceRepository.save(service);

                BookingServiceItem item = new BookingServiceItem(service, qty);
                booking.addServiceItem(item);
                serviceAmount = serviceAmount.add(item.getSubtotal());
            }
        }

        booking.setCourtAmount(courtAmount);
        booking.setServiceAmount(serviceAmount);
        booking.setTotalAmount(courtAmount.add(serviceAmount));

        try {
            return bookingRepository.saveAndFlush(booking);
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessException("Khung giờ bạn chọn vừa có người khác đặt trước trong cùng thời điểm. Vui lòng tải lại lịch và chọn khung giờ khác!");
        }
    }

    @Transactional(readOnly = true)
    public Booking getBookingDetail(Long id) {
        Booking booking = bookingRepository.findWithCourtAndUserById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn đặt sân #" + id));
        booking.getSlots().size();
        for (BookingServiceItem item : booking.getServiceItems()) {
            item.getService().getName();
        }
        return booking;
    }

    @Transactional(readOnly = true)
    public Page<Booking> getCustomerBookings(Long userId, BookingStatus status, Pageable pageable) {
        Page<Booking> page = bookingRepository.findCustomerBookings(userId, status, pageable);
        hydrateSlots(page.getContent());
        return page;
    }

    @Transactional(readOnly = true)
    public Page<Booking> searchAdminBookings(String keyword,
                                             BookingStatus status,
                                             PaymentStatus paymentStatus,
                                             Long courtId,
                                             LocalDate fromDate,
                                             LocalDate toDate,
                                             Pageable pageable) {
        String cleanKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        Page<Booking> page = bookingRepository.searchBookings(
                cleanKeyword, status, paymentStatus, courtId, fromDate, toDate, pageable);
        hydrateSlots(page.getContent());
        return page;
    }

    public void hydrateSlots(List<Booking> bookings) {
        if (bookings == null || bookings.isEmpty()) {
            return;
        }
        List<Long> ids = bookings.stream().map(Booking::getId).toList();
        List<BookingSlot> slots = bookingSlotRepository.findByBookingIdInOrderByStartHourAsc(ids);
        Map<Long, List<BookingSlot>> grouped = new LinkedHashMap<>();
        for (BookingSlot slot : slots) {
            grouped.computeIfAbsent(slot.getBooking().getId(), k -> new ArrayList<>()).add(slot);
        }
        for (Booking b : bookings) {
            List<BookingSlot> list = grouped.getOrDefault(b.getId(), List.of());
            list = list.stream().sorted(Comparator.comparingInt(BookingSlot::getStartHour)).toList();
            b.setSlots(new ArrayList<>(list));
        }
    }

    public boolean canCustomerCancel(Booking booking) {
        return canCustomerCancel(booking, LocalDateTime.now());
    }

    public boolean canCustomerCancel(Booking booking, LocalDateTime now) {
        if (booking == null) {
            return false;
        }
        if (booking.getStatus() != BookingStatus.PENDING && booking.getStatus() != BookingStatus.CONFIRMED) {
            return false;
        }
        LocalDateTime earliestStart = booking.getEarliestStartDateTime();
        if (earliestStart == null) {
            return false;
        }
        return !now.plusHours(cancelCutoffHours).isAfter(earliestStart);
    }

    @Transactional
    public Booking cancelByCustomer(Long bookingId, User customer, String reason) {
        return cancelByCustomer(bookingId, customer, reason, LocalDateTime.now());
    }

    @Transactional
    public Booking cancelByCustomer(Long bookingId, User customer, String reason, LocalDateTime now) {
        Booking booking = getBookingDetail(bookingId);
        if (booking.getUser() == null || !booking.getUser().getId().equals(customer.getId())) {
            throw new BusinessException("Bạn không có quyền hủy đơn đặt sân này.");
        }
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BusinessException("Đơn đặt sân này đã được hủy trước đó.");
        }
        if (booking.getStatus() != BookingStatus.PENDING && booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BusinessException("Chỉ có thể hủy đơn ở trạng thái Chờ xác nhận hoặc Đã xác nhận.");
        }
        if (!canCustomerCancel(booking, now)) {
            throw new BusinessException("Đã quá thời hạn tự hủy (cần hủy trước giờ chơi tối thiểu "
                    + cancelCutoffHours + " tiếng). Vui lòng liên hệ quầy sân để được hỗ trợ.");
        }
        return performCancellation(booking,
                (reason == null || reason.isBlank()) ? "Khách hàng tự hủy trực tuyến" : reason.trim());
    }

    @Transactional
    public Booking cancelByAdmin(Long bookingId, String reason) {
        Booking booking = getBookingDetail(bookingId);
        if (booking.getStatus() == BookingStatus.COMPLETED) {
            throw new BusinessException("Không thể hủy đơn đã hoàn tất.");
        }
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BusinessException("Đơn đặt sân này đã ở trạng thái Đã hủy.");
        }
        return performCancellation(booking,
                (reason == null || reason.isBlank()) ? "Quản trị viên hủy đơn" : reason.trim());
    }

    private Booking performCancellation(Booking booking, String reason) {
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelReason(reason);
        if (booking.getPaymentStatus() == PaymentStatus.PAID) {
            booking.setPaymentStatus(PaymentStatus.REFUNDED);
        }
        for (BookingSlot slot : booking.getSlots()) {
            slot.releaseLock();
        }
        for (BookingServiceItem item : booking.getServiceItems()) {
            AddonService svc = item.getService();
            svc.setStockQuantity(svc.getStockQuantity() + item.getQuantity());
            addonServiceRepository.save(svc);
        }
        return bookingRepository.saveAndFlush(booking);
    }

    @Transactional
    public Booking confirmBooking(Long bookingId) {
        Booking booking = getBookingDetail(bookingId);
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new BusinessException("Chỉ có thể xác nhận đơn đang ở trạng thái Chờ xác nhận.");
        }
        booking.setStatus(BookingStatus.CONFIRMED);
        return bookingRepository.save(booking);
    }

    @Transactional
    public Booking checkInBooking(Long bookingId) {
        Booking booking = getBookingDetail(bookingId);
        if (booking.getStatus() != BookingStatus.PENDING && booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BusinessException("Chỉ có thể Check-in cho đơn Chờ xác nhận hoặc Đã xác nhận.");
        }
        booking.setStatus(BookingStatus.CHECKED_IN);
        return bookingRepository.save(booking);
    }

    @Transactional
    public Booking completeBooking(Long bookingId) {
        Booking booking = getBookingDetail(bookingId);
        if (booking.getStatus() != BookingStatus.CHECKED_IN && booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BusinessException("Chỉ có thể hoàn tất đơn đã xác nhận hoặc đang chơi.");
        }
        booking.setStatus(BookingStatus.COMPLETED);
        booking.setPaymentStatus(PaymentStatus.PAID);
        return bookingRepository.save(booking);
    }

    @Transactional
    public Booking markAsPaid(Long bookingId) {
        Booking booking = getBookingDetail(bookingId);
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BusinessException("Không thể xác nhận thanh toán cho đơn đã hủy.");
        }
        booking.setPaymentStatus(PaymentStatus.PAID);
        if (booking.getStatus() == BookingStatus.PENDING) {
            booking.setStatus(BookingStatus.CONFIRMED);
        }
        return bookingRepository.save(booking);
    }

    private String generateUniqueBookingCode(LocalDate bookingDate) {
        String prefix = "SH-" + bookingDate.format(CODE_DATE_FMT) + "-";
        for (int attempt = 0; attempt < 15; attempt++) {
            int rand = ThreadLocalRandom.current().nextInt(1000, 10000);
            String candidate = prefix + rand;
            if (bookingRepository.findByBookingCode(candidate).isEmpty()) {
                return candidate;
            }
        }
        return prefix + (System.currentTimeMillis() % 100000);
    }
}
