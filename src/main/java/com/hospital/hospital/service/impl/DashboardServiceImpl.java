package com.hospital.hospital.service.impl;

import com.hospital.hospital.common.enums.AppointmentStatus;
import com.hospital.hospital.dto.response.dashboard.AdminDashboardStatsDto;
import com.hospital.hospital.dto.response.dashboard.DoctorDashboardStatsDto;
import com.hospital.hospital.dto.response.dashboard.ReceptionistDashboardStatsDto;
import com.hospital.hospital.model.Appointment;
import com.hospital.hospital.model.Doctor;
import com.hospital.hospital.model.Patient;
import com.hospital.hospital.repository.AppointmentRepository;
import com.hospital.hospital.repository.DoctorRepository;
import com.hospital.hospital.repository.PatientRepository;
import com.hospital.hospital.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;

    @Override
    public AdminDashboardStatsDto getAdminDashboardStats() {
        // Doctors stats
        List<Doctor> allDoctors = doctorRepository.findAll();
        Long totalDoctors = (long) allDoctors.size();
        Long activeDoctors = allDoctors.stream().filter(Doctor::getActive).count();

        // Patients stats
        List<Patient> allPatients = patientRepository.findAll();
        Long totalPatients = (long) allPatients.size();
        Long activePatients = allPatients.stream().filter(Patient::getActive).count();

        // Appointments stats
        List<Appointment> allAppointments = appointmentRepository.findAll();
        Long totalAppointments = (long) allAppointments.size();

        LocalDate today = LocalDate.now();
        Long todayAppointments = allAppointments.stream()
                .filter(a -> a.getAppointmentDate().equals(today))
                .count();

        Long completedAppointments = allAppointments.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.COMPLETED)
                .count();

        Long pendingAppointments = allAppointments.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.BOOKED)
                .count();

        Long cancelledAppointments = allAppointments.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.CANCELLED)
                .count();

        // Average experience
        Double avgExperience = allDoctors.stream()
                .mapToInt(Doctor::getExperienceYears)
                .average()
                .orElse(0.0);

        return AdminDashboardStatsDto.builder()
                .totalDoctors(totalDoctors)
                .activeDoctors(activeDoctors)
                .totalPatients(totalPatients)
                .activePatients(activePatients)
                .totalAppointments(totalAppointments)
                .todayAppointments(todayAppointments)
                .completedAppointments(completedAppointments)
                .pendingAppointments(pendingAppointments)
                .cancelledAppointments(cancelledAppointments)
                .averageExperience(Math.round(avgExperience * 10) / 10.0)
                .build();
    }

    @Override
    public DoctorDashboardStatsDto getDoctorDashboardStats(Long doctorId) {
        // Get all appointments for this doctor
        List<Appointment> doctorAppointments = appointmentRepository.findAll().stream()
                .filter(a -> a.getDoctor().getId() == doctorId && a.getActive())
                .toList();

        // Total unique patients
        Long totalPatients = doctorAppointments.stream()
                .map(a -> a.getPatient().getId())
                .distinct()
                .count();

        LocalDate today = LocalDate.now();

        // Today's appointments
        Long todayAppointments = doctorAppointments.stream()
                .filter(a -> a.getAppointmentDate().equals(today))
                .count();

        // Completed today
        Long completedToday = doctorAppointments.stream()
                .filter(a -> a.getAppointmentDate().equals(today) && a.getStatus() == AppointmentStatus.COMPLETED)
                .count();

        // Upcoming appointments
        Long upcomingAppointments = doctorAppointments.stream()
                .filter(a -> a.getAppointmentDate().isAfter(today) && a.getStatus() == AppointmentStatus.BOOKED)
                .count();

        // Pending appointments
        Long pendingAppointments = doctorAppointments.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.BOOKED)
                .count();

        return DoctorDashboardStatsDto.builder()
                .totalPatients(totalPatients)
                .todayAppointments(todayAppointments)
                .completedToday(completedToday)
                .upcomingAppointments(upcomingAppointments)
                .pendingAppointments(pendingAppointments)
                .build();
    }

    @Override
    public ReceptionistDashboardStatsDto getReceptionistDashboardStats() {
        // Patients stats
        List<Patient> allPatients = patientRepository.findAll();
        Long totalPatients = (long) allPatients.size();

        // New registrations today
        LocalDate today = LocalDate.now();
        Long newRegistrations = allPatients.stream()
                .filter(p -> p.getRegistrationDate() != null && p.getRegistrationDate().equals(today))
                .count();

        // Appointments stats
        List<Appointment> allAppointments = appointmentRepository.findAll();
        Long todayAppointments = allAppointments.stream()
                .filter(a -> a.getAppointmentDate().equals(today))
                .count();

        // Checked in (BOOKED appointments for today)
        Long checkedIn = allAppointments.stream()
                .filter(a -> a.getAppointmentDate().equals(today) && a.getStatus() == AppointmentStatus.BOOKED)
                .count();

        // Waiting (same as checked in for now)
        Long waiting = checkedIn;

        // Completed today
        Long completedToday = allAppointments.stream()
                .filter(a -> a.getAppointmentDate().equals(today) && a.getStatus() == AppointmentStatus.COMPLETED)
                .count();

        return ReceptionistDashboardStatsDto.builder()
                .todayAppointments(todayAppointments)
                .checkedIn(checkedIn)
                .waiting(waiting)
                .newRegistrations(newRegistrations)
                .totalPatients(totalPatients)
                .build();
    }
}