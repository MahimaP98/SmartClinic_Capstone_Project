package com.smartclinic.notificationservice.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public record NotificationRequest(@NotBlank String userId, @NotBlank String type,
                                  @NotBlank String message, LocalDateTime sendAt, String refId) {
}
