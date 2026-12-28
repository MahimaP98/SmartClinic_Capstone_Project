package com.smartclinic.appointmentservice.dto;

import com.smartclinic.appointmentservice.model.Appointment;
import com.smartclinic.appointmentservice.model.DoctorSlot;
import com.smartclinic.appointmentservice.model.Status;

import java.time.LocalDate;
import java.time.LocalTime;

public record AppointmentResponse(Long id, String patientId, String doctorId,
                                  LocalDate date, LocalTime startTime, Status status) {
    public static AppointmentResponse from(Appointment a) {
        DoctorSlot s = a.getSlot();
        return new AppointmentResponse(a.getId(), a.getPatientId(), s.getDoctorId(),
                s.getDate(), s.getStartTime(), a.getStatus());
    }
}
