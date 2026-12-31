package com.smartclinic.medicalrecordservice.repository;

import com.smartclinic.medicalrecordservice.model.Visit;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface VisitRepository extends MongoRepository<Visit, String> {
    //OrderByVisitDateDesc
    List<Visit> findByPatientId(String patientId);
}
