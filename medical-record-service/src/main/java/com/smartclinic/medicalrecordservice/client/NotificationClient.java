package com.smartclinic.medicalrecordservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDateTime;

@FeignClient(name = "notification-service", url = "${notification.url}")
public interface NotificationClient {
    record Message(String userId, String type, String message, LocalDateTime sendAt, String refId) { }

    @PostMapping("/api/notifications")
    void send(@RequestBody Message message);
}
