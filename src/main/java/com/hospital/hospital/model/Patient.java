package com.hospital.hospital.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "patients",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "email"),
                @UniqueConstraint(columnNames = "phone")
        }
)
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Patient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false,length = 100)
    private String name;

    @Column(nullable = false)
    private Integer age;

    @Column(nullable = false,length = 10)
    private String gender;

    @Column(nullable = false,length = 15)
    private String phone;

    @Column(nullable = false,length = 150)
    private String email;

    @Column(length = 255)
    private String address;

    @Column(nullable = false)
    private Boolean active;
}
