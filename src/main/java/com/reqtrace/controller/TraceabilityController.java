package com.reqtrace.controller;

import com.reqtrace.dto.TraceabilityRowDTO;
import com.reqtrace.service.CoverageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/traceability")
public class TraceabilityController {

    private final CoverageService coverageService;

    public TraceabilityController(CoverageService coverageService) {
        this.coverageService = coverageService;
    }

    @GetMapping
    public ResponseEntity<List<TraceabilityRowDTO>> getMatrix(@RequestParam(required = false) Long projectId) {
        return ResponseEntity.ok(coverageService.getTraceabilityMatrix(projectId));
    }
}
