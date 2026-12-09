package com.reqtrace.controller;

import com.reqtrace.model.AuditLog;
import com.reqtrace.service.AuditService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping
    public ResponseEntity<List<AuditLog>> getAuditLogs(@RequestParam(required = false) String entityType) {
        return ResponseEntity.ok(auditService.findAll(entityType));
    }
}
