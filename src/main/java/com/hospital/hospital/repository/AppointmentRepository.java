package com.hospital.hospital.repository;

import com.hospital.hospital.model.Appointment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment,Long> {
    //Fetch active appointment by id
    Optional<Appointment> findByIdAndActiveTrue(Long id);

    boolean existsByDoctor_IdAndAppointmentDateAndAppointmentTimeAndActiveTrue(Long doctor_id, LocalDate appointmentDate, LocalTime appointmentTime);

    Page<Appointment> findByDoctor_IdAndActiveTrue(Long doctorId, Pageable pageable);

    Page<Appointment> findByPatient_IdAndActiveTrue(Long patientId,Pageable pageable);
}
