package com.vtuproject.exampapersystem.service;

import com.vtuproject.exampapersystem.dto.FacultyForm;
import com.vtuproject.exampapersystem.model.Role;
import com.vtuproject.exampapersystem.model.User;
import com.vtuproject.exampapersystem.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class FacultyService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public FacultyService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email.trim().toLowerCase(Locale.ROOT));
    }

    /** Every account with admin privileges: the first admin and all faculty accounts, sorted by name. */
    public List<User> findAllFaculty() {
        return userRepository.findByRoleOrderByFullNameAsc(Role.ADMIN);
    }

    /** Creates an account with full admin privileges. The caller must check the email and password first. */
    public User createFaculty(FacultyForm form) {
        User user = new User();
        user.setFullName(form.getFullName().trim());
        user.setEmail(form.getEmail().trim().toLowerCase(Locale.ROOT));
        user.setPassword(passwordEncoder.encode(form.getPassword()));   // stored as a BCrypt hash
        user.setRole(Role.ADMIN);                                       // set by the server, never by the form
        return userRepository.save(user);
    }
}