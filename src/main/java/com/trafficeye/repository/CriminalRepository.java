package com.trafficeye.repository;

import com.trafficeye.model.Criminal;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CriminalRepository extends JpaRepository<Criminal, Long> {
    List<Criminal> findByNameContainingIgnoreCase(String name);

    List<Criminal> findByDriverLicenseId(String driverLicenseId);
}
