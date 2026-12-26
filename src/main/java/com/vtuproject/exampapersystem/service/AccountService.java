package com.vtuproject.exampapersystem.service;

import com.vtuproject.exampapersystem.model.User;
import com.vtuproject.exampapersystem.repository.UserRepository;
import com.vtuproject.exampapersystem.util.PasswordRules;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AccountService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AccountService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Returns an error message, or null when the password was changed. */
    public String changePassword(String email, String currentPassword, String newPassword, String confirmPassword) {
        User user = userRepository.findByEmail(email).orElseThrow();

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            return "Your current password is not correct.";
        }
        if (!newPassword.equals(confirmPassword)) {
            return "The new passwords do not match.";
        }
        String weakness = PasswordRules.check(newPassword);
        if (weakness != null) {
            return weakness;
        }
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            return "The new password must be different from the current one.";
        }

        user.setPassword(passwordEncoder.encode(newPassword));   // stored as a BCrypt hash, never as text
        userRepository.save(user);
        return null;
    }
}