package com.vtuproject.exampapersystem.controller;

import com.vtuproject.exampapersystem.dto.SubjectForm;
import com.vtuproject.exampapersystem.service.AcademicService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/subjects")
public class AdminSubjectController {

    private final AcademicService academicService;

    public AdminSubjectController(AcademicService academicService) {
        this.academicService = academicService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) Long schemeId,
                       @RequestParam(required = false) Long branchId,
                       @RequestParam(required = false) Long semesterId,
                       Model model) {
        fillModel(model, schemeId, branchId, semesterId);
        model.addAttribute("subjectForm", new SubjectForm());
        return "admin/subjects";
    }

    @PostMapping
    public String add(@Valid @ModelAttribute("subjectForm") SubjectForm form,
                      BindingResult result,
                      Model model,
                      RedirectAttributes redirectAttributes) {

        // Only run our own checks if the basic form fields are filled in
        if (!result.hasErrors()) {
            String error = academicService.checkNewSubject(form);
            if (error != null) {
                result.rejectValue("subjectCode", "invalid", error);
            }
        }

        if (result.hasErrors()) {
            fillModel(model, null, null, null);
            return "admin/subjects";
        }

        academicService.addSubject(form);
        redirectAttributes.addFlashAttribute("success", "Subject added successfully");
        return "redirect:/admin/subjects";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            academicService.deleteSubject(id);
            redirectAttributes.addFlashAttribute("success", "Subject deleted");
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error",
                    "This subject cannot be deleted because question papers, study material or searches still use it.");
        }
        return "redirect:/admin/subjects";
    }

    private void fillModel(Model model, Long schemeId, Long branchId, Long semesterId) {
        model.addAttribute("schemes", academicService.getSchemes());
        model.addAttribute("branches", academicService.getBranches());
        model.addAttribute("semesters", academicService.getSemesters());
        model.addAttribute("subjects", academicService.searchSubjects(schemeId, branchId, semesterId));
        model.addAttribute("selSchemeId", schemeId);
        model.addAttribute("selBranchId", branchId);
        model.addAttribute("selSemesterId", semesterId);
    }
}