package com.trafficeye.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "vehicles")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Vehicle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String licensePlate; // Registration Number

    private String vehicleType; // Car / Bike / Truck / Auto
    private String ownerName;
    private String ownerContact;
    private String address;
    private String color;
    private String model;
    private String manufacturer;

    private java.time.LocalDate registrationDate;
    private String status; // Normal / Blacklisted / Stolen
    private String imageUrl;
}
