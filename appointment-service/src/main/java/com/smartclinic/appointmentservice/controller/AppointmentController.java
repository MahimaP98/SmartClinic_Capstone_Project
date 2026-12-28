package com.smartclinic.appointmentservice.controller;

import com.smartclinic.appointmentservice.client.NotificationClient;
import com.smartclinic.appointmentservice.dto.*;
import com.smartclinic.appointmentservice.model.Status;
import com.smartclinic.appointmentservice.service.AppointmentService;
import jakarta.validation.Valid;
import org.slf4j.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private static final Logger log = LoggerFactory.getLogger(AppointmentController.class);

    private final AppointmentService service;
    private final NotificationClient notifications;

    public AppointmentController(AppointmentService service, NotificationClient notifications) {
        this.service = service;
        this.notifications = notifications;
    }

    @PostMapping
    public AppointmentResponse book(@RequestHeader("User-Id") String userId,
                                    @RequestHeader("User-Role") String role,
                                    @Valid @RequestBody BookRequest req) {
        return notify("BOOKED", service.book(userId, role, req.slotId()));
    }

    @PutMapping("/{id}/cancel")
    public AppointmentResponse cancel(@RequestHeader("User-Id") String userId,
                                      @RequestHeader("User-Role") String role,
                                      @PathVariable Long id) {
        return notify("CANCELLED", service.cancel(userId, role, id));
    }

    @PutMapping("/{id}/reschedule")
    public AppointmentResponse reschedule(@RequestHeader("User-Id") String userId,
                                          @RequestHeader("User-Role") String role,
                                          @PathVariable Long id,
                                          @Valid @RequestBody BookRequest req) {
        return notify("RESCHEDULED", service.reschedule(userId, role, id, req.slotId()));
    }

    @PutMapping("/{id}/status")
    public AppointmentResponse close(@RequestHeader("User-Id") String userId,
                                     @RequestHeader("User-Role") String role,
                                     @PathVariable Long id, @RequestParam Status status) {
        return service.close(userId, role, id, status);
    }

    @GetMapping("/me")
    public List<AppointmentResponse> mine(@RequestHeader("User-Id") String userId,
                                          @RequestHeader("User-Role") String role) {
        return service.mine(userId, role);
    }

    @GetMapping("/schedule")
    public List<AppointmentResponse> schedule(@RequestHeader("User-Id") String userId,
                                              @RequestHeader("User-Role") String role,
                                              @RequestParam LocalDate date) {
        return service.schedule(userId, role, date);
    }

    @GetMapping("/patient/{patientId}")
    public List<AppointmentResponse> history(@RequestHeader("User-Id") String userId,
                                             @RequestHeader("User-Role") String role,
                                             @PathVariable String patientId) {
        return service.history(userId, role, patientId);
    }

    // runs after the booking is committed, so a failure here does not undo it
    private AppointmentResponse notify(String type, AppointmentResponse a) {
        try {
            String ref = "APT" + a.id();
            String when = a.date() + " " + a.startTime();
            notifications.send(new NotificationClient.Message(a.patientId(), type,
                    "Appointment " + type.toLowerCase() + ": " + when, null, ref));
            if (!"CANCELLED".equals(type)) {
                var remindAt = a.date().atTime(a.startTime()).minusDays(1);
                for (String user : List.of(a.patientId(), a.doctorId())) {
                    notifications.send(new NotificationClient.Message(user, "REMINDER",
                            "Reminder: appointment on " + when, remindAt, ref));
                }
            }
        } catch (Exception e) {
            log.warn("Notification failed for appointment {}", a.id());
        }
        return a;
    }
}
