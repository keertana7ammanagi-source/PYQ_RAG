package com.vtuproject.exampapersystem.controller;

import com.vtuproject.exampapersystem.dto.FacultyForm;
import com.vtuproject.exampapersystem.service.FacultyService;
import com.vtuproject.exampapersystem.util.PasswordRules;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/faculty")
public class AdminFacultyController {

    private final FacultyService facultyService;

    public AdminFacultyController(FacultyService facultyService) {
        this.facultyService = facultyService;
    }

    @GetMapping
    public String page(Model model) {
        fillModel(model);
        model.addAttribute("facultyForm", new FacultyForm());
        return "admin/faculty";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("facultyForm") FacultyForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {

        if (!result.hasFieldErrors("password")) {
            String weakness = PasswordRules.check(form.getPassword());
            if (weakness != null) {
                result.rejectValue("password", "weak", weakness);
            }
        }

        if (!result.hasFieldErrors("password") && !result.hasFieldErrors("confirmPassword")
                && !form.getPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Passwords do not match");
        }

        if (!result.hasFieldErrors("email") && facultyService.emailExists(form.getEmail())) {
            result.rejectValue("email", "duplicate", "This email is already registered");
        }

        if (!result.hasErrors()) {
            try {
                facultyService.createFaculty(form);
                redirectAttributes.addFlashAttribute("success",
                        "Faculty account created for " + form.getFullName().trim());
                return "redirect:/admin/faculty";
            } catch (DataIntegrityViolationException e) {
                // Another admin used the same email at the same moment: the database rule caught it
                result.rejectValue("email", "duplicate", "This email is already registered");
            }
        }

        fillModel(model);
        return "admin/faculty";   // show the form again with the error messages
    }

    private void fillModel(Model model) {
        model.addAttribute("faculty", facultyService.findAllFaculty());
    }
}