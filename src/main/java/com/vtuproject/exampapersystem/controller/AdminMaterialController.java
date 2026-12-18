package com.vtuproject.exampapersystem.controller;

import com.vtuproject.exampapersystem.dto.MaterialUploadForm;
import com.vtuproject.exampapersystem.model.MaterialType;
import com.vtuproject.exampapersystem.model.User;
import com.vtuproject.exampapersystem.repository.UserRepository;
import com.vtuproject.exampapersystem.service.AcademicService;
import com.vtuproject.exampapersystem.service.StudyMaterialService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.Map;

@Controller
@RequestMapping("/admin/materials")
public class AdminMaterialController {

    private final StudyMaterialService materialService;
    private final AcademicService academicService;
    private final UserRepository userRepository;

    public AdminMaterialController(StudyMaterialService materialService,
                                   AcademicService academicService,
                                   UserRepository userRepository) {
        this.materialService = materialService;
        this.academicService = academicService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String page(Model model) {
        fillModel(model);
        model.addAttribute("materialUploadForm", new MaterialUploadForm());
        return "admin/materials";
    }

    @PostMapping
    public String upload(@Valid @ModelAttribute("materialUploadForm") MaterialUploadForm form,
                         BindingResult result,
                         Authentication authentication,
                         Model model,
                         RedirectAttributes redirectAttributes) {

        // Our own checks: file, module rule, permission, subject code (2 stages)
        Map<String, String> errors = materialService.validate(form);
        errors.forEach((field, message) -> {
            if (!result.hasFieldErrors(field)) {
                result.rejectValue(field, "invalid", message);
            }
        });

        if (result.hasErrors()) {
            fillModel(model);
            return "admin/materials";
        }

        User uploader = userRepository.findByEmail(authentication.getName()).orElseThrow();
        try {
            materialService.save(form, uploader);
        } catch (IOException e) {
            result.reject("storage", "Could not save the file. Please try again.");
            fillModel(model);
            return "admin/materials";
        }

        redirectAttributes.addFlashAttribute("success", "Study material uploaded");
        return "redirect:/admin/materials";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (materialService.delete(id)) {
            redirectAttributes.addFlashAttribute("success", "Study material deleted");
        } else {
            redirectAttributes.addFlashAttribute("error", "Study material not found");
        }
        return "redirect:/admin/materials";
    }

    private void fillModel(Model model) {
        model.addAttribute("schemes", academicService.getSchemes());
        model.addAttribute("branches", academicService.getBranches());
        model.addAttribute("semesters", academicService.getSemesters());
        model.addAttribute("types", MaterialType.values());
        model.addAttribute("materials", materialService.findAll());
    }
}