package com.smartclinic.authuserservice.dto;

import com.smartclinic.authuserservice.model.Role;

public record AuthResponse(String token, String userId, String name, Role role) {
}
