package com.hutech.badminton.controller;

import com.hutech.badminton.config.CustomUserDetails;
import com.hutech.badminton.dto.BookingCreateForm;
import com.hutech.badminton.dto.BookingQueryParams;
import com.hutech.badminton.exception.BusinessException;
import com.hutech.badminton.model.Booking;
import com.hutech.badminton.model.User;
import com.hutech.badminton.model.enums.BookingStatus;
import com.hutech.badminton.service.BookingPageRequestValidator;
import com.hutech.badminton.service.BookingService;
import com.hutech.badminton.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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

@Controller
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final UserService userService;
    private final BookingPageRequestValidator pageValidator;

    public BookingController(BookingService bookingService,
                             UserService userService,
                             BookingPageRequestValidator pageValidator) {
        this.bookingService = bookingService;
        this.userService = userService;
        this.pageValidator = pageValidator;
    }

    @PostMapping
    public String createBooking(@Valid @ModelAttribute BookingCreateForm form,
                                BindingResult bindingResult,
                                @AuthenticationPrincipal CustomUserDetails principal,
                                RedirectAttributes redirectAttributes) {
        LocalDate fallbackDate = form.getBookingDate() != null ? form.getBookingDate() : LocalDate.now();
        if (bindingResult.hasErrors()) {
            String firstError = bindingResult.getAllErrors().get(0).getDefaultMessage();
            redirectAttributes.addFlashAttribute("errorMessage", firstError);
            return "redirect:/schedule?date=" + fallbackDate;
        }
        try {
            User user = userService.findById(principal.getId());
            Booking created = bookingService.createCustomerBooking(form, user);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đặt sân thành công! Mã đơn của bạn là " + created.getBookingCode() + ".");
            return "redirect:/bookings/" + created.getId();
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/schedule?date=" + fallbackDate;
        }
    }

    @GetMapping("/my")
    public String myBookings(@RequestParam(name = "status", required = false) BookingStatus status,
                             @RequestParam(name = "page", required = false) String rawPage,
                             @RequestParam(name = "size", required = false) String rawSize,
                             @AuthenticationPrincipal CustomUserDetails principal,
                             Model model) {
        BookingQueryParams params = pageValidator.validate(rawPage, rawSize, "createdAt,desc");
        Page<Booking> bookingsPage = bookingService.getCustomerBookings(principal.getId(), status, params.pageable());

        if (bookingsPage.getTotalPages() > 0 && params.normalizedPage() >= bookingsPage.getTotalPages()) {
            int lastPage = bookingsPage.getTotalPages() - 1;
            BookingQueryParams clamped = pageValidator.validate(String.valueOf(lastPage),
                    String.valueOf(params.normalizedSize()), "createdAt,desc");
            bookingsPage = bookingService.getCustomerBookings(principal.getId(), status, clamped.pageable());
        }

        model.addAttribute("bookingsPage", bookingsPage);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("statuses", BookingStatus.values());
        model.addAttribute("bookingService", bookingService);
        model.addAttribute("cancelCutoffHours", bookingService.getCancelCutoffHours());
        model.addAttribute("activeNav", "my-bookings");
        return "bookings/my-bookings";
    }

    @GetMapping("/{id}")
    public String bookingDetail(@PathVariable Long id,
                                @AuthenticationPrincipal CustomUserDetails principal,
                                Model model) {
        Booking booking = bookingService.getBookingDetail(id);
        boolean isOwner = booking.getUser() != null && booking.getUser().getId().equals(principal.getId());
        if (!isOwner && !principal.isAdmin()) {
            throw new AccessDeniedException("Bạn không có quyền xem thông tin đơn đặt sân này.");
        }

        model.addAttribute("booking", booking);
        model.addAttribute("canCustomerCancel", isOwner && bookingService.canCustomerCancel(booking));
        model.addAttribute("cancelCutoffHours", bookingService.getCancelCutoffHours());
        model.addAttribute("activeNav", "my-bookings");
        return "bookings/detail";
    }

    @PostMapping("/{id}/cancel")
    public String cancelBooking(@PathVariable Long id,
                                @RequestParam(name = "reason", required = false) String reason,
                                @AuthenticationPrincipal CustomUserDetails principal,
                                RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findById(principal.getId());
            bookingService.cancelByCustomer(id, user, reason);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã hủy đơn đặt sân thành công và giải phóng khung giờ.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/bookings/" + id;
    }
}
