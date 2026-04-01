package com.hospital.hospital.controller;

import com.hospital.hospital.dto.request.patient.PatientBookAppointmentRequestDto;
import com.hospital.hospital.dto.response.appointment.AppointmentResponseDto;
import com.hospital.hospital.dto.response.patient.PatientAppointmentResponseDto;
import com.hospital.hospital.service.PatientAppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/patient")
@RequiredArgsConstructor
public class PatientAppointmentController {
    private final PatientAppointmentService patientAppointmentService;

    @GetMapping("/appointments/{patientId}")
    public ResponseEntity<List<PatientAppointmentResponseDto>> getPatientAppointments(
            @PathVariable Long patientId) {
        List<PatientAppointmentResponseDto> appointments = patientAppointmentService.getPatientAppointments(patientId);
        return ResponseEntity.ok(appointments);
    }

    @PostMapping("/appointments/book")
    public ResponseEntity<AppointmentResponseDto> bookAppointment(
            @Valid @RequestBody PatientBookAppointmentRequestDto requestDto) {
        AppointmentResponseDto response = patientAppointmentService.bookAppointment(requestDto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }


    @PutMapping("/appointments/{appointmentId}/cancel")
    public ResponseEntity<AppointmentResponseDto> cancelAppointment(
            @PathVariable Long appointmentId,
            @RequestParam Long patientId) {
        AppointmentResponseDto response = patientAppointmentService.cancelAppointment(appointmentId, patientId);
        return ResponseEntity.ok(response);
    }
}
