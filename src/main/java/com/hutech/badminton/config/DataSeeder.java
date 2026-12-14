package com.hutech.badminton.config;

import com.hutech.badminton.dto.SlotPriceQuote;
import com.hutech.badminton.model.AddonService;
import com.hutech.badminton.model.Booking;
import com.hutech.badminton.model.BookingServiceItem;
import com.hutech.badminton.model.BookingSlot;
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
import com.hutech.badminton.service.PricingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
@Profile("!test")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final DateTimeFormatter CODE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final UserRepository userRepository;
    private final CourtRepository courtRepository;
    private final PricingRuleRepository pricingRuleRepository;
    private final AddonServiceRepository addonServiceRepository;
    private final BookingRepository bookingRepository;
    private final PricingService pricingService;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      CourtRepository courtRepository,
                      PricingRuleRepository pricingRuleRepository,
                      AddonServiceRepository addonServiceRepository,
                      BookingRepository bookingRepository,
                      PricingService pricingService,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.courtRepository = courtRepository;
        this.pricingRuleRepository = pricingRuleRepository;
        this.addonServiceRepository = addonServiceRepository;
        this.bookingRepository = bookingRepository;
        this.pricingService = pricingService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (courtRepository.count() > 0 && userRepository.count() > 0) {
            return;
        }

        log.info("ShuttleHub: Dang khoi tao du lieu mau cum 6 san cau long tai TP.HCM...");

        User admin = ensureUser("admin", "Admin@123", "Quản trị viên ShuttleHub",
                "admin@shuttlehub.vn", "0909000111", Role.ADMIN);
        User khach1 = ensureUser("khach1", "123456", "Nguyễn Minh Khoa",
                "minhkhoa@gmail.com", "0903123456", Role.CUSTOMER);
        User khach2 = ensureUser("khach2", "123456", "Trần Thu Hà",
                "thuha.tran@gmail.com", "0918234567", Role.CUSTOMER);
        User khach3 = ensureUser("khach3", "123456", "Lê Hoàng Nam",
                "hoangnam.le@gmail.com", "0937345678", Role.CUSTOMER);

        List<Court> courts = courtRepository.saveAll(List.of(
                new Court("S1", "Sân 01 — Tiêu chuẩn", CourtType.STANDARD, "Thảm PVC Enlio 4.5mm",
                        BigDecimal.valueOf(80000), CourtStatus.ACTIVE, 1,
                        "Sân tiêu chuẩn khu A, ánh sáng LED chống lóa, khoảng lùi cuối sân rộng 2.2m."),
                new Court("S2", "Sân 02 — Tiêu chuẩn", CourtType.STANDARD, "Thảm PVC Enlio 4.5mm",
                        BigDecimal.valueOf(80000), CourtStatus.ACTIVE, 2,
                        "Sân tiêu chuẩn khu A, phù hợp đánh đôi phong trào và tập luyện câu lạc bộ."),
                new Court("S3", "Sân 03 — Tiêu chuẩn", CourtType.STANDARD, "Thảm PVC Alite 5.0mm",
                        BigDecimal.valueOf(80000), CourtStatus.ACTIVE, 3,
                        "Sân khu giữa gần quạt thông gió công nghiệp, độ bám mặt sân cao."),
                new Court("S4", "Sân 04 — Tiêu chuẩn", CourtType.STANDARD, "Thảm PVC Alite 5.0mm",
                        BigDecimal.valueOf(80000), CourtStatus.ACTIVE, 4,
                        "Sân khu B thoáng mát, cạnh băng ghế nghỉ và khu vực để túi vợt."),
                new Court("S5", "Sân 05 — VIP Thi đấu", CourtType.VIP, "Thảm Yonex BWF Pro 5.5mm",
                        BigDecimal.valueOf(110000), CourtStatus.ACTIVE, 5,
                        "Sân VIP chuẩn thi đấu, trần cao 11m, hệ thống đèn LED 800 Lux và khu nghỉ riêng."),
                new Court("S6", "Sân 06 — VIP Thi đấu", CourtType.VIP, "Thảm Yonex BWF Pro 5.5mm",
                        BigDecimal.valueOf(110000), CourtStatus.ACTIVE, 6,
                        "Sân VIP góc riêng tư, hỗ trợ ghi hình trận đấu và ghế trọng tài chuyên dụng.")
        ));

        List<PricingRule> rules = pricingRuleRepository.saveAll(List.of(
                new PricingRule("Giờ sáng sớm (T2–T6)", DayType.WEEKDAY, 5, 9,
                        BigDecimal.valueOf(-20000), true, "Ưu đãi buổi sáng các ngày trong tuần"),
                new PricingRule("Giờ hành chính (T2–T6)", DayType.WEEKDAY, 9, 17,
                        BigDecimal.ZERO, true, "Giá cơ bản theo loại sân"),
                new PricingRule("Giờ vàng buổi tối (T2–T6)", DayType.WEEKDAY, 17, 21,
                        BigDecimal.valueOf(40000), true, "Khung giờ cao điểm sau giờ làm việc"),
                new PricingRule("Giờ muộn (T2–T6)", DayType.WEEKDAY, 21, 23,
                        BigDecimal.valueOf(10000), true, "Phụ thu nhẹ khung giờ khuya"),
                new PricingRule("Cuối tuần (T7–CN)", DayType.WEEKEND, 5, 23,
                        BigDecimal.valueOf(30000), true, "Áp dụng toàn khung giờ Thứ 7 & Chủ nhật")
        ));

        List<AddonService> services = addonServiceRepository.saveAll(List.of(
                new AddonService("Thuê vợt Yonex Astrox", ServiceCategory.RACKET, "Lượt", BigDecimal.valueOf(30000), 20, true),
                new AddonService("Thuê vợt Lining Axforce", ServiceCategory.RACKET, "Lượt", BigDecimal.valueOf(25000), 18, true),
                new AddonService("Ống cầu lông Thành Công (12 quả)", ServiceCategory.SHUTTLECOCK, "Ống", BigDecimal.valueOf(240000), 40, true),
                new AddonService("Cầu lông lẻ VinaStar", ServiceCategory.SHUTTLECOCK, "Quả", BigDecimal.valueOf(22000), 120, true),
                new AddonService("Quấn cán vợt Yonex Super Grap", ServiceCategory.OTHER, "Cái", BigDecimal.valueOf(20000), 60, true),
                new AddonService("Nước điện giải Revive Chanh Muối", ServiceCategory.BEVERAGE, "Chai", BigDecimal.valueOf(15000), 90, true),
                new AddonService("Nước khoáng Pocari Sweat 500ml", ServiceCategory.BEVERAGE, "Chai", BigDecimal.valueOf(20000), 75, true),
                new AddonService("Nước tinh khiết Aquafina 500ml", ServiceCategory.BEVERAGE, "Chai", BigDecimal.valueOf(10000), 100, true)
        ));

        LocalDate today = LocalDate.now();
        int seq = 1001;

        // Du lieu 6 ngay gan nhat (COMPLETED + PAID) de bieu do doanh thu 7 ngay sinh dong ngay
        seedBooking(seq++, khach1, courts.get(0), today.minusDays(6), List.of(18, 19),
                BookingStatus.COMPLETED, PaymentMethod.VIETQR, PaymentStatus.PAID, rules, services.get(5), 2, "CLB Sinh viên HUTECH");
        seedBooking(seq++, khach2, courts.get(4), today.minusDays(6), List.of(19, 20),
                BookingStatus.COMPLETED, PaymentMethod.CASH, PaymentStatus.PAID, rules, services.get(2), 1, "Đánh đôi giao lưu");

        seedBooking(seq++, khach3, courts.get(1), today.minusDays(5), List.of(17, 18),
                BookingStatus.COMPLETED, PaymentMethod.VIETQR, PaymentStatus.PAID, rules, services.get(6), 3, null);
        seedBooking(seq++, null, courts.get(5), today.minusDays(5), List.of(19, 20, 21),
                BookingStatus.COMPLETED, PaymentMethod.CASH, PaymentStatus.PAID, rules, services.get(0), 2, "Khách vãng lai nhóm anh Hùng");

        seedBooking(seq++, khach1, courts.get(2), today.minusDays(4), List.of(6, 7),
                BookingStatus.COMPLETED, PaymentMethod.CASH, PaymentStatus.PAID, rules, services.get(7), 2, "Tập thể dục sáng");
        seedBooking(seq++, khach2, courts.get(4), today.minusDays(4), List.of(18, 19),
                BookingStatus.COMPLETED, PaymentMethod.VIETQR, PaymentStatus.PAID, rules, services.get(2), 1, null);

        seedBooking(seq++, khach3, courts.get(0), today.minusDays(3), List.of(18, 19, 20),
                BookingStatus.COMPLETED, PaymentMethod.VIETQR, PaymentStatus.PAID, rules, services.get(5), 4, "Giải nội bộ phòng IT");
        seedBooking(seq++, khach1, courts.get(5), today.minusDays(3), List.of(17, 18),
                BookingStatus.COMPLETED, PaymentMethod.VIETQR, PaymentStatus.PAID, rules, services.get(0), 1, null);

        seedBooking(seq++, khach2, courts.get(3), today.minusDays(2), List.of(19, 20),
                BookingStatus.COMPLETED, PaymentMethod.CASH, PaymentStatus.PAID, rules, services.get(3), 4, null);
        seedBooking(seq++, null, courts.get(4), today.minusDays(2), List.of(18, 19),
                BookingStatus.COMPLETED, PaymentMethod.VIETQR, PaymentStatus.PAID, rules, services.get(2), 1, "Khách công ty gần ngã tư Thủ Đức");

        seedBooking(seq++, khach1, courts.get(1), today.minusDays(1), List.of(18, 19),
                BookingStatus.COMPLETED, PaymentMethod.VIETQR, PaymentStatus.PAID, rules, services.get(5), 2, null);
        seedBooking(seq++, khach3, courts.get(5), today.minusDays(1), List.of(19, 20),
                BookingStatus.COMPLETED, PaymentMethod.CASH, PaymentStatus.PAID, rules, services.get(6), 2, "Nhóm đánh đôi buổi tối");
        seedBooking(seq++, khach2, courts.get(2), today.minusDays(1), List.of(9, 10),
                BookingStatus.COMPLETED, PaymentMethod.VIETQR, PaymentStatus.PAID, rules, null, 0, null);

        // Cac don trong ngay hom nay (da thanh toan + da xac nhan + cho xac nhan)
        seedBooking(seq++, khach1, courts.get(0), today, List.of(18, 19),
                BookingStatus.CONFIRMED, PaymentMethod.VIETQR, PaymentStatus.PAID, rules, services.get(5), 2, "Đặt sân tối cùng nhóm bạn");
        seedBooking(seq++, khach2, courts.get(4), today, List.of(19, 20),
                BookingStatus.PENDING, PaymentMethod.VIETQR, PaymentStatus.UNPAID, rules, services.get(0), 1, "Chờ xác nhận chuyển khoản QR");
        seedBooking(seq++, null, courts.get(2), today, List.of(17, 18),
                BookingStatus.CONFIRMED, PaymentMethod.CASH, PaymentStatus.PAID, rules, services.get(7), 2, "Khách đặt qua hotline");
        seedBooking(seq++, khach3, courts.get(1), today, List.of(20, 21),
                BookingStatus.PENDING, PaymentMethod.CASH, PaymentStatus.UNPAID, rules, services.get(3), 3, "Thanh toán tại quầy khi check-in");

        // Cac don ngay mai (de luoi lich ngay mai co ca o trong va o da dat)
        seedBooking(seq++, khach1, courts.get(0), today.plusDays(1), List.of(18, 19),
                BookingStatus.CONFIRMED, PaymentMethod.VIETQR, PaymentStatus.PAID, rules, services.get(6), 2, "Lịch cố định tối mai");
        seedBooking(seq++, khach2, courts.get(5), today.plusDays(1), List.of(19, 20),
                BookingStatus.PENDING, PaymentMethod.VIETQR, PaymentStatus.UNPAID, rules, services.get(2), 1, null);

        log.info("ShuttleHub: Khoi tao xong du lieu mau ({} san, {} quy tac gia, {} dich vu, {} don dat, admin={}).",
                courts.size(), rules.size(), services.size(), bookingRepository.count(), admin.getUsername());
    }

    private User ensureUser(String username, String rawPassword, String fullName,
                            String email, String phone, Role role) {
        return userRepository.findByUsernameIgnoreCase(username)
                .orElseGet(() -> userRepository.save(
                        new User(username, passwordEncoder.encode(rawPassword), fullName, email, phone, role)));
    }

    private void seedBooking(int sequence, User customer, Court court, LocalDate date, List<Integer> hours,
                             BookingStatus status, PaymentMethod paymentMethod, PaymentStatus paymentStatus,
                             List<PricingRule> rules, AddonService addon, int addonQty, String notes) {
        Booking booking = new Booking();
        booking.setBookingCode("SH-" + date.format(CODE_FMT) + "-" + sequence);
        booking.setUser(customer);
        if (customer != null) {
            booking.setCustomerName(customer.getFullName());
            booking.setCustomerPhone(customer.getPhone());
        } else {
            booking.setCustomerName("Khách vãng lai #" + (sequence % 100));
            booking.setCustomerPhone("0988123" + (100 + (sequence % 899)));
        }
        booking.setCourt(court);
        booking.setBookingDate(date);
        booking.setStatus(status);
        booking.setPaymentMethod(paymentMethod);
        booking.setPaymentStatus(paymentStatus);
        booking.setNotes(notes);
        booking.setCreatedAt(LocalDateTime.of(date.isAfter(LocalDate.now()) ? LocalDate.now() : date,
                java.time.LocalTime.of(8, (sequence % 50) + 5)));
        booking.setUpdatedAt(booking.getCreatedAt());

        BigDecimal courtAmount = BigDecimal.ZERO;
        for (int hour : hours) {
            SlotPriceQuote quote = pricingService.quoteSlot(court, date, hour, rules);
            BookingSlot slot = new BookingSlot(court, date, hour, quote.unitPrice(), quote.pricingLabel());
            if (status == BookingStatus.CANCELLED) {
                slot.releaseLock();
            }
            booking.addSlot(slot);
            courtAmount = courtAmount.add(quote.unitPrice());
        }

        BigDecimal serviceAmount = BigDecimal.ZERO;
        if (addon != null && addonQty > 0) {
            BookingServiceItem item = new BookingServiceItem(addon, addonQty);
            booking.addServiceItem(item);
            serviceAmount = item.getSubtotal();
        }

        booking.setCourtAmount(courtAmount);
        booking.setServiceAmount(serviceAmount);
        booking.setTotalAmount(courtAmount.add(serviceAmount));

        bookingRepository.save(booking);
    }
}
