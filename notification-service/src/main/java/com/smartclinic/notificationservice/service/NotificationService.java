package com.smartclinic.notificationservice.service;

import com.smartclinic.notificationservice.dto.NotificationRequest;
import com.smartclinic.notificationservice.model.Notification;
import com.smartclinic.notificationservice.repository.NotificationRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    public Notification create(NotificationRequest req) {
        // a booking change removes the old pending reminders
        if (req.refId() != null && !"REMINDER".equals(req.type())) {
            repository.deleteByRefIdAndStatus(req.refId(), "PENDING");
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime sendAt = req.sendAt() == null ? now : req.sendAt();

        String status = sendAt.isAfter(now) ? "PENDING" : "SENT";

        return repository.save(new Notification(null, req.userId(), req.type(),
                req.message(), sendAt, status, req.refId()));
    }

    public List<Notification> mine(String userId) {
        return repository.findByUserIdAndStatusOrderBySendAtDesc(userId, "SENT");
    }

    @Scheduled(fixedDelay = 60000)
    public void sendDue() {
        repository.findByStatusAndSendAtLessThanEqual("PENDING", LocalDateTime.now())
                .forEach(n -> repository.save(n.sent()));
    }
}
