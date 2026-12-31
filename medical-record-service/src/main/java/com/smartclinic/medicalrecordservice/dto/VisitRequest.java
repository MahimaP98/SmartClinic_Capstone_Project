package com.smartclinic.medicalrecordservice.dto;

import com.smartclinic.medicalrecordservice.model.Medicine;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record VisitRequest(@NotBlank String patientId, @NotBlank String diagnosis,
                           List<String> symptoms, Map<String, String> testResults,
                           List<Medicine> medicines, @Future LocalDate followUpDate){
}
