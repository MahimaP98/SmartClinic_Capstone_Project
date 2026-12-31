package com.smartclinic.medicalrecordservice.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Document("visits")
public record Visit(@Id String id, String patientId, String doctorId, LocalDate visitDate,
                    String diagnosis, List<String> symptoms, Map<String, String> testResults,
                    List<Medicine> medicines, LocalDate followUpDate) {
}
