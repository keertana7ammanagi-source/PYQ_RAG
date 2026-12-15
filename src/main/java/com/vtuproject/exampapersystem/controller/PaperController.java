package com.vtuproject.exampapersystem.controller;

import com.vtuproject.exampapersystem.dto.PaperUploadForm;
import com.vtuproject.exampapersystem.model.Role;
import com.vtuproject.exampapersystem.model.User;
import com.vtuproject.exampapersystem.repository.UserRepository;
import com.vtuproject.exampapersystem.service.AcademicService;
import com.vtuproject.exampapersystem.service.PaperService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.Map;

@Controller
@RequestMapping("/papers")
public class PaperController {

    private final PaperService paperService;
    private final AcademicService academicService;
    private final UserRepository userRepository;

    public PaperController(PaperService paperService,
                           AcademicService academicService,
                           UserRepository userRepository) {
        this.paperService = paperService;
        this.academicService = academicService;
        this.userRepository = userRepository;
    }

    @GetMapping("/upload")
    public String uploadPage(Model model) {
        fillModel(model);
        model.addAttribute("paperUploadForm", new PaperUploadForm());
        return "papers/upload";
    }

    @PostMapping("/upload")
    public String upload(@Valid @ModelAttribute("paperUploadForm") PaperUploadForm form,
                         BindingResult result,
                         Authentication authentication,
                         Model model,
                         RedirectAttributes redirectAttributes) {

        // Our own checks: file, year, session, subject code (2 stages)
        Map<String, String> errors = paperService.validate(form);
        errors.forEach((field, message) -> {
            if (!result.hasFieldErrors(field)) {
                result.rejectValue(field, "invalid", message);
            }
        });

        if (result.hasErrors()) {
            fillModel(model);
            return "papers/upload";
        }

        User uploader = userRepository.findByEmail(authentication.getName()).orElseThrow();
        try {
            paperService.save(form, uploader);
        } catch (IOException e) {
            result.reject("storage", "Could not save the file. Please try again.");
            fillModel(model);
            return "papers/upload";
        }

        if (uploader.getRole() == Role.ADMIN) {
            redirectAttributes.addFlashAttribute("success", "Paper uploaded and approved.");
        } else {
            redirectAttributes.addFlashAttribute("success",
                    "Paper uploaded. Students will see it after the admin approves it.");
        }
        return "redirect:/papers/my";
    }

    @GetMapping("/my")
    public String myUploads(Authentication authentication, Model model) {
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow();
        model.addAttribute("papers", paperService.findUploadsOf(user.getId()));
        return "papers/my";
    }

    private void fillModel(Model model) {
        model.addAttribute("schemes", academicService.getSchemes());
        model.addAttribute("branches", academicService.getBranches());
        model.addAttribute("semesters", academicService.getSemesters());
        model.addAttribute("sessions", PaperService.SESSIONS);
    }
}