package com.smartclinic.appointmentservice.dto;

import com.smartclinic.appointmentservice.model.DoctorSlot;

import java.time.LocalDate;
import java.time.LocalTime;

public record SlotResponse(Long id,
                           String doctorId,
                           LocalDate date,
                           LocalTime startTime) {
    public static SlotResponse from(DoctorSlot s) {
        return new SlotResponse(s.getId(), s.getDoctorId(), s.getDate(), s.getStartTime());
    }
}
