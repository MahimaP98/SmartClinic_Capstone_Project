package com.smartclinic.scheduleservice.repository;

import com.smartclinic.scheduleservice.model.Slot;
import com.smartclinic.scheduleservice.model.SlotStatus;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SlotRepository extends JpaRepository<Slot, Long> {

    List<Slot> findByDoctorIdAndSlotDateAndStatusOrderByStartTime(
            String doctorId, LocalDate slotDate, SlotStatus status);

    // Overlap: existing.start < new.end AND existing.end > new.start
    boolean existsByDoctorIdAndSlotDateAndStartTimeLessThanAndEndTimeGreaterThan(
            String doctorId, LocalDate slotDate, LocalTime newEnd, LocalTime newStart);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Slot s where s.id = :id")
    Optional<Slot> findLocked(@Param("id") Long id);
}