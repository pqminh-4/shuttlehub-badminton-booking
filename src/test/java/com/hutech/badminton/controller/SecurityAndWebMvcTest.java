package com.hutech.badminton.controller;

import com.hutech.badminton.config.CustomUserDetails;
import com.hutech.badminton.model.Court;
import com.hutech.badminton.model.User;
import com.hutech.badminton.model.enums.CourtStatus;
import com.hutech.badminton.model.enums.CourtType;
import com.hutech.badminton.model.enums.Role;
import com.hutech.badminton.repository.BookingRepository;
import com.hutech.badminton.repository.CourtRepository;
import com.hutech.badminton.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
class SecurityAndWebMvcTest {

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CourtRepository courtRepository;
    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;
    private CustomUserDetails customerPrincipal;
    private CustomUserDetails adminPrincipal;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        bookingRepository.deleteAll();
        courtRepository.deleteAll();
        userRepository.deleteAll();

        courtRepository.save(new Court("S1", "Sân 01 — Tiêu chuẩn", CourtType.STANDARD, "Thảm PVC",
                BigDecimal.valueOf(80000), CourtStatus.ACTIVE, 1, "Sân test"));

        User customer = userRepository.save(new User("khach_test", passwordEncoder.encode("123456"),
                "Khách Kiểm Thử", "khachtest@gmail.com", "0901234567", Role.CUSTOMER));
        User admin = userRepository.save(new User("admin_test", passwordEncoder.encode("Admin@123"),
                "Admin Kiểm Thử", "admintest@gmail.com", "0909888777", Role.ADMIN));

        customerPrincipal = new CustomUserDetails(customer);
        adminPrincipal = new CustomUserDetails(admin);
    }

    @Test
    @DisplayName("Khách vãng lai truy cập được trang chủ, lưới lịch & API lịch; bị chuyển hướng login khi vào /bookings/my")
    void guestAccessRules() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("ShuttleHub")));

        mockMvc.perform(get("/schedule"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Lưới lịch đặt sân trực quan")));

        mockMvc.perform(get("/api/schedule"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courts[0].courtCode").value("S1"));

        mockMvc.perform(get("/bookings/my"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("Phân quyền RBAC: CUSTOMER bị chặn 403 khi vào /admin, ADMIN truy cập thành công 200")
    void roleBasedAccessControlForAdminRoutes() throws Exception {
        mockMvc.perform(get("/admin").with(user(customerPrincipal)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/admin").with(user(adminPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Dashboard")));
    }

    @Test
    @DisplayName("Trang quản lý đơn Admin xử lý an toàn tham số phân trang/sắp xếp sai (?page=-1&size=999&sort=hacked)")
    void adminBookingsHandlesInvalidQueryParamsGracefully() throws Exception {
        mockMvc.perform(get("/admin/bookings")
                        .with(user(adminPrincipal))
                        .param("page", "-1")
                        .param("size", "999")
                        .param("sort", "hackedField,asc"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Hệ thống đã tự động chuẩn hóa")));
    }
}
