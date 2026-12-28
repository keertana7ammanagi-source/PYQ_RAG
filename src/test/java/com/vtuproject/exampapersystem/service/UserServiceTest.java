package com.vtuproject.exampapersystem.service;

import com.vtuproject.exampapersystem.dto.FacultyForm;
import com.vtuproject.exampapersystem.dto.RegisterForm;
import com.vtuproject.exampapersystem.model.Role;
import com.vtuproject.exampapersystem.model.User;
import com.vtuproject.exampapersystem.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class UserServiceTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final UserService service = new UserService(userRepository, new BCryptPasswordEncoder());

    @Test
    void publicRegistrationAlwaysCreatesAStudent() {
        RegisterForm form = new RegisterForm();
        form.setFullName(" Asha ");
        form.setEmail("Asha@Test.com");
        form.setPassword("student123");
        form.setConfirmPassword("student123");
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);

        service.registerStudent(form);

        verify(userRepository).save(captor.capture());
        assertEquals(Role.STUDENT, captor.getValue().getRole());
        assertEquals("asha@test.com", captor.getValue().getEmail());
        assertTrue(captor.getValue().getPassword().startsWith("$2"));
    }

    @Test
    void noFormCanCarryARole() {
        // A "role" field on a form would let a caller pick their own role, so neither form may have one
        assertThrows(NoSuchFieldException.class, () -> RegisterForm.class.getDeclaredField("role"));
        assertThrows(NoSuchFieldException.class, () -> FacultyForm.class.getDeclaredField("role"));
    }
}