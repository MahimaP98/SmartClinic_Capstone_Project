package com.smartclinic.appointmentservice.model;

import jakarta.persistence.*;

@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String patientId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private DoctorSlot slot;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Status status = Status.BOOKED;

    public Appointment() { }

    public Appointment(String patientId, DoctorSlot slot) {
        this.patientId = patientId;
        this.slot = slot;
    }

    public Long getId() {
        return id;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public DoctorSlot getSlot() {
        return slot;
    }

    public void setSlot(DoctorSlot slot) {
        this.slot = slot;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}
