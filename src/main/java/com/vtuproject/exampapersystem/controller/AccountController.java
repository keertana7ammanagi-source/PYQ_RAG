package com.vtuproject.exampapersystem.controller;

import com.vtuproject.exampapersystem.service.AccountService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/account/password")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public String form() {
        return "account/password";
    }

    @PostMapping
    public String change(@RequestParam String currentPassword,
                         @RequestParam String newPassword,
                         @RequestParam String confirmPassword,
                         Authentication authentication,
                         Model model) {

        String error = accountService.changePassword(
                authentication.getName(), currentPassword, newPassword, confirmPassword);

        if (error != null) {
            model.addAttribute("error", error);
            return "account/password";
        }
        return "redirect:/account/password?changed";
    }
}