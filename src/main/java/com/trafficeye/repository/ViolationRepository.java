package com.trafficeye.repository;

import com.trafficeye.model.Violation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ViolationRepository extends JpaRepository<Violation, Long> {
    List<Violation> findByVehicleId(Long vehicleId);

    List<Violation> findByOfficerId(Long officerId);
}
