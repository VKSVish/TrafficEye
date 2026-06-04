package com.trafficeye.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "crimes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Crime {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String vehicleNumber;

    @Column(nullable = false)
    private String crimeType; // Theft, Hit & Run, Illegal Parking, Smuggling

    private String description;

    @Column(nullable = false)
    private String location;

    private LocalDateTime dateTime;

    private String capturedBy; // Camera ID / Traffic Camera

    private String evidenceUrl; // Path to image/video

    private String status; // Pending / Investigating / Resolved
}
