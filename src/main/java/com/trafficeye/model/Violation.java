package com.trafficeye.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "violations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Violation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String type; // e.g. "Speeding", "Red Light"

    private String description;

    @Column(nullable = false)
    private String location;

    private LocalDateTime timestamp;

    private String evidenceUrl; // Path to image/video

    private Double fineAmount;

    private String cameraId;

    private String status; // PENDING, PAID, DISPUTED

    @ManyToOne
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne
    @JoinColumn(name = "officer_id")
    private Officer officer;
}
