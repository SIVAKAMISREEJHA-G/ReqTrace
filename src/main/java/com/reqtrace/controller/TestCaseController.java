package com.reqtrace.controller;

import com.reqtrace.dto.TestCaseDTO;
import com.reqtrace.model.enums.TestResult;
import com.reqtrace.service.TestCaseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class TestCaseController {

    private final TestCaseService testCaseService;

    public TestCaseController(TestCaseService testCaseService) {
        this.testCaseService = testCaseService;
    }

    @GetMapping("/testcases")
    public ResponseEntity<List<TestCaseDTO>> listTestCases(
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) TestResult resultStatus) {
        return ResponseEntity.ok(testCaseService.search(projectId, resultStatus));
    }

    @GetMapping("/testcases/{id}")
    public ResponseEntity<TestCaseDTO> getTestCase(@PathVariable Long id) {
        return ResponseEntity.ok(testCaseService.findById(id));
    }

    @GetMapping("/requirements/{reqId}/testcases")
    public ResponseEntity<List<TestCaseDTO>> getForRequirement(@PathVariable Long reqId) {
        return ResponseEntity.ok(testCaseService.findByRequirementId(reqId));
    }

    @PostMapping("/testcases")
    @PreAuthorize("hasAnyRole('ADMIN', 'TESTER')")
    public ResponseEntity<TestCaseDTO> createTestCase(@Valid @RequestBody TestCaseDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(testCaseService.create(dto));
    }

    @PutMapping("/testcases/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TESTER')")
    public ResponseEntity<TestCaseDTO> updateTestCase(@PathVariable Long id, @Valid @RequestBody TestCaseDTO dto) {
        return ResponseEntity.ok(testCaseService.update(id, dto));
    }

    @PatchMapping("/testcases/{id}/result")
    @PreAuthorize("hasAnyRole('ADMIN', 'TESTER')")
    public ResponseEntity<TestCaseDTO> updateResult(@PathVariable Long id, @RequestBody Map<String, String> body) {
        TestResult result = TestResult.valueOf(body.get("resultStatus").toUpperCase());
        return ResponseEntity.ok(testCaseService.updateResult(id, result));
    }

    @PostMapping("/requirements/{reqId}/testcases/{tcId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'TESTER')")
    public ResponseEntity<Map<String, String>> linkTestCase(@PathVariable Long reqId, @PathVariable Long tcId) {
        testCaseService.linkRequirement(reqId, tcId);
        return ResponseEntity.ok(Map.of("message", "Test case linked successfully"));
    }

    @DeleteMapping("/requirements/{reqId}/testcases/{tcId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'TESTER')")
    public ResponseEntity<Void> unlinkTestCase(@PathVariable Long reqId, @PathVariable Long tcId) {
        testCaseService.unlinkRequirement(reqId, tcId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/testcases/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TESTER')")
    public ResponseEntity<Void> deleteTestCase(@PathVariable Long id) {
        testCaseService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
