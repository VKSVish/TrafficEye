package com.trafficeye.service;

import com.trafficeye.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;
import java.time.LocalDateTime;

@Service
public class ReportService {
    @Autowired
    ViolationRepository violationRepository;
    @Autowired
    CriminalRepository criminalRepository;

    public Map<String, Object> getDailyReport() {
        Map<String, Object> report = new HashMap<>();
        long violationCount = violationRepository.count();
        long criminalCount = criminalRepository.count();
        report.put("totalViolations", violationCount);
        report.put("totalCriminals", criminalCount);
        report.put("date", LocalDateTime.now());
        return report;
    }
}
