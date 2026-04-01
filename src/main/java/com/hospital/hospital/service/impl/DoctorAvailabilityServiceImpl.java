package com.hospital.hospital.service.impl;

import com.hospital.hospital.dto.response.doctor.DoctorAvailableSlotDto;
import com.hospital.hospital.exception.ResourceNotFoundException;
import com.hospital.hospital.model.Doctor;
import com.hospital.hospital.repository.AppointmentRepository;
import com.hospital.hospital.repository.DoctorRepository;
import com.hospital.hospital.service.DoctorAvailabilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DoctorAvailabilityServiceImpl implements DoctorAvailabilityService {

    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;

    // Default time slots (30 min intervals from 9 AM to 5 PM)
    private static final List<String> DEFAULT_SLOTS = List.of(
            "09:00", "09:30", "10:00", "10:30", "11:00", "11:30",
            "12:00", "12:30", "13:00", "13:30", "14:00", "14:30",
            "15:00", "15:30", "16:00", "16:30", "17:00"
    );

    @Override
    public DoctorAvailableSlotDto getAvailableSlots(Long doctorId, LocalDate date) {
        // Check if doctor exists
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + doctorId));

        // FIXED: Use repository method to get only booked slots for this doctor on this date
        // Instead of fetching all appointments, we'll use pagination to get only what we need
        List<LocalTime> bookedSlots = getBookedSlotsForDoctorOnDate(doctorId, date);

        // Convert booked times to string format for comparison
        List<String> bookedSlotStrings = bookedSlots.stream()
                .map(LocalTime::toString)
                .collect(Collectors.toList());

        // Filter available slots
        List<String> availableSlots = new ArrayList<>();
        for (String slot : DEFAULT_SLOTS) {
            if (!bookedSlotStrings.contains(slot)) {
                availableSlots.add(slot);
            }
        }

        return DoctorAvailableSlotDto.builder()
                .doctorId(doctor.getId())
                .doctorName(doctor.getName())
                .specialization(doctor.getSpecialization())
                .date(date.toString())
                .availableSlots(availableSlots)
                .build();
    }

    /**
     * Helper method to get booked slots efficiently
     * Uses repository method with filtering instead of fetching all
     */
    private List<LocalTime> getBookedSlotsForDoctorOnDate(Long doctorId, LocalDate date) {
        // Get appointments for this doctor on this date using repository
        // We'll use Pageable with small page size to avoid loading all
        org.springframework.data.domain.Pageable pageable =
                org.springframework.data.domain.PageRequest.of(0, 50);

        return appointmentRepository
                .findByDoctor_IdAndActiveTrue(doctorId, pageable)
                .getContent()
                .stream()
                .filter(a -> a.getAppointmentDate().equals(date)
                        && a.getStatus() != com.hospital.hospital.common.enums.AppointmentStatus.CANCELLED)
                .map(a -> a.getAppointmentTime())
                .collect(Collectors.toList());
    }
}