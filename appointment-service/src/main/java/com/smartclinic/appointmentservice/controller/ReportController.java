package com.smartclinic.appointmentservice.controller;

import com.smartclinic.appointmentservice.dto.DailyReport;
import com.smartclinic.appointmentservice.service.AppointmentService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final AppointmentService service;

    public ReportController(AppointmentService service) { this.service = service; }

    @GetMapping("/daily")
    public DailyReport daily(@RequestHeader("User-Role") String role,
                             @RequestParam LocalDate date) {
        return service.report(role, date);
    }
}
