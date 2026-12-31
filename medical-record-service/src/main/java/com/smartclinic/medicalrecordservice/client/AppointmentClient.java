package com.smartclinic.medicalrecordservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

@FeignClient(name = "appointment-service", url = "${appointment.url}")
public interface AppointmentClient {
    // returns 403 if this is not the doctor's patient
    @GetMapping("/api/appointments/patient/{patientId}")
    List<Object> history(@RequestHeader("User-Id") String doctorId,
                         @RequestHeader("User-Role") String role,
                         @PathVariable("patientId") String patientId);

}
