package com.smartclinic.notificationservice.repository;

import com.smartclinic.notificationservice.model.Notification;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface NotificationRepository extends MongoRepository<Notification, String> {

    List<Notification> findByStatusAndSendAtLessThanEqual(String status, LocalDateTime time);
    List<Notification> findByUserIdAndStatusOrderBySendAtDesc(String userId, String status);
    void deleteByRefIdAndStatus(String refId, String status);

}
