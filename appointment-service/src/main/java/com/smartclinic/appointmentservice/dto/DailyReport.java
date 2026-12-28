package com.smartclinic.appointmentservice.dto;

import com.smartclinic.appointmentservice.model.Status;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record DailyReport(LocalDate date, Map<Status, Long> counts,
                          List<ReportRow> appointments) {
}
