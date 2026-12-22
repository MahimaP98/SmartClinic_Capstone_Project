package com.smartclinic.authuserservice.dto;

import jakarta.validation.constraints.Past;
import java.time.LocalDate;

public record PatientProfileRequest(
        @Past(message = "Date of birth must be in the past") LocalDate dateOfBirth,
        String gender,
        String bloodGroup,
        String address) {
}