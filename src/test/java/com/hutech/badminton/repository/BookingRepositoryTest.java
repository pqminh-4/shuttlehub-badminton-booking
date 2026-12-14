package com.hutech.badminton.repository;

import com.hutech.badminton.model.Booking;
import com.hutech.badminton.model.BookingSlot;
import com.hutech.badminton.model.Court;
import com.hutech.badminton.model.enums.BookingStatus;
import com.hutech.badminton.model.enums.CourtStatus;
import com.hutech.badminton.model.enums.CourtType;
import com.hutech.badminton.model.enums.PaymentMethod;
import com.hutech.badminton.model.enums.PaymentStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
class BookingRepositoryTest {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private CourtRepository courtRepository;

    private Court court1;
    private LocalDate playDate;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        courtRepository.deleteAll();
        court1 = courtRepository.save(new Court(
                "S1", "Sân 01", CourtType.STANDARD, "Thảm PVC",
                BigDecimal.valueOf(80000), CourtStatus.ACTIVE, 1, "Mô tả"));
        playDate = LocalDate.now().plusDays(2);
    }

    @Test
    @DisplayName("Ràng buộc UNIQUE trên slot_lock_key chặn đặt trùng ở mức CSDL")
    void slotLockKeyPreventsDoubleBookingAtDatabaseLevel() {
        Booking b1 = buildBooking("SH-TEST-0001", "Khách A", "0901111111",
                BookingStatus.CONFIRMED, PaymentStatus.PAID, BigDecimal.valueOf(120000), 18);
        bookingRepository.saveAndFlush(b1);

        Booking duplicate = buildBooking("SH-TEST-0002", "Khách B", "0902222222",
                BookingStatus.PENDING, PaymentStatus.UNPAID, BigDecimal.valueOf(120000), 18);

        assertThatThrownBy(() -> bookingRepository.saveAndFlush(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("Giải phóng slot_lock_key = NULL khi hủy đơn cho phép khách khác đặt lại đúng khung giờ đó")
    void releasingSlotLockKeyAllowsRebookingSameSlot() {
        Booking b1 = buildBooking("SH-TEST-0003", "Khách A", "0901111111",
                BookingStatus.PENDING, PaymentStatus.UNPAID, BigDecimal.valueOf(120000), 19);
        b1 = bookingRepository.saveAndFlush(b1);

        b1.setStatus(BookingStatus.CANCELLED);
        b1.getSlots().forEach(BookingSlot::releaseLock);
        bookingRepository.saveAndFlush(b1);

        Booking b2 = buildBooking("SH-TEST-0004", "Khách B", "0902222222",
                BookingStatus.CONFIRMED, PaymentStatus.PAID, BigDecimal.valueOf(120000), 19);
        Booking saved = bookingRepository.saveAndFlush(b2);

        assertThat(saved.getId()).isNotNull();
        assertThat(bookingRepository.count()).isEqualTo(2);
    }

    @Test
    @DisplayName("searchBookings lọc đa điều kiện, phân trang và sumPaidRevenueBetween loại trừ đơn hủy/chưa thu tiền")
    void searchBookingsAndRevenueAggregation() {
        bookingRepository.saveAndFlush(buildBooking("SH-TEST-0010", "Nguyễn Minh Khoa", "0903123456",
                BookingStatus.COMPLETED, PaymentStatus.PAID, BigDecimal.valueOf(240000), 17));
        bookingRepository.saveAndFlush(buildBooking("SH-TEST-0011", "Trần Thu Hà", "0918234567",
                BookingStatus.PENDING, PaymentStatus.UNPAID, BigDecimal.valueOf(120000), 18));
        Booking cancelled = buildBooking("SH-TEST-0012", "Nguyễn Minh Khoa", "0903123456",
                BookingStatus.CANCELLED, PaymentStatus.REFUNDED, BigDecimal.valueOf(120000), 19);
        cancelled.getSlots().forEach(BookingSlot::releaseLock);
        bookingRepository.saveAndFlush(cancelled);

        Page<Booking> filtered = bookingRepository.searchBookings(
                "Minh Khoa", BookingStatus.COMPLETED, PaymentStatus.PAID,
                court1.getId(), playDate, playDate,
                PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "createdAt")));

        assertThat(filtered.getTotalElements()).isEqualTo(1);
        assertThat(filtered.getContent().get(0).getBookingCode()).isEqualTo("SH-TEST-0010");

        BigDecimal paidRevenue = bookingRepository.sumPaidRevenueBetween(
                playDate, playDate, PaymentStatus.PAID, BookingStatus.CANCELLED);
        assertThat(paidRevenue).isEqualByComparingTo("240000");
    }

    private Booking buildBooking(String code, String name, String phone,
                                 BookingStatus status, PaymentStatus paymentStatus,
                                 BigDecimal price, int hour) {
        Booking b = new Booking();
        b.setBookingCode(code);
        b.setCustomerName(name);
        b.setCustomerPhone(phone);
        b.setCourt(court1);
        b.setBookingDate(playDate);
        b.setStatus(status);
        b.setPaymentMethod(PaymentMethod.VIETQR);
        b.setPaymentStatus(paymentStatus);
        b.setCourtAmount(price);
        b.setServiceAmount(BigDecimal.ZERO);
        b.setTotalAmount(price);
        b.addSlot(new BookingSlot(court1, playDate, hour, price, "Giờ vàng"));
        return b;
    }
}
