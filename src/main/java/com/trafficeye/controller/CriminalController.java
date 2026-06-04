package com.trafficeye.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.trafficeye.model.Criminal;
import com.trafficeye.repository.CriminalRepository;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/criminal")
public class CriminalController {

    @Autowired
    CriminalRepository criminalRepository;

    @PostMapping
    @PreAuthorize("hasRole('OFFICER') or hasRole('ADMIN')")
    public Criminal addCriminal(@RequestBody Criminal criminal) {
        return criminalRepository.save(criminal);
    }

    @GetMapping
    public List<Criminal> getAllCriminals() {
        return criminalRepository.findAll();
    }

    @GetMapping("/search")
    public List<Criminal> searchCriminals(@RequestParam(required = false) String name,
            @RequestParam(required = false) String license) {
        if (license != null && !license.isEmpty()) {
            return criminalRepository.findByDriverLicenseId(license);
        } else if (name != null && !name.isEmpty()) {
            return criminalRepository.findByNameContainingIgnoreCase(name);
        } else {
            return criminalRepository.findAll();
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('OFFICER') or hasRole('ADMIN')")
    public ResponseEntity<?> updateCriminal(@PathVariable Long id, @RequestBody Criminal details) {
        return criminalRepository.findById(id).map(criminal -> {
            criminal.setName(details.getName());
            criminal.setStatus(details.getStatus());
            criminal.setCrimeHistory(details.getCrimeHistory());
            criminal.setAddress(details.getAddress());
            criminalRepository.save(criminal);
            return ResponseEntity.ok(criminal);
        }).orElse(ResponseEntity.notFound().build());
    }
}
