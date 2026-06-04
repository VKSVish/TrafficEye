package com.trafficeye.repository;

import com.trafficeye.model.Violation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface ViolationRepository extends JpaRepository<Violation, Long> {
    List<Violation> findByVehicleId(Long vehicleId);

    List<Violation> findByOfficerId(Long officerId);

    @Query("SELECT v.vehicle.licensePlate, COUNT(v) FROM Violation v GROUP BY v.vehicle.licensePlate ORDER BY COUNT(v) DESC")
    List<Object[]> findTopOffenders(Pageable pageable);

    @Query("SELECT v.location, COUNT(v) FROM Violation v GROUP BY v.location ORDER BY COUNT(v) DESC")
    List<Object[]> findHotspots(Pageable pageable);

    @Query(value = "SELECT EXTRACT(HOUR FROM timestamp) as hour, COUNT(*) as count FROM violations GROUP BY EXTRACT(HOUR FROM timestamp) ORDER BY count DESC", nativeQuery = true)
    List<Object[]> findViolationsByHour();
}
