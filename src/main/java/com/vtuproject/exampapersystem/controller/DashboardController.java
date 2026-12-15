package com.vtuproject.exampapersystem.controller;

import com.vtuproject.exampapersystem.model.User;
import com.vtuproject.exampapersystem.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final UserRepository userRepository;

    public DashboardController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // After login, send each role to its own dashboard
    @GetMapping({"/", "/home"})
    public String home(Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return isAdmin ? "redirect:/admin/dashboard" : "redirect:/student/dashboard";
    }

    @GetMapping("/student/dashboard")
    public String studentDashboard(Authentication authentication, Model model) {
        model.addAttribute("fullName", findName(authentication));
        return "student/dashboard";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Authentication authentication, Model model) {
        model.addAttribute("fullName", findName(authentication));
        return "admin/dashboard";
    }

    private String findName(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .map(User::getFullName)
                .orElse("User");
    }
}