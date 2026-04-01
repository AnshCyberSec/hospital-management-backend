package com.hospital.hospital.controller;

import com.hospital.hospital.dto.response.doctor.DoctorAvailableSlotDto;
import com.hospital.hospital.service.DoctorAvailabilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
public class DoctorAvailabilityController {

    private final DoctorAvailabilityService doctorAvailabilityService;

    /**
     * Get available slots for a doctor on a specific date
     * GET /api/doctors/{doctorId}/available-slots?date=2026-04-01
     */
    @GetMapping("/{doctorId}/available-slots")
    public ResponseEntity<DoctorAvailableSlotDto> getAvailableSlots(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        DoctorAvailableSlotDto slots = doctorAvailabilityService.getAvailableSlots(doctorId, date);
        return ResponseEntity.ok(slots);
    }
}