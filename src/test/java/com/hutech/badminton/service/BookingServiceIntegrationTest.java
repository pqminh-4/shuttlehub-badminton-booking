package com.hutech.badminton.service;

import com.hutech.badminton.dto.BookingCreateForm;
import com.hutech.badminton.exception.BusinessException;
import com.hutech.badminton.model.AddonService;
import com.hutech.badminton.model.Booking;
import com.hutech.badminton.model.Court;
import com.hutech.badminton.model.PricingRule;
import com.hutech.badminton.model.User;
import com.hutech.badminton.model.enums.BookingStatus;
import com.hutech.badminton.model.enums.CourtStatus;
import com.hutech.badminton.model.enums.CourtType;
import com.hutech.badminton.model.enums.DayType;
import com.hutech.badminton.model.enums.PaymentMethod;
import com.hutech.badminton.model.enums.PaymentStatus;
import com.hutech.badminton.model.enums.Role;
import com.hutech.badminton.model.enums.ServiceCategory;
import com.hutech.badminton.repository.AddonServiceRepository;
import com.hutech.badminton.repository.BookingRepository;
import com.hutech.badminton.repository.CourtRepository;
import com.hutech.badminton.repository.PricingRuleRepository;
import com.hutech.badminton.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class BookingServiceIntegrationTest {

    @Autowired
    private BookingService bookingService;
    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private CourtRepository courtRepository;
    @Autowired
    private PricingRuleRepository pricingRuleRepository;
    @Autowired
    private AddonServiceRepository addonServiceRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    private User customer;
    private Court vipCourt;
    private AddonService racketService;
    private LocalDate futureWednesday;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        addonServiceRepository.deleteAll();
        pricingRuleRepository.deleteAll();
        courtRepository.deleteAll();
        userRepository.deleteAll();

        customer = userRepository.save(new User("testuser", passwordEncoder.encode("123456"),
                "Nguyễn Văn Test", "testuser@gmail.com", "0909123456", Role.CUSTOMER));
        vipCourt = courtRepository.save(new Court("S5", "Sân 05 VIP", CourtType.VIP, "Yonex",
                BigDecimal.valueOf(110000), CourtStatus.ACTIVE, 1, "VIP"));
        pricingRuleRepository.save(new PricingRule("Giờ vàng tối", DayType.WEEKDAY, 17, 21,
                BigDecimal.valueOf(40000), true, "Cao điểm"));
        racketService = addonServiceRepository.save(new AddonService(
                "Thuê vợt Yonex", ServiceCategory.RACKET, "Lượt", BigDecimal.valueOf(30000), 10, true));

        futureWednesday = LocalDate.now().plusDays(2).with(TemporalAdjusters.nextOrSame(DayOfWeek.WEDNESDAY));
    }

    @Test
    @DisplayName("Đặt 2 khung giờ vàng + thuê 2 vợt tính đúng tổng tiền, trừ kho và chặn đặt trùng")
    void createBookingCalculatesTotalDeductsStockAndBlocksDoubleBooking() {
        BookingCreateForm form = new BookingCreateForm();
        form.setCourtId(vipCourt.getId());
        form.setBookingDate(futureWednesday);
        form.setSelectedHours(List.of(18, 19));
        form.setPaymentMethod(PaymentMethod.VIETQR);
        form.setServiceQuantities(Map.of(racketService.getId(), 2));

        Booking created = bookingService.createCustomerBooking(form, customer);

        // 2 gio vang san VIP: 2 * (110k + 40k) = 300k; 2 vot: 2 * 30k = 60k => 360k
        assertThat(created.getCourtAmount()).isEqualByComparingTo("300000");
        assertThat(created.getServiceAmount()).isEqualByComparingTo("60000");
        assertThat(created.getTotalAmount()).isEqualByComparingTo("360000");
        assertThat(created.getStatus()).isEqualTo(BookingStatus.PENDING);
        assertThat(addonServiceRepository.findById(racketService.getId()).orElseThrow().getStockQuantity()).isEqualTo(8);

        // Co tinh dat trung khung gio 19h tren cung san & ngay => phai bi tu choi
        BookingCreateForm conflictForm = new BookingCreateForm();
        conflictForm.setCourtId(vipCourt.getId());
        conflictForm.setBookingDate(futureWednesday);
        conflictForm.setSelectedHours(List.of(19, 20));
        conflictForm.setPaymentMethod(PaymentMethod.CASH);

        assertThatThrownBy(() -> bookingService.createCustomerBooking(conflictForm, customer))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("đã có người đặt");
    }

    @Test
    @DisplayName("Quy tắc tự hủy trước 2 tiếng: từ chối nếu sát giờ chơi, cho phép & hoàn kho + mở lại slot nếu đủ điều kiện")
    void cancellationCutoffRuleAndStockSlotRelease() {
        BookingCreateForm form = new BookingCreateForm();
        form.setCourtId(vipCourt.getId());
        form.setBookingDate(futureWednesday);
        form.setSelectedHours(List.of(18));
        form.setPaymentMethod(PaymentMethod.CASH);
        form.setServiceQuantities(Map.of(racketService.getId(), 3));

        Booking created = bookingService.createCustomerBooking(form, customer);
        assertThat(addonServiceRepository.findById(racketService.getId()).orElseThrow().getStockQuantity()).isEqualTo(7);

        // Gia lap thoi diem 17:00 (chi con 1 tieng truoc 18:00 < 2 tieng) => bi tu choi
        LocalDateTime oneHourBefore = LocalDateTime.of(futureWednesday, LocalTime.of(17, 0));
        assertThatThrownBy(() -> bookingService.cancelByCustomer(created.getId(), customer, "Bận đột xuất", oneHourBefore))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("quá thời hạn tự hủy");

        // Gia lap thoi diem 15:00 (con 3 tieng >= 2 tieng) => huy thanh cong, hoan kho & giai phong slot
        LocalDateTime threeHoursBefore = LocalDateTime.of(futureWednesday, LocalTime.of(15, 0));
        Booking cancelled = bookingService.cancelByCustomer(created.getId(), customer, "Đổi kế hoạch", threeHoursBefore);

        assertThat(cancelled.getStatus()).isEqualTo(BookingStatus.CANCELLED);
        assertThat(addonServiceRepository.findById(racketService.getId()).orElseThrow().getStockQuantity()).isEqualTo(10);

        // Sau khi huy, khach co the dat lai dung khung gio 18h do
        Booking rebooked = bookingService.createCustomerBooking(form, customer);
        assertThat(rebooked.getId()).isNotEqualTo(created.getId());
    }

    @Test
    @DisplayName("Admin tạo đơn vãng lai (CONFIRMED + PAID) và chuyển trạng thái Check-in → Hoàn tất")
    void adminWalkInAndWorkflowTransitions() {
        BookingCreateForm walkIn = new BookingCreateForm();
        walkIn.setCourtId(vipCourt.getId());
        walkIn.setBookingDate(futureWednesday);
        walkIn.setSelectedHours(List.of(20));
        walkIn.setCustomerName("Anh Hùng Vãng Lai");
        walkIn.setCustomerPhone("0988777666");
        walkIn.setPaymentMethod(PaymentMethod.CASH);
        walkIn.setPaidImmediately(true);

        Booking created = bookingService.createWalkInBooking(walkIn);
        assertThat(created.isWalkIn()).isTrue();
        assertThat(created.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(created.getPaymentStatus()).isEqualTo(PaymentStatus.PAID);

        Booking checkedIn = bookingService.checkInBooking(created.getId());
        assertThat(checkedIn.getStatus()).isEqualTo(BookingStatus.CHECKED_IN);

        Booking completed = bookingService.completeBooking(created.getId());
        assertThat(completed.getStatus()).isEqualTo(BookingStatus.COMPLETED);
    }
}
