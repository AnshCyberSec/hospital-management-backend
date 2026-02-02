package com.hospital.hospital.config.security;

import com.hospital.hospital.security.jwt.JwtAuthFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthFilter jwtAuthFilter) throws Exception {

        http
                // JWT = stateless
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                //Authorization rules

                .authorizeHttpRequests(auth -> auth

                        // Public auth APIs
                        .requestMatchers("/api/auth/**").permitAll()

                        // Example role-based rules
                        .requestMatchers("/api/doctors/**").hasAnyRole("ADMIN", "RECEPTIONIST")
                        .requestMatchers("/api/patients/**").hasAnyRole("ADMIN", "RECEPTIONIST")

                        // Appointments accessible to all authenticated roles
                        .requestMatchers("/api/appointments/**").authenticated()

                        // Everything else
                        .anyRequest().authenticated()
                )
                // JWT filter before username/password filter
                .addFilterBefore(
                        jwtAuthFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    // Needed for authentication
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config
    ) throws Exception {
        return config.getAuthenticationManager();
    }
}
