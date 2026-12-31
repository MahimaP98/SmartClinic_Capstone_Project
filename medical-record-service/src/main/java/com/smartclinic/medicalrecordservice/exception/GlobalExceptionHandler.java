package com.smartclinic.medicalrecordservice.exception;

import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Map<String, String>> feign(FeignException e) {
        boolean denied = e.status() == 403;
        return ResponseEntity.status(denied ? HttpStatus.FORBIDDEN : HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("error", denied ? "Not your patient" : "Appointment service unavailable"));
    }
}
