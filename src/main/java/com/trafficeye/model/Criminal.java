package com.trafficeye.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "criminals")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Criminal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String alias;
    private String dob;
    private String gender;
    private String address;
    private String status; // e.g. WANTED, ARRESTED

    private String driverLicenseId;

    @Column(columnDefinition = "TEXT")
    private String crimeHistory;
}
