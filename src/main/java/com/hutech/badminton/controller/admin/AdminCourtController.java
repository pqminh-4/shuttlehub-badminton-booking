package com.hutech.badminton.controller.admin;

import com.hutech.badminton.exception.BusinessException;
import com.hutech.badminton.model.Court;
import com.hutech.badminton.model.enums.CourtStatus;
import com.hutech.badminton.model.enums.CourtType;
import com.hutech.badminton.service.CourtService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/courts")
public class AdminCourtController {

    private final CourtService courtService;

    public AdminCourtController(CourtService courtService) {
        this.courtService = courtService;
    }

    @GetMapping
    public String listCourts(Model model) {
        model.addAttribute("courts", courtService.findAll());
        model.addAttribute("activeAdminNav", "courts");
        return "admin/courts/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        Court court = new Court();
        court.setDisplayOrder(courtService.findAll().size() + 1);
        model.addAttribute("court", court);
        model.addAttribute("courtTypes", CourtType.values());
        model.addAttribute("courtStatuses", CourtStatus.values());
        model.addAttribute("isEdit", false);
        model.addAttribute("activeAdminNav", "courts");
        return "admin/courts/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("court", courtService.findById(id));
        model.addAttribute("courtTypes", CourtType.values());
        model.addAttribute("courtStatuses", CourtStatus.values());
        model.addAttribute("isEdit", true);
        model.addAttribute("activeAdminNav", "courts");
        return "admin/courts/form";
    }

    @PostMapping("/save")
    public String saveCourt(@Valid @ModelAttribute("court") Court court,
                            BindingResult bindingResult,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("courtTypes", CourtType.values());
            model.addAttribute("courtStatuses", CourtStatus.values());
            model.addAttribute("isEdit", court.getId() != null);
            model.addAttribute("activeAdminNav", "courts");
            return "admin/courts/form";
        }
        try {
            courtService.save(court);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Lưu thông tin sân '" + court.getName() + "' thành công.");
            return "redirect:/admin/courts";
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("courtTypes", CourtType.values());
            model.addAttribute("courtStatuses", CourtStatus.values());
            model.addAttribute("isEdit", court.getId() != null);
            model.addAttribute("activeAdminNav", "courts");
            return "admin/courts/form";
        }
    }

    @PostMapping("/{id}/toggle-status")
    public String toggleStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        courtService.toggleStatus(id);
        redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật trạng thái hoạt động của sân.");
        return "redirect:/admin/courts";
    }

    @PostMapping("/{id}/delete")
    public String deleteCourt(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            courtService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa sân khỏi hệ thống.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/courts";
    }
}
