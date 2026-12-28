package com.smartclinic.appointmentservice.model;

import jakarta.persistence.*;
import java.time.*;

@Entity
@Table(name = "doctor_slots",
        uniqueConstraints = @UniqueConstraint(columnNames = {"doctorId", "date", "startTime"}))
public class DoctorSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String doctorId;
    private LocalDate date;
    private LocalTime startTime;
    private boolean booked;

    public DoctorSlot() { }

    public DoctorSlot(String doctorId, LocalDate date, LocalTime startTime) {
        this.doctorId = doctorId;
        this.date = date;
        this.startTime = startTime;
    }

    public boolean isPast() { return LocalDateTime.of(date, startTime).isBefore(LocalDateTime.now()); }

    public Long getId() {
        return id;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public boolean isBooked() {
        return booked;
    }

    public void setBooked(boolean booked) {
        this.booked = booked;
    }
}
