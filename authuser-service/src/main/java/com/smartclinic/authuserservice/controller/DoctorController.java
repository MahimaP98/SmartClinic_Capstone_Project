package com.smartclinic.authuserservice.controller;

import com.smartclinic.authuserservice.dto.DoctorResponse;
import com.smartclinic.authuserservice.service.AuthService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final AuthService authService;

    public DoctorController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping
    public List<DoctorResponse> all() {
        return authService.doctors();
    }
}
