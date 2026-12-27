package com.smartclinic.scheduleservice.service;

import com.smartclinic.scheduleservice.dto.*;
import com.smartclinic.scheduleservice.exception.ForbiddenException;
import com.smartclinic.scheduleservice.model.*;
import com.smartclinic.scheduleservice.repository.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ScheduleService {

    private final SlotRepository slots;
    private final AppointmentRepository appointments;

    public ScheduleService(SlotRepository slots, AppointmentRepository appointments) {
        this.slots = slots;
        this.appointments = appointments;
    }

    @Transactional
    public Slot createSlot(SlotRequest req, String callerId, String role) {
        String doctorId = actingFor("DOCTOR", req.doctorId(), callerId, role);
        if (!req.endTime().isAfter(req.startTime())) {
            throw new IllegalArgumentException("End time must be after start time");
        }
        if (slots.existsByDoctorIdAndSlotDateAndStartTimeLessThanAndEndTimeGreaterThan(
                doctorId, req.slotDate(), req.endTime(), req.startTime())) {
            throw new IllegalStateException("This slot overlaps an existing one");
        }
        Slot s = new Slot();
        s.setDoctorId(doctorId);
        s.setSlotDate(req.slotDate());
        s.setStartTime(req.startTime());
        s.setEndTime(req.endTime());
        s.setStatus(SlotStatus.AVAILABLE);
        return slots.save(s);
    }

    public List<Slot> availableSlots(String doctorId, LocalDate date) {
        return slots.findByDoctorIdAndSlotDateAndStatusOrderByStartTime(doctorId, date, SlotStatus.AVAILABLE);
    }

    @Transactional
    public void deleteSlot(Long id, String callerId, String role) {
        Slot s = findSlot(id);
        actingFor("DOCTOR", s.getDoctorId(), callerId, role);
        if (s.getStatus() == SlotStatus.BOOKED) {
            throw new IllegalStateException("Cancel the appointment before deleting this slot");
        }
        slots.delete(s);
    }

    @Transactional
    public Appointment book(BookingRequest req, String callerId, String role) {
        String patientId = actingFor("PATIENT", req.patientId(), callerId, role);
        Slot s = findSlot(req.slotId());
        if (s.getStatus() != SlotStatus.AVAILABLE) {
            throw new IllegalStateException("Slot is already booked");
        }
        if (LocalDateTime.of(s.getSlotDate(), s.getStartTime()).isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("Slot is in the past");
        }
        s.setStatus(SlotStatus.BOOKED);

        Appointment a = new Appointment();
        a.setSlotId(s.getId());
        a.setDoctorId(s.getDoctorId());
        a.setSlotDate(s.getSlotDate());
        a.setStartTime(s.getStartTime());
        a.setEndTime(s.getEndTime());
        a.setPatientId(patientId);
        a.setReason(req.reason());
        a.setStatus(AppointmentStatus.BOOKED);
        return appointments.save(a);
    }

    public Page<Appointment> list(String callerId, String role, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("slotDate", "startTime"));
        return switch (role) {
            case "PATIENT" -> appointments.findByPatientId(callerId, pageable);
            case "DOCTOR" -> appointments.findByDoctorId(callerId, pageable);
            case "STAFF" -> appointments.findAll(pageable);
            default -> throw new ForbiddenException("Unknown role");
        };
    }

    @Transactional
    public Appointment cancel(Long id, String callerId, String role) {
        Appointment a = findBooked(id);
        boolean allowed = "STAFF".equals(role)
                || ("PATIENT".equals(role) && a.getPatientId().equals(callerId))
                || ("DOCTOR".equals(role) && a.getDoctorId().equals(callerId));
        if (!allowed) {
            throw new ForbiddenException("This is not your appointment");
        }
        a.setStatus(AppointmentStatus.CANCELLED);
        slots.findLocked(a.getSlotId()).ifPresent(s -> s.setStatus(SlotStatus.AVAILABLE));
        return a;
    }

    @Transactional
    public Appointment complete(Long id, String callerId, String role) {
        Appointment a = findBooked(id);
        actingFor("DOCTOR", a.getDoctorId(), callerId, role);
        a.setStatus(AppointmentStatus.COMPLETED);
        return a;
    }

    // The owner acts for themselves; STAFF must say whom they act for
    private String actingFor(String ownerRole, String targetId, String callerId, String role) {
        if (ownerRole.equals(role) && (targetId == null || targetId.equals(callerId))) {
            return callerId;
        }
        if ("STAFF".equals(role)) {
            if (targetId == null || targetId.isBlank()) {
                throw new IllegalArgumentException(ownerRole.toLowerCase() + "Id is required");
            }
            return targetId;
        }
        throw new ForbiddenException("You are not allowed to do this");
    }

    private Slot findSlot(Long id) {
        return slots.findLocked(id)
                .orElseThrow(() -> new NoSuchElementException("Slot not found: " + id));
    }

    private Appointment findBooked(Long id) {
        Appointment a = appointments.findLocked(id)
                .orElseThrow(() -> new NoSuchElementException("Appointment not found: " + id));
        if (a.getStatus() != AppointmentStatus.BOOKED) {
            throw new IllegalStateException("Appointment is already " + a.getStatus());
        }
        return a;
    }
}