package com.trafficeye.repository;

import com.trafficeye.model.Officer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface OfficerRepository extends JpaRepository<Officer, Long> {
    Optional<Officer> findByBadgeNumber(String badgeNumber);

    Boolean existsByBadgeNumber(String badgeNumber);
}
