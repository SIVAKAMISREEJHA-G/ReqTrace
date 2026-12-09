package com.reqtrace.service;

import com.reqtrace.dto.TestCaseDTO;
import com.reqtrace.exception.ResourceNotFoundException;
import com.reqtrace.model.Project;
import com.reqtrace.model.Requirement;
import com.reqtrace.model.TestCase;
import com.reqtrace.model.User;
import com.reqtrace.model.enums.TestResult;
import com.reqtrace.repository.ProjectRepository;
import com.reqtrace.repository.RequirementRepository;
import com.reqtrace.repository.TestCaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class TestCaseService {

    private final TestCaseRepository testCaseRepository;
    private final ProjectRepository projectRepository;
    private final RequirementRepository requirementRepository;
    private final AuthService authService;
    private final AuditService auditService;

    public TestCaseService(TestCaseRepository testCaseRepository,
                           ProjectRepository projectRepository,
                           RequirementRepository requirementRepository,
                           AuthService authService,
                           AuditService auditService) {
        this.testCaseRepository = testCaseRepository;
        this.projectRepository = projectRepository;
        this.requirementRepository = requirementRepository;
        this.authService = authService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<TestCaseDTO> search(Long projectId, TestResult resultStatus) {
        return testCaseRepository.searchTestCases(projectId, resultStatus)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public TestCaseDTO findById(Long id) {
        TestCase tc = testCaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Test case not found with id: " + id));
        return toDto(tc);
    }

    @Transactional(readOnly = true)
    public List<TestCaseDTO> findByRequirementId(Long requirementId) {
        Requirement req = requirementRepository.findById(requirementId)
                .orElseThrow(() -> new ResourceNotFoundException("Requirement not found with id: " + requirementId));
        return req.getTestCases().stream()
                .sorted(Comparator.comparing(TestCase::getId))
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public TestCaseDTO create(TestCaseDTO dto) {
        Project project = projectRepository.findById(dto.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + dto.getProjectId()));
        User user = authService.getCurrentUserEntity();

        TestCase tc = new TestCase();
        tc.setTcCode(generateNextTcCode());
        tc.setProject(project);
        tc.setTitle(dto.getTitle().trim());
        tc.setSteps(dto.getSteps().trim());
        tc.setExpectedResult(dto.getExpectedResult().trim());
        tc.setResultStatus(dto.getResultStatus() != null ? dto.getResultStatus() : TestResult.NOT_RUN);
        tc.setCreatedBy(user);
        tc.setUpdatedBy(user);

        TestCase saved = testCaseRepository.save(tc);

        if (dto.getLinkedRequirementIds() != null && !dto.getLinkedRequirementIds().isEmpty()) {
            for (Long reqId : dto.getLinkedRequirementIds()) {
                Requirement req = requirementRepository.findById(reqId)
                        .orElseThrow(() -> new ResourceNotFoundException("Requirement not found with id: " + reqId));
                req.getTestCases().add(saved);
                saved.getRequirements().add(req);
                requirementRepository.save(req);
            }
        }

        auditService.log("TEST_CASE", saved.getId(), saved.getTcCode(), "CREATED",
                "Created test case " + saved.getTcCode() + ": " + saved.getTitle());
        return toDto(saved);
    }

    @Transactional
    public TestCaseDTO update(Long id, TestCaseDTO dto) {
        TestCase tc = testCaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Test case not found with id: " + id));
        User user = authService.getCurrentUserEntity();

        if (dto.getProjectId() != null && !dto.getProjectId().equals(tc.getProject().getId())) {
            Project project = projectRepository.findById(dto.getProjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + dto.getProjectId()));
            tc.setProject(project);
        }

        tc.setTitle(dto.getTitle().trim());
        tc.setSteps(dto.getSteps().trim());
        tc.setExpectedResult(dto.getExpectedResult().trim());
        if (dto.getResultStatus() != null) {
            tc.setResultStatus(dto.getResultStatus());
        }
        tc.setUpdatedBy(user);

        TestCase saved = testCaseRepository.save(tc);
        auditService.log("TEST_CASE", saved.getId(), saved.getTcCode(), "UPDATED",
                "Updated test case " + saved.getTcCode());
        return toDto(saved);
    }

    @Transactional
    public TestCaseDTO updateResult(Long id, TestResult resultStatus) {
        TestCase tc = testCaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Test case not found with id: " + id));
        User user = authService.getCurrentUserEntity();
        TestResult oldResult = tc.getResultStatus();
        tc.setResultStatus(resultStatus);
        tc.setUpdatedBy(user);

        TestCase saved = testCaseRepository.save(tc);
        auditService.log("TEST_CASE", saved.getId(), saved.getTcCode(), "UPDATED",
                "Updated " + saved.getTcCode() + " result from " + oldResult + " to " + resultStatus);
        return toDto(saved);
    }

    @Transactional
    public void linkRequirement(Long requirementId, Long testCaseId) {
        Requirement req = requirementRepository.findById(requirementId)
                .orElseThrow(() -> new ResourceNotFoundException("Requirement not found with id: " + requirementId));
        TestCase tc = testCaseRepository.findById(testCaseId)
                .orElseThrow(() -> new ResourceNotFoundException("Test case not found with id: " + testCaseId));

        if (!req.getTestCases().contains(tc)) {
            req.getTestCases().add(tc);
            tc.getRequirements().add(req);
            requirementRepository.save(req);
            auditService.log("REQUIREMENT", req.getId(), req.getReqCode(), "LINKED",
                    "Linked test case " + tc.getTcCode() + " to " + req.getReqCode());
        }
    }

    @Transactional
    public void unlinkRequirement(Long requirementId, Long testCaseId) {
        Requirement req = requirementRepository.findById(requirementId)
                .orElseThrow(() -> new ResourceNotFoundException("Requirement not found with id: " + requirementId));
        TestCase tc = testCaseRepository.findById(testCaseId)
                .orElseThrow(() -> new ResourceNotFoundException("Test case not found with id: " + testCaseId));

        if (req.getTestCases().remove(tc)) {
            tc.getRequirements().remove(req);
            requirementRepository.save(req);
            auditService.log("REQUIREMENT", req.getId(), req.getReqCode(), "UNLINKED",
                    "Unlinked test case " + tc.getTcCode() + " from " + req.getReqCode());
        }
    }

    @Transactional
    public void delete(Long id) {
        TestCase tc = testCaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Test case not found with id: " + id));
        String code = tc.getTcCode();
        for (Requirement req : tc.getRequirements()) {
            req.getTestCases().remove(tc);
            requirementRepository.save(req);
        }
        testCaseRepository.delete(tc);
        auditService.log("TEST_CASE", id, code, "DELETED", "Deleted test case " + code);
    }

    private TestCaseDTO toDto(TestCase tc) {
        TestCaseDTO dto = new TestCaseDTO();
        dto.setId(tc.getId());
        dto.setTcCode(tc.getTcCode());
        dto.setProjectId(tc.getProject().getId());
        dto.setProjectKey(tc.getProject().getProjectKey());
        dto.setProjectName(tc.getProject().getName());
        dto.setTitle(tc.getTitle());
        dto.setSteps(tc.getSteps());
        dto.setExpectedResult(tc.getExpectedResult());
        dto.setResultStatus(tc.getResultStatus());
        dto.setCreatedBy(tc.getCreatedBy().getUsername());
        dto.setUpdatedBy(tc.getUpdatedBy() != null ? tc.getUpdatedBy().getUsername() : null);
        dto.setCreatedAt(tc.getCreatedAt());
        dto.setUpdatedAt(tc.getUpdatedAt());

        List<TestCaseDTO.LinkedRequirementSummary> summaries = tc.getRequirements().stream()
                .sorted(Comparator.comparing(Requirement::getId))
                .map(r -> new TestCaseDTO.LinkedRequirementSummary(r.getId(), r.getReqCode(), r.getTitle()))
                .toList();
        dto.setLinkedRequirements(summaries);
        dto.setLinkedRequirementIds(summaries.stream().map(TestCaseDTO.LinkedRequirementSummary::getId).toList());
        return dto;
    }

    private String generateNextTcCode() {
        String maxCode = testCaseRepository.findMaxTcCode();
        int next = 1;
        if (maxCode != null && maxCode.startsWith("TC-")) {
            try {
                next = Integer.parseInt(maxCode.substring(3)) + 1;
            } catch (NumberFormatException ignored) {
                next = (int) testCaseRepository.count() + 1;
            }
        }
        return String.format("TC-%03d", next);
    }
}
