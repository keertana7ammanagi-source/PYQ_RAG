package com.vtuproject.exampapersystem.service;

import com.vtuproject.exampapersystem.dto.FacultyForm;
import com.vtuproject.exampapersystem.model.Role;
import com.vtuproject.exampapersystem.model.User;
import com.vtuproject.exampapersystem.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FacultyServiceTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final FacultyService service = new FacultyService(userRepository, passwordEncoder);

    private static FacultyForm form(String name, String email, String password) {
        FacultyForm form = new FacultyForm();
        form.setFullName(name);
        form.setEmail(email);
        form.setPassword(password);
        form.setConfirmPassword(password);
        return form;
    }

    @Test
    void createsAnAccountWithTheAdminRole() {
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User saved = service.createFaculty(form("  Dr. Rao  ", "  Rao@College.EDU ", "Faculty123"));

        assertEquals(Role.ADMIN, saved.getRole());
        assertEquals("Dr. Rao", saved.getFullName());
        assertEquals("rao@college.edu", saved.getEmail());
    }

    @Test
    void storesOnlyABCryptHashOfThePassword() {
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);

        service.createFaculty(form("Dr. Rao", "rao@college.edu", "Faculty123"));

        verify(userRepository).save(captor.capture());
        String stored = captor.getValue().getPassword();
        assertNotEquals("Faculty123", stored);
        assertTrue(stored.startsWith("$2"), "expected a BCrypt hash but got " + stored);
        assertTrue(passwordEncoder.matches("Faculty123", stored));
        assertFalse(passwordEncoder.matches("faculty123", stored));
    }

    @Test
    void twoAccountsWithTheSamePasswordGetDifferentHashes() {
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);

        service.createFaculty(form("Dr. Rao", "rao@college.edu", "Faculty123"));
        service.createFaculty(form("Dr. Iyer", "iyer@college.edu", "Faculty123"));

        verify(userRepository, times(2)).save(captor.capture());
        String first = captor.getAllValues().get(0).getPassword();
        String second = captor.getAllValues().get(1).getPassword();
        assertNotEquals(first, second);          // every BCrypt hash has its own random salt
        assertTrue(passwordEncoder.matches("Faculty123", first));
        assertTrue(passwordEncoder.matches("Faculty123", second));
    }

    @Test
    void emailCheckIgnoresCapitalsAndSpaces() {
        when(userRepository.existsByEmail("rao@college.edu")).thenReturn(true);

        assertTrue(service.emailExists("  RAO@College.edu "));
        assertFalse(service.emailExists("other@college.edu"));
    }

    @Test
    void listsOnlyAccountsWithTheAdminRole() {
        User admin = new User();
        admin.setFullName("System Admin");
        admin.setRole(Role.ADMIN);
        when(userRepository.findByRoleOrderByFullNameAsc(Role.ADMIN)).thenReturn(List.of(admin));

        assertEquals(List.of(admin), service.findAllFaculty());
        verify(userRepository, never()).findByRoleOrderByFullNameAsc(Role.STUDENT);
    }
}