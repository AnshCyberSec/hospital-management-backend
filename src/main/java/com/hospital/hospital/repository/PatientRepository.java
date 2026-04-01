package com.hospital.hospital.repository;

import com.hospital.hospital.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient,Long> {
    //Fetch only active patient by id
    Optional<Patient> findByIdAndActiveTrue(Long id);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    Optional<Patient> findByUserId(Long userId);

}
