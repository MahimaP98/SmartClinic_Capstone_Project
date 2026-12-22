package com.smartclinic.authuserservice.dto;

import com.smartclinic.authuserservice.model.PatientProfile;
import java.time.LocalDate;

public record PatientProfileResponse(String userId, String name, String email, String phone,
                                     LocalDate dateOfBirth, String gender, String bloodGroup, String address) {
    public static PatientProfileResponse from(PatientProfile p) {
        return new PatientProfileResponse(p.getUser().getUserCode(), p.getUser().getName(),
                p.getUser().getEmail(), p.getUser().getPhone(), p.getDateOfBirth(),
                p.getGender(), p.getBloodGroup(), p.getAddress());
    }
}
