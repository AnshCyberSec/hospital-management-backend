package com.hospital.hospital.service.impl;

import com.hospital.hospital.common.enums.AppointmentStatus;
import com.hospital.hospital.dto.response.reports.DailyAppointmentReportDto;
import com.hospital.hospital.dto.response.reports.DoctorPerformanceDto;
import com.hospital.hospital.dto.response.reports.GenderDistributionDto;
import com.hospital.hospital.dto.response.reports.MonthlyAppointmentReportDto;
import com.hospital.hospital.model.Appointment;
import com.hospital.hospital.model.Doctor;
import com.hospital.hospital.model.Patient;
import com.hospital.hospital.repository.AppointmentRepository;
import com.hospital.hospital.repository.DoctorRepository;
import com.hospital.hospital.repository.PatientRepository;
import com.hospital.hospital.service.ReportsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportsServiceImpl implements ReportsService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    @Override
    public DailyAppointmentReportDto getDailyReport(LocalDate date) {
        List<Appointment> appointments = appointmentRepository.findAll().stream()
                .filter(a -> a.getAppointmentDate().equals(date))
                .collect(Collectors.toList());

        long total = appointments.size();
        long booked = appointments.stream().filter(a -> a.getStatus() == AppointmentStatus.BOOKED).count();
        long completed = appointments.stream().filter(a -> a.getStatus() == AppointmentStatus.COMPLETED).count();
        long cancelled = appointments.stream().filter(a -> a.getStatus() == AppointmentStatus.CANCELLED).count();

        List<DailyAppointmentReportDto.AppointmentDetailDto> details = appointments.stream()
                .map(a -> DailyAppointmentReportDto.AppointmentDetailDto.builder()
                        .id(a.getId())
                        .patientName(a.getPatient().getName())
                        .doctorName(a.getDoctor().getName())
                        .appointmentTime(a.getAppointmentTime().toString())
                        .status(a.getStatus().name())
                        .build())
                .collect(Collectors.toList());

        return DailyAppointmentReportDto.builder()
                .date(date)
                .totalAppointments(total)
                .booked(booked)
                .completed(completed)
                .cancelled(cancelled)
                .appointments(details)
                .build();
    }

    @Override
    public MonthlyAppointmentReportDto getMonthlyReport(YearMonth month) {
        LocalDate startDate = month.atDay(1);
        LocalDate endDate = month.atEndOfMonth();

        List<Appointment> appointments = appointmentRepository.findAll().stream()
                .filter(a -> !a.getAppointmentDate().isBefore(startDate) && !a.getAppointmentDate().isAfter(endDate))
                .collect(Collectors.toList());

        long total = appointments.size();
        long booked = appointments.stream().filter(a -> a.getStatus() == AppointmentStatus.BOOKED).count();
        long completed = appointments.stream().filter(a -> a.getStatus() == AppointmentStatus.COMPLETED).count();
        long cancelled = appointments.stream().filter(a -> a.getStatus() == AppointmentStatus.CANCELLED).count();

        // Daily summary for the month
        List<MonthlyAppointmentReportDto.DailySummaryDto> dailySummary = appointments.stream()
                .collect(Collectors.groupingBy(a -> a.getAppointmentDate().getDayOfMonth(), Collectors.counting()))
                .entrySet().stream()
                .map(entry -> MonthlyAppointmentReportDto.DailySummaryDto.builder()
                        .day(entry.getKey())
                        .count(entry.getValue())
                        .build())
                .sorted((d1, d2) -> d1.getDay().compareTo(d2.getDay()))
                .collect(Collectors.toList());

        return MonthlyAppointmentReportDto.builder()
                .month(month)
                .totalAppointments(total)
                .booked(booked)
                .completed(completed)
                .cancelled(cancelled)
                .dailySummary(dailySummary)
                .build();
    }

    @Override
    public GenderDistributionDto getGenderDistribution() {
        List<Patient> patients = patientRepository.findAll();

        long male = patients.stream().filter(p -> "Male".equalsIgnoreCase(p.getGender())).count();
        long female = patients.stream().filter(p -> "Female".equalsIgnoreCase(p.getGender())).count();
        long other = patients.stream().filter(p -> !"Male".equalsIgnoreCase(p.getGender()) && !"Female".equalsIgnoreCase(p.getGender())).count();

        return GenderDistributionDto.builder()
                .male(male)
                .female(female)
                .other(other)
                .total((long) patients.size())
                .build();
    }

    @Override
    public List<DoctorPerformanceDto> getDoctorPerformance() {
        List<Doctor> doctors = doctorRepository.findAll();
        List<Appointment> allAppointments = appointmentRepository.findAll();

        return doctors.stream()
                .map(doctor -> {
                    List<Appointment> doctorAppointments = allAppointments.stream()
                            .filter(a -> a.getDoctor().getId() == doctor.getId())
                            .collect(Collectors.toList());

                    long total = doctorAppointments.size();
                    long completed = doctorAppointments.stream()
                            .filter(a -> a.getStatus() == AppointmentStatus.COMPLETED)
                            .count();
                    long cancelled = doctorAppointments.stream()
                            .filter(a -> a.getStatus() == AppointmentStatus.CANCELLED)
                            .count();

                    double completionRate = total > 0 ? (completed * 100.0 / total) : 0.0;

                    return DoctorPerformanceDto.builder()
                            .doctorId(doctor.getId())
                            .doctorName(doctor.getName())
                            .specialization(doctor.getSpecialization())
                            .totalAppointments(total)
                            .completedAppointments(completed)
                            .cancelledAppointments(cancelled)
                            .completionRate(Math.round(completionRate * 10) / 10.0)
                            .build();
                })
                .collect(Collectors.toList());
    }
}