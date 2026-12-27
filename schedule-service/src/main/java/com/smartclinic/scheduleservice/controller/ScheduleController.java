package com.smartclinic.scheduleservice.controller;

import com.smartclinic.scheduleservice.dto.*;
import com.smartclinic.scheduleservice.model.*;
import com.smartclinic.scheduleservice.service.ScheduleService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/schedule")
public class ScheduleController {

    private final ScheduleService service;

    public ScheduleController(ScheduleService service) {
        this.service = service;
    }

    @PostMapping("/slots")
    @ResponseStatus(HttpStatus.CREATED)
    public Slot createSlot(@Valid @RequestBody SlotRequest req,
                           @RequestHeader("User-Id") String callerId,
                           @RequestHeader("User-Role") String role) {
        return service.createSlot(req, callerId, role);
    }

    @GetMapping("/slots")
    public List<Slot> availableSlots(@RequestParam("doctorId") String doctorId,
                                     @RequestParam("date") LocalDate date) {
        return service.availableSlots(doctorId, date);
    }

    @DeleteMapping("/slots/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSlot(@PathVariable("id") Long id,
                           @RequestHeader("User-Id") String callerId,
                           @RequestHeader("User-Role") String role) {
        service.deleteSlot(id, callerId, role);
    }

    @PostMapping("/appointments")
    @ResponseStatus(HttpStatus.CREATED)
    public Appointment book(@Valid @RequestBody BookingRequest req,
                            @RequestHeader("User-Id") String callerId,
                            @RequestHeader("User-Role") String role) {
        return service.book(req, callerId, role);
    }

    @GetMapping("/appointments")
    public Page<Appointment> list(@RequestHeader("User-Id") String callerId,
                                  @RequestHeader("User-Role") String role,
                                  @RequestParam(name = "page", defaultValue = "0") int page,
                                  @RequestParam(name = "size", defaultValue = "10") int size) {
        return service.list(callerId, role, page, size);
    }

    @PatchMapping("/appointments/{id}/cancel")
    public Appointment cancel(@PathVariable("id") Long id,
                              @RequestHeader("User-Id") String callerId,
                              @RequestHeader("User-Role") String role) {
        return service.cancel(id, callerId, role);
    }

    @PatchMapping("/appointments/{id}/complete")
    public Appointment complete(@PathVariable("id") Long id,
                                @RequestHeader("User-Id") String callerId,
                                @RequestHeader("User-Role") String role) {
        return service.complete(id, callerId, role);
    }
}