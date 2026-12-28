package com.smartclinic.appointmentservice.dto;

import com.smartclinic.appointmentservice.model.Status;

import java.time.LocalTime;

public record ReportRow(Long id, String patientId, String patientName,
                        String doctorId, String doctorName,
                        LocalTime startTime, Status status) {
}
