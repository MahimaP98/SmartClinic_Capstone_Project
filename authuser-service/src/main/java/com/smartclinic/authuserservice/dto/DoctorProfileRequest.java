package com.smartclinic.authuserservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record DoctorProfileRequest(
        @NotBlank(message = "Specialization is required") String specialization,
        String qualification,
        @Min(value = 0, message = "Experience cannot be negative") Integer experienceYears) {
}
