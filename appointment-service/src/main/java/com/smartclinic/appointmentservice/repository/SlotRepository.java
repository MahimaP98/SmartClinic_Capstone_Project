package com.smartclinic.appointmentservice.repository;

import com.smartclinic.appointmentservice.model.DoctorSlot;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.*;

public interface SlotRepository extends JpaRepository<DoctorSlot, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from DoctorSlot s where s.id = :id")
    Optional<DoctorSlot> lockById(@Param("id") Long id);

    //Finding doc id and date And Booked False Order ByStartTime
    List<DoctorSlot> findByDoctorIdAndDate(String doctorId, LocalDate date);
}