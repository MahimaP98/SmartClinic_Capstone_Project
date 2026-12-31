package com.smartclinic.notificationservice.controller;

import com.smartclinic.notificationservice.dto.NotificationRequest;
import com.smartclinic.notificationservice.model.Notification;
import com.smartclinic.notificationservice.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService service;

    public NotificationController(NotificationService service) { this.service = service; }

    @PostMapping
    public Notification create(@Valid @RequestBody NotificationRequest req) {
        return service.create(req);
    }

    @GetMapping("/me")
    public List<Notification> mine(@RequestHeader("User-Id") String userId) {
        return service.mine(userId);
    }
}
