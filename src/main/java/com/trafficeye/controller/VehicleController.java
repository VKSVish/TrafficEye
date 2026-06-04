package com.trafficeye.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.trafficeye.model.Vehicle;
import com.trafficeye.repository.VehicleRepository;
import java.io.IOException;
import java.nio.file.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/vehicles")
public class VehicleController {

    @Autowired
    VehicleRepository vehicleRepository;

    private final String UPLOAD_DIR = "uploads/";

    @GetMapping
    public java.util.List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<Vehicle> addVehicle(
            @RequestParam("licensePlate") String licensePlate,
            @RequestParam("vehicleType") String vehicleType,
            @RequestParam("ownerName") String ownerName,
            @RequestParam("ownerContact") String ownerContact,
            @RequestParam("address") String address,
            @RequestParam("manufacturer") String manufacturer,
            @RequestParam("model") String model,
            @RequestParam("color") String color,
            @RequestParam("registrationDate") String registrationDate,
            @RequestParam("status") String status,
            @RequestParam(value = "image", required = false) MultipartFile image) throws IOException {

        Vehicle vehicle = new Vehicle();
        vehicle.setLicensePlate(licensePlate);
        vehicle.setVehicleType(vehicleType);
        vehicle.setOwnerName(ownerName);
        vehicle.setOwnerContact(ownerContact);
        vehicle.setAddress(address);
        vehicle.setManufacturer(manufacturer);
        vehicle.setModel(model);
        vehicle.setColor(color);
        vehicle.setRegistrationDate(java.time.LocalDate.parse(registrationDate));
        vehicle.setStatus(status);

        if (image != null && !image.isEmpty()) {
            String fileName = System.currentTimeMillis() + "_" + image.getOriginalFilename();
            Path path = Paths.get(UPLOAD_DIR + fileName);
            Files.createDirectories(path.getParent());
            Files.write(path, image.getBytes());
            vehicle.setImageUrl("/uploads/" + fileName);
        }

        return ResponseEntity.ok(vehicleRepository.save(vehicle));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteVehicle(@PathVariable Long id) {
        if (!vehicleRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        vehicleRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{licensePlate}")
    public ResponseEntity<?> getVehicleByLicensePlate(@PathVariable String licensePlate) {
        return vehicleRepository.findByLicensePlate(licensePlate)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
