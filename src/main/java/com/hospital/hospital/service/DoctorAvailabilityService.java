package com.hospital.hospital.service;

import com.hospital.hospital.dto.response.doctor.DoctorAvailableSlotDto;

import java.time.LocalDate;

public interface DoctorAvailabilityService {
    DoctorAvailableSlotDto getAvailableSlots(Long doctorId, LocalDate date);
}
