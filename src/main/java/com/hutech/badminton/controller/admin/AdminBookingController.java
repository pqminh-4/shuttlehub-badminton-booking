package com.hutech.badminton.controller.admin;

import com.hutech.badminton.dto.BookingCreateForm;
import com.hutech.badminton.dto.BookingQueryParams;
import com.hutech.badminton.exception.BusinessException;
import com.hutech.badminton.model.Booking;
import com.hutech.badminton.model.enums.BookingStatus;
import com.hutech.badminton.model.enums.PaymentMethod;
import com.hutech.badminton.model.enums.PaymentStatus;
import com.hutech.badminton.service.AddonServiceManager;
import com.hutech.badminton.service.BookingPageRequestValidator;
import com.hutech.badminton.service.BookingService;
import com.hutech.badminton.service.CourtService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/admin/bookings")
public class AdminBookingController {

    private final BookingService bookingService;
    private final CourtService courtService;
    private final AddonServiceManager addonServiceManager;
    private final BookingPageRequestValidator pageValidator;

    public AdminBookingController(BookingService bookingService,
                                  CourtService courtService,
                                  AddonServiceManager addonServiceManager,
                                  BookingPageRequestValidator pageValidator) {
        this.bookingService = bookingService;
        this.courtService = courtService;
        this.addonServiceManager = addonServiceManager;
        this.pageValidator = pageValidator;
    }

    @GetMapping
    public String listBookings(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "status", required = false) BookingStatus status,
            @RequestParam(name = "paymentStatus", required = false) PaymentStatus paymentStatus,
            @RequestParam(name = "courtId", required = false) Long courtId,
            @RequestParam(name = "fromDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(name = "toDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(name = "page", required = false) String rawPage,
            @RequestParam(name = "size", required = false) String rawSize,
            @RequestParam(name = "sort", required = false) String rawSort,
            Model model) {

        BookingQueryParams params = pageValidator.validate(rawPage, rawSize, rawSort);
        List<String> warnings = new ArrayList<>(params.warnings());

        LocalDate effectiveFrom = fromDate;
        LocalDate effectiveTo = toDate;
        if (effectiveFrom != null && effectiveTo != null && effectiveFrom.isAfter(effectiveTo)) {
            warnings.add("Khoảng ngày lọc không hợp lệ (Từ ngày lớn hơn Đến ngày), đã bỏ qua điều kiện ngày.");
            effectiveFrom = null;
            effectiveTo = null;
        }

        Page<Booking> bookingsPage = bookingService.searchAdminBookings(
                keyword, status, paymentStatus, courtId, effectiveFrom, effectiveTo, params.pageable());

        if (bookingsPage.getTotalPages() > 0 && params.normalizedPage() >= bookingsPage.getTotalPages()) {
            int lastValidPage = bookingsPage.getTotalPages() - 1;
            warnings.add("Trang yêu cầu (" + (params.normalizedPage() + 1)
                    + ") vượt quá tổng số trang hiện có (" + bookingsPage.getTotalPages()
                    + "), hệ thống đã tự động chuyển về trang cuối cùng.");
            bookingsPage = bookingService.searchAdminBookings(
                    keyword, status, paymentStatus, courtId, effectiveFrom, effectiveTo,
                    PageRequest.of(lastValidPage, params.normalizedSize(), params.pageable().getSort()));
        }

        model.addAttribute("bookingsPage", bookingsPage);
        model.addAttribute("courts", courtService.findAll());
        model.addAttribute("statuses", BookingStatus.values());
        model.addAttribute("paymentStatuses", PaymentStatus.values());
        model.addAttribute("keyword", keyword != null ? keyword.trim() : "");
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedPaymentStatus", paymentStatus);
        model.addAttribute("selectedCourtId", courtId);
        model.addAttribute("fromDate", effectiveFrom);
        model.addAttribute("toDate", effectiveTo);
        model.addAttribute("size", params.normalizedSize());
        model.addAttribute("currentSort", params.normalizedSort());
        model.addAttribute("warnings", warnings);
        model.addAttribute("activeAdminNav", "bookings");
        return "admin/bookings/list";
    }

    @GetMapping("/walk-in")
    public String walkInForm(@RequestParam(name = "date", required = false)
                             @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                             Model model) {
        LocalDate targetDate = (date == null || date.isBefore(LocalDate.now())) ? LocalDate.now() : date;
        BookingCreateForm form = new BookingCreateForm();
        form.setBookingDate(targetDate);
        form.setPaymentMethod(PaymentMethod.CASH);
        form.setPaidImmediately(true);

        model.addAttribute("form", form);
        model.addAttribute("schedule", bookingService.getDailySchedule(targetDate, true));
        model.addAttribute("courts", courtService.findActiveCourts());
        model.addAttribute("addonServices", addonServiceManager.findAvailableForBooking());
        model.addAttribute("paymentMethods", PaymentMethod.values());
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("activeAdminNav", "walk-in");
        return "admin/bookings/walk-in";
    }

    @PostMapping("/walk-in")
    public String createWalkIn(@Valid @ModelAttribute("form") BookingCreateForm form,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes) {
        LocalDate targetDate = form.getBookingDate() != null ? form.getBookingDate() : LocalDate.now();
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/admin/bookings/walk-in?date=" + targetDate;
        }
        try {
            Booking created = bookingService.createWalkInBooking(form);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Tạo đơn đặt hộ thành công! Mã đơn: " + created.getBookingCode());
            return "redirect:/bookings/" + created.getId();
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/admin/bookings/walk-in?date=" + targetDate;
        }
    }

    @PostMapping("/{id}/confirm")
    public String confirm(@PathVariable Long id,
                          @RequestParam(name = "returnUrl", defaultValue = "/admin/bookings") String returnUrl,
                          RedirectAttributes redirectAttributes) {
        try {
            bookingService.confirmBooking(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xác nhận đơn đặt sân #" + id + ".");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:" + sanitizeReturnUrl(returnUrl);
    }

    @PostMapping("/{id}/check-in")
    public String checkIn(@PathVariable Long id,
                          @RequestParam(name = "returnUrl", defaultValue = "/admin/bookings") String returnUrl,
                          RedirectAttributes redirectAttributes) {
        try {
            bookingService.checkInBooking(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã Check-in cho đơn #" + id + ".");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:" + sanitizeReturnUrl(returnUrl);
    }

    @PostMapping("/{id}/complete")
    public String complete(@PathVariable Long id,
                           @RequestParam(name = "returnUrl", defaultValue = "/admin/bookings") String returnUrl,
                           RedirectAttributes redirectAttributes) {
        try {
            bookingService.completeBooking(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã hoàn tất & xác nhận thanh toán cho đơn #" + id + ".");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:" + sanitizeReturnUrl(returnUrl);
    }

    @PostMapping("/{id}/mark-paid")
    public String markPaid(@PathVariable Long id,
                           @RequestParam(name = "returnUrl", defaultValue = "/admin/bookings") String returnUrl,
                           RedirectAttributes redirectAttributes) {
        try {
            bookingService.markAsPaid(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xác nhận thanh toán thành công cho đơn #" + id + ".");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:" + sanitizeReturnUrl(returnUrl);
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id,
                         @RequestParam(name = "reason", required = false) String reason,
                         @RequestParam(name = "returnUrl", defaultValue = "/admin/bookings") String returnUrl,
                         RedirectAttributes redirectAttributes) {
        try {
            bookingService.cancelByAdmin(id, reason);
            redirectAttributes.addFlashAttribute("successMessage", "Đã hủy đơn #" + id + " và giải phóng khung giờ.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:" + sanitizeReturnUrl(returnUrl);
    }

    private String sanitizeReturnUrl(String returnUrl) {
        if (returnUrl == null || !returnUrl.startsWith("/") || returnUrl.startsWith("//")) {
            return "/admin/bookings";
        }
        return returnUrl;
    }
}
