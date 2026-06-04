package com.trafficeye.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.trafficeye.model.Violation;
import com.trafficeye.model.Vehicle;
import com.trafficeye.repository.ViolationRepository;
import com.trafficeye.repository.VehicleRepository;
import com.trafficeye.service.FileStorageService;
import java.time.LocalDateTime;
import java.io.IOException;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/violations")
public class ViolationController {
    @Autowired
    ViolationRepository violationRepository;

    @Autowired
    VehicleRepository vehicleRepository;

    @Autowired
    FileStorageService fileStorageService;

    @PostMapping
    @PreAuthorize("hasRole('OFFICER') or hasRole('ADMIN')")
    public ResponseEntity<?> addViolation(@RequestBody Violation violation) {

        if (violation.getVehicle() != null) {
            String plate = violation.getVehicle().getLicensePlate();
            Vehicle v = vehicleRepository.findByLicensePlate(plate)
                    .orElseGet(() -> vehicleRepository.save(violation.getVehicle()));
            violation.setVehicle(v);
        }

        violation.setTimestamp(LocalDateTime.now());
        violation.setStatus("PENDING");
        Violation saved = violationRepository.save(violation);
        return ResponseEntity.ok(saved);
    }

    @PostMapping("/auto")
    public ResponseEntity<?> addAutoViolation(@RequestBody Violation violation) {

        if (violation.getVehicle() != null) {
            String plate = violation.getVehicle().getLicensePlate();
            Vehicle v = vehicleRepository.findByLicensePlate(plate)
                    .orElseGet(() -> vehicleRepository.save(violation.getVehicle()));
            violation.setVehicle(v);
        }

        violation.setTimestamp(LocalDateTime.now());
        violation.setStatus("PENDING");
        Violation saved = violationRepository.save(violation);
        return ResponseEntity.ok(saved);
    }

    @PostMapping("/{id}/evidence")
    @PreAuthorize("hasRole('OFFICER') or hasRole('ADMIN')")
    public ResponseEntity<?> uploadEvidence(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        return violationRepository.findById(id).map(violation -> {
            try {
                String path = fileStorageService.saveFile(file);
                violation.setEvidenceUrl(path);
                violationRepository.save(violation);
                return ResponseEntity.ok("Evidence uploaded successfully: " + path);
            } catch (IOException e) {
                return ResponseEntity.internalServerError().body("Could not upload file: " + e.getMessage());
            }
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public Iterable<Violation> getAllViolations() {
        return violationRepository.findAll();
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('OFFICER') or hasRole('ADMIN')")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        return violationRepository.findById(id).map(violation -> {
            violation.setStatus(payload.get("status"));
            violationRepository.save(violation);
            return ResponseEntity.ok(violation);
        }).orElse(ResponseEntity.notFound().build());
    }
}
