package com.smartclinic.authuserservice.dto;

import com.smartclinic.authuserservice.model.User;

public record DoctorResponse(String userId, String name, String specialization) {
    public static DoctorResponse from(User u) {
        return new DoctorResponse(u.getUserCode(), u.getName(), u.getSpecialization());
    }
}
