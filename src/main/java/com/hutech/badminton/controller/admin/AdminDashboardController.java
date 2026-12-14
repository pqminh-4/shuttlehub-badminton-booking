package com.hutech.badminton.controller.admin;

import com.hutech.badminton.dto.DashboardStatsDto;
import com.hutech.badminton.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    private final DashboardService dashboardService;

    public AdminDashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public String dashboard(Model model) {
        DashboardStatsDto stats = dashboardService.getStats();
        model.addAttribute("stats", stats);
        model.addAttribute("activeAdminNav", "dashboard");
        return "admin/dashboard";
    }
}
