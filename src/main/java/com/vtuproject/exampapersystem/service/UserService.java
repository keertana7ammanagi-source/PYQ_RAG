package com.vtuproject.exampapersystem.service;

import com.vtuproject.exampapersystem.dto.RegisterForm;
import com.vtuproject.exampapersystem.model.Role;
import com.vtuproject.exampapersystem.model.User;
import com.vtuproject.exampapersystem.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email.trim().toLowerCase());
    }

    public void registerStudent(RegisterForm form) {
        User user = new User();
        user.setFullName(form.getFullName().trim());
        user.setEmail(form.getEmail().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setRole(Role.STUDENT);   // always STUDENT, set by the server
        userRepository.save(user);
    }
}