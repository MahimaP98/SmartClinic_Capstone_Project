package com.smartclinic.appointmentservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "notification-service", url = "${notification.url}")
public interface NotificationClient {
    record Message(String userId, String type, String message,
                   java.time.LocalDateTime sendAt, String refId) { }

    @PostMapping("/api/notifications")
    void send(@RequestBody Message message);
}
