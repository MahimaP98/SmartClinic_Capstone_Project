package com.smartclinic.medicalrecordservice.service;

import com.smartclinic.medicalrecordservice.client.AppointmentClient;
import com.smartclinic.medicalrecordservice.client.NotificationClient;
import com.smartclinic.medicalrecordservice.dto.PrescriptionResponse;
import com.smartclinic.medicalrecordservice.dto.VisitRequest;
import com.smartclinic.medicalrecordservice.model.Visit;
import com.smartclinic.medicalrecordservice.repository.VisitRepository;
import org.slf4j.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class VisitService {

    private static final Logger log = LoggerFactory.getLogger(VisitService.class);

    private final VisitRepository visits;
    private final AppointmentClient appointments;
    private final NotificationClient notifications;

    public VisitService(VisitRepository visits, AppointmentClient appointments,
                        NotificationClient notifications) {
        this.visits = visits;
        this.appointments = appointments;
        this.notifications = notifications;
    }

    public Visit add(String doctorId, String role, VisitRequest req) {
        appointments.history(doctorId, role, req.patientId());
        Visit visit = visits.save(new Visit(null, req.patientId(), doctorId, LocalDate.now(),
                req.diagnosis(), req.symptoms(), req.testResults(),
                req.medicines(), req.followUpDate()));
        remind(visit);
        return visit;
    }

    public List<Visit> history(String doctorId, String role, String patientId) {
        appointments.history(doctorId, role, patientId);
        return visits.findByPatientId(patientId);
    }

    public List<PrescriptionResponse> prescriptions(String patientId) {
        return visits.findByPatientId(patientId).stream()
                .map(PrescriptionResponse::from).toList();
    }

    private void remind(Visit v) {
        if (v.followUpDate() == null) return;
        try {
            notifications.send(new NotificationClient.Message(v.patientId(), "FOLLOW_UP",
                    "Follow-up due on " + v.followUpDate(),
                    v.followUpDate().minusDays(1).atTime(9, 0), "VIS" + v.id()));
        } catch (Exception e) {
            log.warn("Reminder not sent for visit {}", v.id());
        }
    }

}
