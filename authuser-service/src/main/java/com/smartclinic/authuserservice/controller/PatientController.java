package com.smartclinic.authuserservice.controller;

import com.smartclinic.authuserservice.dto.*;
import com.smartclinic.authuserservice.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final ProfileService profileService;

    public PatientController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/{userId}")
    public PatientProfileResponse get(@PathVariable String userId,
                                      @RequestHeader("User-Id") String callerId,
                                      @RequestHeader("User-Role") String callerRole) {
        return profileService.getPatient(userId, callerId, callerRole);
    }

    //patient can update self data
    @PutMapping("/me")
    public PatientProfileResponse update(@RequestHeader("User-Id") String callerId,
                                         @Valid @RequestBody PatientProfileRequest req) {
        return profileService.updatePatient(callerId, req);
    }
}
