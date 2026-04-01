package com.hospital.hospital.dto.response.auth;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class LoginResponseDto {
    private String token;
    private String username;
    private String role;
    private Long doctorId;    // NEW: for doctor login
    private Long patientId;   // NEW: for patient login
}