package com.vtuproject.exampapersystem.controller;

import com.vtuproject.exampapersystem.model.ApprovalStatus;
import com.vtuproject.exampapersystem.service.PaperService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/papers")
public class AdminPaperController {

    private final PaperService paperService;

    public AdminPaperController(PaperService paperService) {
        this.paperService = paperService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "PENDING") ApprovalStatus status, Model model) {
        model.addAttribute("papers", paperService.findByStatus(status));
        model.addAttribute("selectedStatus", status);
        model.addAttribute("statuses", ApprovalStatus.values());
        return "admin/papers";
    }

    @PostMapping("/{id}/approve")
    public String approve(@PathVariable Long id,
                          @RequestParam(defaultValue = "PENDING") ApprovalStatus view,
                          RedirectAttributes redirectAttributes) {
        return change(id, ApprovalStatus.APPROVED, view, redirectAttributes, "Paper approved");
    }

    @PostMapping("/{id}/reject")
    public String reject(@PathVariable Long id,
                         @RequestParam(defaultValue = "PENDING") ApprovalStatus view,
                         RedirectAttributes redirectAttributes) {
        return change(id, ApprovalStatus.REJECTED, view, redirectAttributes, "Paper rejected");
    }

    private String change(Long id, ApprovalStatus newStatus, ApprovalStatus view,
                          RedirectAttributes redirectAttributes, String message) {
        if (paperService.changeStatus(id, newStatus)) {
            redirectAttributes.addFlashAttribute("success", message);
        } else {
            redirectAttributes.addFlashAttribute("error", "Paper not found");
        }
        return "redirect:/admin/papers?status=" + view.name();
    }
}