package com.smartclinic.medicalrecordservice.dto;

import com.smartclinic.medicalrecordservice.model.Medicine;
import com.smartclinic.medicalrecordservice.model.Visit;

import java.time.LocalDate;
import java.util.List;

public record PrescriptionResponse(String visitId, String doctorId, LocalDate date,
                                   List<Medicine> medicines, LocalDate followUpDate) {
    public static PrescriptionResponse from(Visit v) {
        return new PrescriptionResponse(v.id(), v.doctorId(), v.visitDate(),
                v.medicines(), v.followUpDate());
    }
}
