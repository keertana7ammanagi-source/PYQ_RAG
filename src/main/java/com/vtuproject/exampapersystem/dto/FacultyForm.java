package com.vtuproject.exampapersystem.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** What the admin types to create a faculty account. There is deliberately no role field. */
public class FacultyForm {

    @NotBlank(message = "Full name is required")
    @Size(max = 100, message = "Name is too long")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email")
    @Size(max = 150, message = "Email is too long")
    private String email;

    // The password rules are checked by PasswordRules in the controller
    @NotBlank(message = "Password is required")
    private String password;

    @NotBlank(message = "Please confirm the password")
    private String confirmPassword;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}