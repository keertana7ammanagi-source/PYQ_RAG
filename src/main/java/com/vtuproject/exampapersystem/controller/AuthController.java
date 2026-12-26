package com.vtuproject.exampapersystem.controller;

import com.vtuproject.exampapersystem.dto.RegisterForm;
import com.vtuproject.exampapersystem.service.UserService;
import com.vtuproject.exampapersystem.util.PasswordRules;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerForm", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("registerForm") RegisterForm form,
                               BindingResult result) {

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

        if (!result.hasFieldErrors("email") && userService.emailExists(form.getEmail())) {
            result.rejectValue("email", "duplicate", "This email is already registered");
        }

        if (result.hasErrors()) {
            return "register";   // show the form again with error messages
        }

        userService.registerStudent(form);
        return "redirect:/login?registered";
    }
}