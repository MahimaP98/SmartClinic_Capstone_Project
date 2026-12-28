package com.smartclinic.appointmentservice.repository;

import com.smartclinic.appointmentservice.model.Appointment;
import feign.Param;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Appointment a where a.id = :id")
    Optional<Appointment> lockById(@Param("id") Long id);

    List<Appointment> findByPatientId(String patientId);

    //OrderBySlotStartTime
    List<Appointment> findBySlotDoctorIdAndSlotDate(String doctorId, LocalDate date);
    List<Appointment> findBySlotDate(LocalDate date);
    boolean existsByPatientIdAndSlotDoctorId(String patientId, String doctorId);
}
