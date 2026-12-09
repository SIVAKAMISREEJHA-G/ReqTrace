package com.reqtrace.controller;

import com.reqtrace.dto.BugDTO;
import com.reqtrace.model.enums.BugSeverity;
import com.reqtrace.model.enums.BugStatus;
import com.reqtrace.service.BugService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class BugController {

    private final BugService bugService;

    public BugController(BugService bugService) {
        this.bugService = bugService;
    }

    @GetMapping("/bugs")
    public ResponseEntity<List<BugDTO>> listBugs(
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) BugStatus status,
            @RequestParam(required = false) BugSeverity severity) {
        return ResponseEntity.ok(bugService.search(projectId, status, severity));
    }

    @GetMapping("/bugs/{id}")
    public ResponseEntity<BugDTO> getBug(@PathVariable Long id) {
        return ResponseEntity.ok(bugService.findById(id));
    }

    @GetMapping("/requirements/{reqId}/bugs")
    public ResponseEntity<List<BugDTO>> getBugsForRequirement(@PathVariable Long reqId) {
        return ResponseEntity.ok(bugService.findByRequirementId(reqId));
    }

    @PostMapping("/bugs")
    @PreAuthorize("hasAnyRole('ADMIN', 'TESTER')")
    public ResponseEntity<BugDTO> createBug(@Valid @RequestBody BugDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bugService.create(dto));
    }

    @PutMapping("/bugs/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TESTER')")
    public ResponseEntity<BugDTO> updateBug(@PathVariable Long id, @Valid @RequestBody BugDTO dto) {
        return ResponseEntity.ok(bugService.update(id, dto));
    }

    @PatchMapping("/bugs/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'TESTER', 'ANALYST')")
    public ResponseEntity<BugDTO> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        BugStatus status = BugStatus.valueOf(body.get("status").toUpperCase());
        return ResponseEntity.ok(bugService.updateStatus(id, status));
    }

    @DeleteMapping("/bugs/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TESTER')")
    public ResponseEntity<Void> deleteBug(@PathVariable Long id) {
        bugService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
