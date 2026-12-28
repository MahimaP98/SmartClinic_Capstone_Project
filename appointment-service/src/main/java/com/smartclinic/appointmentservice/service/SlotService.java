package com.smartclinic.appointmentservice.service;

import com.smartclinic.appointmentservice.dto.SlotRequest;
import com.smartclinic.appointmentservice.dto.SlotResponse;
import com.smartclinic.appointmentservice.exception.ForbiddenException;
import com.smartclinic.appointmentservice.model.DoctorSlot;
import com.smartclinic.appointmentservice.repository.SlotRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class SlotService {

    private final SlotRepository slots;

    public SlotService(SlotRepository slots) {
        this.slots = slots;
    }

    public SlotResponse add(String userId, String role, SlotRequest req) {
        if (!"DOCTOR".equals(role))
            throw new ForbiddenException("Only doctors can add slots");

        DoctorSlot slot = new DoctorSlot(userId, req.date(), req.startTime());

        if (slot.isPast())
            throw new IllegalArgumentException("Slot is in the past");
        return SlotResponse.from(slots.save(slot));
    }

    public List<SlotResponse> free(String doctorId, LocalDate date) {
        return slots.findByDoctorIdAndDate(doctorId, date)
                .stream().filter(s -> !s.isPast()).map(SlotResponse::from).toList();
    }
}
