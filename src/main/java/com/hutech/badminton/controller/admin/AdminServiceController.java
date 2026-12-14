package com.hutech.badminton.controller.admin;

import com.hutech.badminton.exception.BusinessException;
import com.hutech.badminton.model.AddonService;
import com.hutech.badminton.model.enums.ServiceCategory;
import com.hutech.badminton.service.AddonServiceManager;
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
@RequestMapping("/admin/services")
public class AdminServiceController {

    private final AddonServiceManager addonServiceManager;

    public AdminServiceController(AddonServiceManager addonServiceManager) {
        this.addonServiceManager = addonServiceManager;
    }

    @GetMapping
    public String listServices(@RequestParam(name = "editId", required = false) Long editId, Model model) {
        AddonService form = (editId != null) ? addonServiceManager.findById(editId) : new AddonService();
        model.addAttribute("services", addonServiceManager.findAll());
        model.addAttribute("serviceForm", form);
        model.addAttribute("categories", ServiceCategory.values());
        model.addAttribute("activeAdminNav", "services");
        return "admin/services/list";
    }

    @PostMapping("/save")
    public String saveService(@Valid @ModelAttribute("serviceForm") AddonService serviceForm,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("services", addonServiceManager.findAll());
            model.addAttribute("categories", ServiceCategory.values());
            model.addAttribute("activeAdminNav", "services");
            return "admin/services/list";
        }
        addonServiceManager.save(serviceForm);
        redirectAttributes.addFlashAttribute("successMessage",
                "Lưu dịch vụ '" + serviceForm.getName() + "' thành công.");
        return "redirect:/admin/services";
    }

    @PostMapping("/{id}/toggle")
    public String toggleService(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        addonServiceManager.toggleActive(id);
        redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật trạng thái dịch vụ.");
        return "redirect:/admin/services";
    }

    @PostMapping("/{id}/delete")
    public String deleteService(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            addonServiceManager.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa dịch vụ phụ trợ.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/services";
    }
}
