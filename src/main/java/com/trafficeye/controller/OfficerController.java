package com.trafficeye.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.trafficeye.model.Officer;
import com.trafficeye.repository.OfficerRepository;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/officers")
public class OfficerController {

    @Autowired
    OfficerRepository officerRepository;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Officer> getAllOfficers() {
        return officerRepository.findAll();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteOfficer(@PathVariable Long id) {
        if (!officerRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        officerRepository.deleteById(id);
        return ResponseEntity.ok("Officer deleted successfully");
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OFFICER')")
    public ResponseEntity<?> updateOfficer(@PathVariable Long id, @RequestBody Officer officerDetails) {
        return officerRepository.findById(id).map(officer -> {
            officer.setName(officerDetails.getName());
            officer.setRank(officerDetails.getRank());
            officerRepository.save(officer);
            return ResponseEntity.ok(officer);
        }).orElse(ResponseEntity.notFound().build());
    }
}
