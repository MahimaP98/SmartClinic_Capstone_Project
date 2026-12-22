package com.smartclinic.authuserservice.dto;

import com.smartclinic.authuserservice.model.Role;
import com.smartclinic.authuserservice.model.User;

public record UserResponse(String userId, String name,
                           String email, String phone,
                           Role role) {

    public static UserResponse from(User u) {
        return new UserResponse(u.getUserCode(),
                u.getName(),
                u.getEmail(),
                u.getPhone(),
                u.getRole());
    }
}
