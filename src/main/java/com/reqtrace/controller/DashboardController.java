package com.reqtrace.controller;

import com.reqtrace.dto.CoverageSummaryDTO;
import com.reqtrace.service.CoverageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final CoverageService coverageService;

    public DashboardController(CoverageService coverageService) {
        this.coverageService = coverageService;
    }

    @GetMapping("/summary")
    public ResponseEntity<CoverageSummaryDTO> getSummary(@RequestParam(required = false) Long projectId) {
        return ResponseEntity.ok(coverageService.getDashboardSummary(projectId));
    }
}
