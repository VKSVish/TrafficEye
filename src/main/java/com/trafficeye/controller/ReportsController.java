package com.trafficeye.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.trafficeye.service.ReportService;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/reports")
public class ReportsController {
    @Autowired
    ReportService reportService;

    @GetMapping("/daily")
    public Map<String, Object> getDailyReport() {
        return reportService.getDailyReport();
    }
}
