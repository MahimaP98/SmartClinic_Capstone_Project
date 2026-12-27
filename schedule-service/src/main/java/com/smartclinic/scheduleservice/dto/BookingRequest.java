package com.smartclinic.scheduleservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BookingRequest(
        @NotNull(message = "Slot id is required") Long slotId,
        String patientId,   // only needed for STAFF
        @Size(max = 255, message = "Reason is too long") String reason) {
}