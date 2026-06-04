package com.trafficeye.repository;

import com.trafficeye.model.Crime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface CrimeRepository extends JpaRepository<Crime, Long> {
    @Query("SELECT c.location, COUNT(c) FROM Crime c GROUP BY c.location ORDER BY COUNT(c) DESC")
    List<Object[]> findHotspots(Pageable pageable);
}
