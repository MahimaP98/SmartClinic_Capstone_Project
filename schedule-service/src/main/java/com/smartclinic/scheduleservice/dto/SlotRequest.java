package com.smartclinic.scheduleservice.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

public record SlotRequest(
        String doctorId,   // only needed for STAFF
        @NotNull(message = "Date is required") @Future(message = "Date must be in the future") LocalDate slotDate,
        @NotNull(message = "Start time is required") LocalTime startTime,
        @NotNull(message = "End time is required") LocalTime endTime) {
}