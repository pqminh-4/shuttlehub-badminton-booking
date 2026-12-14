package com.hutech.badminton.controller;

import com.hutech.badminton.service.AddonServiceManager;
import com.hutech.badminton.service.CourtService;
import com.hutech.badminton.service.PricingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;

@Controller
public class HomeController {

    private final CourtService courtService;
    private final PricingService pricingService;
    private final AddonServiceManager addonServiceManager;

    public HomeController(CourtService courtService,
                          PricingService pricingService,
                          AddonServiceManager addonServiceManager) {
        this.courtService = courtService;
        this.pricingService = pricingService;
        this.addonServiceManager = addonServiceManager;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("courts", courtService.findAll());
        model.addAttribute("pricingRules", pricingService.findActiveRules());
        model.addAttribute("services", addonServiceManager.findAvailableForBooking());
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("activeNav", "home");
        return "home";
    }

    @GetMapping("/courts")
    public String courts(Model model) {
        model.addAttribute("courts", courtService.findAll());
        model.addAttribute("pricingRules", pricingService.findActiveRules());
        model.addAttribute("services", addonServiceManager.findAvailableForBooking());
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("activeNav", "courts");
        return "courts";
    }

    @GetMapping("/error/403")
    public String accessDenied() {
        return "error/403";
    }
}
