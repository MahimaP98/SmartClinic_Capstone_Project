package com.smartclinic.authuserservice.controller;

import com.smartclinic.authuserservice.dto.*;
import com.smartclinic.authuserservice.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final ProfileService profileService;

    public DoctorController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public Page<DoctorResponse> search(@RequestParam(required = false) String specialization,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "10") int size) {
        return profileService.searchDoctors(specialization, page, size);
    }

    @GetMapping("/{userId}")
    public DoctorResponse get(@PathVariable String userId) {
        return profileService.getDoctor(userId);
    }

    //doctor can update self data
    @PutMapping("/me")
    public DoctorResponse update(@RequestHeader("User-Id") String callerId,
                                 @Valid @RequestBody DoctorProfileRequest req) {
        return profileService.updateDoctor(callerId, req);
    }
}
