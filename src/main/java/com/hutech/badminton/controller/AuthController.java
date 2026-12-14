package com.hutech.badminton.controller;

import com.hutech.badminton.config.CustomUserDetails;
import com.hutech.badminton.dto.ProfileForm;
import com.hutech.badminton.dto.RegisterForm;
import com.hutech.badminton.exception.BusinessException;
import com.hutech.badminton.model.User;
import com.hutech.badminton.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage(@AuthenticationPrincipal CustomUserDetails principal) {
        if (principal != null) {
            return principal.isAdmin() ? "redirect:/admin" : "redirect:/schedule";
        }
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        if (!model.containsAttribute("registerForm")) {
            model.addAttribute("registerForm", new RegisterForm());
        }
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerSubmit(@Valid @ModelAttribute("registerForm") RegisterForm form,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }
        try {
            userService.registerCustomer(form);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đăng ký tài khoản thành công! Mời bạn đăng nhập để đặt sân.");
            return "redirect:/login";
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/profile")
    public String profilePage(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        User user = userService.findById(principal.getId());
        ProfileForm form = new ProfileForm();
        form.setFullName(user.getFullName());
        form.setEmail(user.getEmail());
        form.setPhone(user.getPhone());

        model.addAttribute("user", user);
        model.addAttribute("profileForm", form);
        model.addAttribute("activeNav", "profile");
        return "auth/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute("profileForm") ProfileForm form,
                                BindingResult bindingResult,
                                @AuthenticationPrincipal CustomUserDetails principal,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        User user = userService.findById(principal.getId());
        if (bindingResult.hasErrors()) {
            model.addAttribute("user", user);
            model.addAttribute("activeNav", "profile");
            return "auth/profile";
        }
        try {
            userService.updateProfile(principal.getId(), form);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật thông tin cá nhân thành công.");
            return "redirect:/profile";
        } catch (BusinessException ex) {
            model.addAttribute("user", user);
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("activeNav", "profile");
            return "auth/profile";
        }
    }
}
