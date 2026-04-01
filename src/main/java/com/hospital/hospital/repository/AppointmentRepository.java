package com.hospital.hospital.repository;

import com.hospital.hospital.model.Appointment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    Optional<Appointment> findByIdAndActiveTrue(Long id);

    boolean existsByDoctor_IdAndAppointmentDateAndAppointmentTimeAndActiveTrue(
            Long doctor_id, LocalDate appointmentDate, LocalTime appointmentTime);

    Page<Appointment> findByDoctor_IdAndActiveTrue(Long doctorId, Pageable pageable);

    Page<Appointment> findByPatient_IdAndActiveTrue(Long patientId, Pageable pageable);

    // NEW: Get booked slots for a doctor on a specific date (excluding cancelled)
    @Query("SELECT a.appointmentTime FROM Appointment a WHERE a.doctor.id = :doctorId " +
            "AND a.appointmentDate = :date AND a.active = true " +
            "AND a.status != 'CANCELLED'")
    List<LocalTime> findBookedSlotsByDoctorAndDate(
            @Param("doctorId") Long doctorId,
            @Param("date") LocalDate date);
}