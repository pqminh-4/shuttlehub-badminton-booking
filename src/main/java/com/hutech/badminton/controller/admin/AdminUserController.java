package com.hutech.badminton.controller.admin;

import com.hutech.badminton.config.CustomUserDetails;
import com.hutech.badminton.exception.BusinessException;
import com.hutech.badminton.model.User;
import com.hutech.badminton.model.enums.Role;
import com.hutech.badminton.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String listUsers(@RequestParam(name = "keyword", required = false) String keyword,
                            @RequestParam(name = "role", required = false) Role role,
                            @RequestParam(name = "page", defaultValue = "0") int page,
                            Model model) {
        int safePage = Math.max(0, page);
        Page<User> usersPage = userService.searchUsers(keyword, role,
                PageRequest.of(safePage, 10, Sort.by(Sort.Direction.DESC, "createdAt")));

        model.addAttribute("usersPage", usersPage);
        model.addAttribute("keyword", keyword != null ? keyword.trim() : "");
        model.addAttribute("selectedRole", role);
        model.addAttribute("roles", Role.values());
        model.addAttribute("activeAdminNav", "users");
        return "admin/users/list";
    }

    @PostMapping("/{id}/toggle-enabled")
    public String toggleEnabled(@PathVariable Long id,
                                @AuthenticationPrincipal CustomUserDetails principal,
                                RedirectAttributes redirectAttributes) {
        try {
            userService.toggleEnabled(id, principal.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật trạng thái hoạt động tài khoản.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/toggle-role")
    public String toggleRole(@PathVariable Long id,
                             @AuthenticationPrincipal CustomUserDetails principal,
                             RedirectAttributes redirectAttributes) {
        try {
            userService.toggleRole(id, principal.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật vai trò người dùng.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users";
    }
}
