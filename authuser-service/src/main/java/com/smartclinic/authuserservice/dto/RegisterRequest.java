package com.smartclinic.authuserservice.dto;

import com.smartclinic.authuserservice.model.Role;
import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank(message = "Name is required") String name,
        @NotBlank(message = "Email is required") @Email(message = "Invalid email") String email,
        @NotBlank(message = "Password is required")
        @Size(min = 6, max = 72, message = "Password must be 6 to 72 characters") String password,
        String phone,
        @NotNull(message = "Role is required") Role role,
        String specialization,   // required for DOCTOR
        String registrationCode) {      // required for DOCTOR and STAFF
}
