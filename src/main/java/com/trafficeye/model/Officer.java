package com.trafficeye.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "officers")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Officer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String badgeNumber; // Used as username

    @Column(nullable = false)
    private String name;

    private String rank;

    @Column(nullable = false)
    private String password;

    private String role; // ROLE_ADMIN or ROLE_OFFICER
}
