package com.smartclinic.appointmentservice.dto;

import jakarta.validation.constraints.NotNull;

public record BookRequest(@NotNull Long slotId) {
}
