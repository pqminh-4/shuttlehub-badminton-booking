package com.hutech.badminton.controller.admin;

import com.hutech.badminton.exception.BusinessException;
import com.hutech.badminton.model.PricingRule;
import com.hutech.badminton.model.enums.DayType;
import com.hutech.badminton.service.PricingService;
import jakarta.validation.Valid;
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

@Controller
@RequestMapping("/admin/pricing")
public class AdminPricingController {

    private final PricingService pricingService;

    public AdminPricingController(PricingService pricingService) {
        this.pricingService = pricingService;
    }

    @GetMapping
    public String listPricing(@RequestParam(name = "editId", required = false) Long editId, Model model) {
        PricingRule formRule = (editId != null) ? pricingService.findById(editId) : new PricingRule();
        if (editId == null) {
            formRule.setStartHour(17);
            formRule.setEndHour(21);
        }
        model.addAttribute("rules", pricingService.findAllRules());
        model.addAttribute("ruleForm", formRule);
        model.addAttribute("dayTypes", DayType.values());
        model.addAttribute("activeAdminNav", "pricing");
        return "admin/pricing/list";
    }

    @PostMapping("/save")
    public String saveRule(@Valid @ModelAttribute("ruleForm") PricingRule ruleForm,
                           BindingResult bindingResult,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("rules", pricingService.findAllRules());
            model.addAttribute("dayTypes", DayType.values());
            model.addAttribute("activeAdminNav", "pricing");
            return "admin/pricing/list";
        }
        try {
            pricingService.saveRule(ruleForm);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Lưu quy tắc bảng giá '" + ruleForm.getName() + "' thành công.");
            return "redirect:/admin/pricing";
        } catch (BusinessException ex) {
            model.addAttribute("rules", pricingService.findAllRules());
            model.addAttribute("dayTypes", DayType.values());
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("activeAdminNav", "pricing");
            return "admin/pricing/list";
        }
    }

    @PostMapping("/{id}/toggle")
    public String toggleRule(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        pricingService.toggleActive(id);
        redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật trạng thái áp dụng khung giá.");
        return "redirect:/admin/pricing";
    }

    @PostMapping("/{id}/delete")
    public String deleteRule(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        pricingService.deleteRule(id);
        redirectAttributes.addFlashAttribute("successMessage", "Đã xóa quy tắc giá.");
        return "redirect:/admin/pricing";
    }
}
