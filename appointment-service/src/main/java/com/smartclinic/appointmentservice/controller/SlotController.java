package com.smartclinic.appointmentservice.controller;

import com.smartclinic.appointmentservice.dto.SlotRequest;
import com.smartclinic.appointmentservice.dto.SlotResponse;
import com.smartclinic.appointmentservice.service.SlotService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/slots")
public class SlotController {

    private final SlotService service;

    public SlotController(SlotService service) {
        this.service = service;
    }

    @PostMapping
    public SlotResponse add(@RequestHeader("User-Id") String userId,
                            @RequestHeader("User-Role") String role,
                            @Valid @RequestBody SlotRequest req) {
        return service.add(userId, role, req);
    }

    @GetMapping
    public List<SlotResponse> free(@RequestParam String doctorId, @RequestParam LocalDate date) {
        return service.free(doctorId, date);
    }
}
