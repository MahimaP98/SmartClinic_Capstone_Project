package com.smartclinic.medicalrecordservice.controller;

import com.smartclinic.medicalrecordservice.dto.PrescriptionResponse;
import com.smartclinic.medicalrecordservice.dto.VisitRequest;
import com.smartclinic.medicalrecordservice.model.Visit;
import com.smartclinic.medicalrecordservice.service.VisitService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class RecordController {

    private final VisitService service;
    public RecordController(VisitService service) {
        this.service = service;
    }

    @PostMapping("/records")
    public Visit add(@RequestHeader("User-Id") String userId,
                     @RequestHeader("User-Role") String role,
                     @Valid @RequestBody VisitRequest req) {
        return service.add(userId, role, req);
    }

    @GetMapping("/records/patient/{patientId}")
    public List<Visit> history(@RequestHeader("User-Id") String userId,
                               @RequestHeader("User-Role") String role,
                               @PathVariable String patientId) {
        return service.history(userId, role, patientId);
    }

    @GetMapping("/prescriptions/me")
    public List<PrescriptionResponse> mine(@RequestHeader("User-Id") String userId) {
        return service.prescriptions(userId);
    }

}
