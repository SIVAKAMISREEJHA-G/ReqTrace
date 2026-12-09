package com.reqtrace.controller;

import com.reqtrace.dto.RequirementDTO;
import com.reqtrace.dto.RequirementVersionDTO;
import com.reqtrace.model.enums.Priority;
import com.reqtrace.model.enums.RequirementStatus;
import com.reqtrace.service.RequirementService;
import com.reqtrace.service.VersionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/requirements")
public class RequirementController {

    private final RequirementService requirementService;
    private final VersionService versionService;

    public RequirementController(RequirementService requirementService, VersionService versionService) {
        this.requirementService = requirementService;
        this.versionService = versionService;
    }

    @GetMapping
    public ResponseEntity<List<RequirementDTO>> listRequirements(
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) RequirementStatus status,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) String keyword) {
        return ResponseEntity.ok(requirementService.search(projectId, status, priority, keyword));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RequirementDTO> getRequirement(@PathVariable Long id) {
        return ResponseEntity.ok(requirementService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    public ResponseEntity<RequirementDTO> createRequirement(@Valid @RequestBody RequirementDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(requirementService.create(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    public ResponseEntity<RequirementDTO> updateRequirement(@PathVariable Long id, @Valid @RequestBody RequirementDTO dto) {
        return ResponseEntity.ok(requirementService.update(id, dto));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    public ResponseEntity<RequirementDTO> transitionStatus(@PathVariable Long id,
                                                             @RequestBody Map<String, String> body) {
        RequirementStatus newStatus = RequirementStatus.valueOf(body.get("status").toUpperCase());
        return ResponseEntity.ok(requirementService.transitionStatus(id, newStatus));
    }

    @GetMapping("/{id}/versions")
    public ResponseEntity<List<RequirementVersionDTO>> getVersions(@PathVariable Long id) {
        requirementService.findById(id); // validates existence
        return ResponseEntity.ok(versionService.getVersionHistory(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    public ResponseEntity<Void> deleteRequirement(@PathVariable Long id) {
        requirementService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
