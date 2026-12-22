package com.smartclinic.authuserservice.dto;

import com.smartclinic.authuserservice.model.DoctorProfile;

public record DoctorResponse(String userId, String name, String specialization,
                             String qualification, Integer experienceYears) {
    public static DoctorResponse from(DoctorProfile d) {
        return new DoctorResponse(d.getUser().getUserCode(), d.getUser().getName(),
                d.getSpecialization(), d.getQualification(), d.getExperienceYears());
    }
}
