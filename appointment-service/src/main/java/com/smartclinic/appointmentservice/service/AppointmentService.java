package com.smartclinic.appointmentservice.service;

import com.smartclinic.appointmentservice.client.AuthClient;
import com.smartclinic.appointmentservice.dto.AppointmentResponse;
import com.smartclinic.appointmentservice.dto.DailyReport;
import com.smartclinic.appointmentservice.dto.ReportRow;
import com.smartclinic.appointmentservice.exception.ForbiddenException;
import com.smartclinic.appointmentservice.model.Appointment;
import com.smartclinic.appointmentservice.model.DoctorSlot;
import com.smartclinic.appointmentservice.model.Status;
import com.smartclinic.appointmentservice.repository.AppointmentRepository;
import com.smartclinic.appointmentservice.repository.SlotRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
@Transactional
public class AppointmentService {
    private final AppointmentRepository appointments;
    private final SlotRepository slots;
    private final AuthClient auth;

    public AppointmentService(AppointmentRepository appointments, SlotRepository slots,AuthClient auth) {
        this.appointments = appointments;
        this.slots = slots;
        this.auth = auth;
    }

    public AppointmentResponse book(String userId, String role, Long slotId) {
        require(role, "PATIENT");
        Appointment a = new Appointment(userId, take(slotId));
        return AppointmentResponse.from(appointments.save(a));
    }

    public AppointmentResponse cancel(String userId, String role, Long id) {
        Appointment a = ownBooked(userId, role, id);
        a.getSlot().setBooked(false);
        a.setStatus(Status.CANCELLED);
        return AppointmentResponse.from(a);
    }

    public AppointmentResponse reschedule(String userId, String role, Long id, Long slotId) {
        Appointment a = ownBooked(userId, role, id);
        DoctorSlot next = take(slotId);
        a.getSlot().setBooked(false);
        a.setSlot(next);
        return AppointmentResponse.from(a);
    }

    public AppointmentResponse close(String userId, String role, Long id, Status status) {
        require(role, "DOCTOR");
        Appointment a = find(id);
        if (!a.getSlot().getDoctorId().equals(userId)) throw new ForbiddenException("Not your appointment");
        if (a.getStatus() != Status.BOOKED || !a.getSlot().isPast()) {
            throw new IllegalStateException("Appointment cannot be closed yet");
        }
        if (status != Status.COMPLETED && status != Status.MISSED) {
            throw new IllegalArgumentException("Use COMPLETED or MISSED");
        }
        a.setStatus(status);
        return AppointmentResponse.from(a);
    }

    public List<AppointmentResponse> mine(String userId, String role) {
        require(role, "PATIENT");
        return map(appointments.findByPatientId(userId));
    }

    public List<AppointmentResponse> schedule(String userId, String role, LocalDate date) {
        require(role, "DOCTOR");
        return map(appointments.findBySlotDoctorIdAndSlotDate(userId, date));
    }

    // used by insights-service: only the patient's own doctor
    public List<AppointmentResponse> history(String userId, String role, String patientId) {
        require(role, "DOCTOR");
        if (!appointments.existsByPatientIdAndSlotDoctorId(patientId, userId)) {
            throw new ForbiddenException("Not your patient");
        }
        return map(appointments.findByPatientId(patientId));
    }

    public DailyReport report(String role, LocalDate date) {
        require(role, "STAFF");
        Map<String, String> names = new HashMap<>();
        List<ReportRow> rows = map(appointments.findBySlotDate(date)).stream()
                .map(a -> new ReportRow(a.id(),
                        a.patientId(), names.computeIfAbsent(a.patientId(), this::name),
                        a.doctorId(), names.computeIfAbsent(a.doctorId(), this::name),
                        a.startTime(), a.status()))
                .toList();
        return new DailyReport(date, rows.stream().collect(
                Collectors.groupingBy(ReportRow::status, Collectors.counting())), rows);
    }

    private DoctorSlot take(Long slotId) {
        DoctorSlot slot = slots.lockById(slotId)
                .orElseThrow(() -> new NoSuchElementException("Slot not found"));
        if (slot.isBooked() || slot.isPast()) throw new IllegalStateException("Slot not available");
        slot.setBooked(true);
        return slot;
    }

    private Appointment find(Long id) {
        return appointments.lockById(id)
                .orElseThrow(() -> new NoSuchElementException("Appointment not found"));
    }

    private Appointment ownBooked(String userId, String role, Long id) {
        require(role, "PATIENT");
        Appointment a = find(id);
        if (!a.getPatientId().equals(userId)) throw new ForbiddenException("Not your appointment");
        if (a.getStatus() != Status.BOOKED) throw new IllegalStateException("Appointment is not active");
        return a;
    }

    private void require(String role, String expected) {
        if (!expected.equals(role)) throw new ForbiddenException("Only " + expected + " can do this");
    }

    private List<AppointmentResponse> map(List<Appointment> list) {
        return list.stream().map(AppointmentResponse::from).toList();
    }

    private String name(String userCode) {
        try {
            return auth.user(userCode).get("name");
        } catch (Exception e) {
            return "Unknown";
        }
    }
}
