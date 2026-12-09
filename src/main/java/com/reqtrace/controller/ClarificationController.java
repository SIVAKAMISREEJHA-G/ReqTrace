package com.reqtrace.controller;

import com.reqtrace.dto.ClarificationDTO;
import com.reqtrace.service.ClarificationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ClarificationController {

    private final ClarificationService clarificationService;

    public ClarificationController(ClarificationService clarificationService) {
        this.clarificationService = clarificationService;
    }

    @GetMapping("/requirements/{reqId}/clarifications")
    public ResponseEntity<List<ClarificationDTO>> getClarifications(@PathVariable Long reqId) {
        return ResponseEntity.ok(clarificationService.getForRequirement(reqId));
    }

    @PostMapping("/requirements/{reqId}/clarifications")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'TESTER')")
    public ResponseEntity<ClarificationDTO> askQuestion(@PathVariable Long reqId,
                                                        @RequestBody Map<String, String> body) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(clarificationService.askQuestion(reqId, body.get("question")));
    }

    @PutMapping("/clarifications/{id}/answer")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    public ResponseEntity<ClarificationDTO> answer(@PathVariable Long id,
                                                   @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(clarificationService.answer(id, body.get("answer")));
    }

    @PatchMapping("/clarifications/{id}/close")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    public ResponseEntity<ClarificationDTO> close(@PathVariable Long id) {
        return ResponseEntity.ok(clarificationService.close(id));
    }
}
