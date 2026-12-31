package com.smartclinic.notificationservice.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document("notifications")
public record Notification(@Id String id, String userId, String type, String message,
                           LocalDateTime sendAt, String status, String refId) {
    public Notification sent() {
        return new Notification(id, userId, type, message, sendAt, "SENT", refId);
    }
}
