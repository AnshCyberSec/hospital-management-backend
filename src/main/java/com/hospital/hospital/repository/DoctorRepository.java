package com.hospital.hospital.repository;

import com.hospital.hospital.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

import javax.swing.text.html.Option;
import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor,Long> {
    Optional<Doctor> findByIdAndActiveTrue(Long id);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);
    Optional<Doctor> findByUserId(Long userId);

}
