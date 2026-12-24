package com.smartclinic.authuserservice.service;

import com.smartclinic.authuserservice.dto.*;
import com.smartclinic.authuserservice.exception.ForbiddenException;
import com.smartclinic.authuserservice.model.DoctorProfile;
import com.smartclinic.authuserservice.model.PatientProfile;
import com.smartclinic.authuserservice.repository.DoctorProfileRepository;
import com.smartclinic.authuserservice.repository.PatientProfileRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.NoSuchElementException;

@Service
@Transactional(readOnly = true)
public class ProfileService {

    private final PatientProfileRepository patientRepository;
    private final DoctorProfileRepository doctorRepository;

    public ProfileService(PatientProfileRepository patientRepository,
                          DoctorProfileRepository doctorRepository) {
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }

    // Patients see only their own profile; doctors and staff see any
    public PatientProfileResponse getPatient(String code, String callerId, String callerRole) {
        boolean clinician = "DOCTOR".equals(callerRole) || "STAFF".equals(callerRole);
        if (!clinician && !code.equals(callerId)) {
            throw new ForbiddenException("You can only view your own profile");
        }
        return PatientProfileResponse.from(findPatient(code));
    }

    @Transactional
    public PatientProfileResponse updatePatient(String callerId, PatientProfileRequest req) {
        PatientProfile p = findPatient(callerId);
        p.setDateOfBirth(req.dateOfBirth());
        p.setGender(req.gender());
        p.setBloodGroup(req.bloodGroup());
        p.setAddress(req.address());
        return PatientProfileResponse.from(p);   // saved automatically on commit
    }

    public Page<DoctorResponse> searchDoctors(String specialization, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id"));
        Page<DoctorProfile> doctors = (specialization == null || specialization.isBlank())
                ? doctorRepository.findAll(pageable)
                : doctorRepository.findBySpecializationIgnoreCase(specialization.trim(), pageable);
        return doctors.map(DoctorResponse::from);
    }

    public DoctorResponse getDoctor(String code) {
        return DoctorResponse.from(findDoctor(code));
    }

    @Transactional
    public DoctorResponse updateDoctor(String callerId, DoctorProfileRequest req) {
        DoctorProfile d = findDoctor(callerId);
        d.setSpecialization(req.specialization().trim());
        d.setQualification(req.qualification());
        d.setExperienceYears(req.experienceYears());
        return DoctorResponse.from(d);
    }

    private PatientProfile findPatient(String code) {
        return patientRepository.findByUser_UserCode(code)
                .orElseThrow(() -> new NoSuchElementException("Patient not found: " + code));
    }

    private DoctorProfile findDoctor(String code) {
        return doctorRepository.findByUser_UserCode(code)
                .orElseThrow(() -> new NoSuchElementException("Doctor not found: " + code));
    }
}
