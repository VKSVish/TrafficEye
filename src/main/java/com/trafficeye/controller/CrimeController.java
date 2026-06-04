package com.trafficeye.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.trafficeye.model.Crime;
import com.trafficeye.repository.CrimeRepository;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/crime")
public class CrimeController {

    @Autowired
    CrimeRepository crimeRepository;

    @PostMapping
    @PreAuthorize("hasRole('OFFICER') or hasRole('ADMIN')")
    public Crime addCrime(@RequestBody Crime crime) {
        return crimeRepository.save(crime);
    }

    @GetMapping
    public List<Crime> getAllCrimes() {
        return crimeRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Crime> getCrimeById(@PathVariable Long id) {
        return crimeRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('OFFICER') or hasRole('ADMIN')")
    public ResponseEntity<Crime> updateCrime(@PathVariable Long id, @RequestBody Crime details) {
        return crimeRepository.findById(id).map(crime -> {
            crime.setVehicleNumber(details.getVehicleNumber());
            crime.setCrimeType(details.getCrimeType());
            crime.setDescription(details.getDescription());
            crime.setLocation(details.getLocation());
            crime.setDateTime(details.getDateTime());
            crime.setCapturedBy(details.getCapturedBy());
            crime.setEvidenceUrl(details.getEvidenceUrl());
            crime.setStatus(details.getStatus());
            crimeRepository.save(crime);
            return ResponseEntity.ok(crime);
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('OFFICER') or hasRole('ADMIN')")
    public ResponseEntity<Crime> updateCrimeStatus(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        return crimeRepository.findById(id).map(crime -> {
            crime.setStatus(payload.get("status"));
            crimeRepository.save(crime);
            return ResponseEntity.ok(crime);
        }).orElse(ResponseEntity.notFound().build());
    }
}
