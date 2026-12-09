package com.reqtrace.service;

import com.reqtrace.dto.RequirementDTO;
import com.reqtrace.exception.InvalidStatusTransitionException;
import com.reqtrace.exception.ResourceNotFoundException;
import com.reqtrace.model.Project;
import com.reqtrace.model.Requirement;
import com.reqtrace.model.TestCase;
import com.reqtrace.model.User;
import com.reqtrace.model.enums.BugStatus;
import com.reqtrace.model.enums.Priority;
import com.reqtrace.model.enums.RequirementStatus;
import com.reqtrace.model.enums.TestResult;
import com.reqtrace.repository.BugRepository;
import com.reqtrace.repository.ProjectRepository;
import com.reqtrace.repository.RequirementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class RequirementService {

    private static final Map<RequirementStatus, Set<RequirementStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(RequirementStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(RequirementStatus.DRAFT, Set.of(RequirementStatus.UNDER_REVIEW));
        ALLOWED_TRANSITIONS.put(RequirementStatus.UNDER_REVIEW, Set.of(RequirementStatus.APPROVED, RequirementStatus.DRAFT));
        ALLOWED_TRANSITIONS.put(RequirementStatus.APPROVED, Set.of(RequirementStatus.IMPLEMENTED, RequirementStatus.UNDER_REVIEW));
        ALLOWED_TRANSITIONS.put(RequirementStatus.IMPLEMENTED, Set.of(RequirementStatus.VERIFIED, RequirementStatus.APPROVED));
        ALLOWED_TRANSITIONS.put(RequirementStatus.VERIFIED, Set.of(RequirementStatus.IMPLEMENTED));
    }

    private final RequirementRepository requirementRepository;
    private final ProjectRepository projectRepository;
    private final BugRepository bugRepository;
    private final VersionService versionService;
    private final AuthService authService;
    private final AuditService auditService;

    public RequirementService(RequirementRepository requirementRepository,
                              ProjectRepository projectRepository,
                              BugRepository bugRepository,
                              VersionService versionService,
                              AuthService authService,
                              AuditService auditService) {
        this.requirementRepository = requirementRepository;
        this.projectRepository = projectRepository;
        this.bugRepository = bugRepository;
        this.versionService = versionService;
        this.authService = authService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<RequirementDTO> search(Long projectId, RequirementStatus status, Priority priority, String keyword) {
        String cleanKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
        return requirementRepository.searchRequirements(projectId, status, priority, cleanKeyword)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public RequirementDTO findById(Long id) {
        Requirement req = requirementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Requirement not found with id: " + id));
        return toDto(req);
    }

    @Transactional
    public RequirementDTO create(RequirementDTO dto) {
        Project project = projectRepository.findById(dto.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + dto.getProjectId()));
        User currentUser = authService.getCurrentUserEntity();

        Requirement req = new Requirement();
        req.setReqCode(generateNextReqCode());
        req.setProject(project);
        req.setTitle(dto.getTitle().trim());
        req.setDescription(dto.getDescription().trim());
        req.setPriority(dto.getPriority());
        req.setStatus(RequirementStatus.DRAFT);
        req.setCurrentVersion(1);
        req.setCreatedBy(currentUser);
        req.setUpdatedBy(currentUser);

        Requirement saved = requirementRepository.save(req);
        versionService.createInitialVersion(saved, currentUser);
        auditService.log("REQUIREMENT", saved.getId(), saved.getReqCode(), "CREATED",
                "Created requirement " + saved.getReqCode() + ": " + saved.getTitle());
        return toDto(saved);
    }

    @Transactional
    public RequirementDTO update(Long id, RequirementDTO dto) {
        Requirement req = requirementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Requirement not found with id: " + id));
        User currentUser = authService.getCurrentUserEntity();

        if (dto.getProjectId() != null && !dto.getProjectId().equals(req.getProject().getId())) {
            Project project = projectRepository.findById(dto.getProjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + dto.getProjectId()));
            req.setProject(project);
        }

        if (dto.getStatus() != null && dto.getStatus() != req.getStatus()) {
            validateStatusTransition(req, dto.getStatus());
            req.setStatus(dto.getStatus());
        }

        req.setTitle(dto.getTitle().trim());
        req.setDescription(dto.getDescription().trim());
        req.setPriority(dto.getPriority());
        req.setUpdatedBy(currentUser);

        versionService.saveNewVersion(req, currentUser, dto.getChangeSummary());
        Requirement saved = requirementRepository.save(req);

        auditService.log("REQUIREMENT", saved.getId(), saved.getReqCode(), "UPDATED",
                "Updated " + saved.getReqCode() + " to v" + saved.getCurrentVersion());
        return toDto(saved);
    }

    @Transactional
    public RequirementDTO transitionStatus(Long id, RequirementStatus newStatus) {
        Requirement req = requirementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Requirement not found with id: " + id));
        User currentUser = authService.getCurrentUserEntity();

        if (req.getStatus() == newStatus) {
            return toDto(req);
        }

        validateStatusTransition(req, newStatus);
        RequirementStatus oldStatus = req.getStatus();
        req.setStatus(newStatus);
        req.setUpdatedBy(currentUser);

        versionService.saveNewVersion(req, currentUser, "Status changed from " + oldStatus + " to " + newStatus);
        Requirement saved = requirementRepository.save(req);

        auditService.log("REQUIREMENT", saved.getId(), saved.getReqCode(), "STATUS_CHANGED",
                "Transitioned " + saved.getReqCode() + " from " + oldStatus + " to " + newStatus);
        return toDto(saved);
    }

    @Transactional
    public void delete(Long id) {
        Requirement req = requirementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Requirement not found with id: " + id));
        String code = req.getReqCode();
        requirementRepository.delete(req);
        auditService.log("REQUIREMENT", id, code, "DELETED", "Deleted requirement " + code);
    }

    public void validateStatusTransition(Requirement req, RequirementStatus targetStatus) {
        RequirementStatus current = req.getStatus();
        Set<RequirementStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(current, Set.of());
        if (!allowed.contains(targetStatus)) {
            throw new InvalidStatusTransitionException(
                    "Invalid status transition from " + current + " to " + targetStatus);
        }

        if (targetStatus == RequirementStatus.VERIFIED) {
            Set<TestCase> linkedTests = req.getTestCases();
            if (linkedTests == null || linkedTests.isEmpty()) {
                throw new InvalidStatusTransitionException(
                        "Cannot move requirement " + req.getReqCode() + " to VERIFIED: no test cases are linked");
            }
            boolean allPassed = linkedTests.stream().allMatch(tc -> tc.getResultStatus() == TestResult.PASS);
            if (!allPassed) {
                throw new InvalidStatusTransitionException(
                        "Cannot move requirement " + req.getReqCode() + " to VERIFIED: all linked test cases must be PASS");
            }
            long openBugs = bugRepository.countByRequirementIdAndStatus(req.getId(), BugStatus.OPEN);
            if (openBugs > 0) {
                throw new InvalidStatusTransitionException(
                        "Cannot move requirement " + req.getReqCode() + " to VERIFIED: " + openBugs + " open bug(s) remain");
            }
        }
    }

    public boolean isRequirementFailing(Requirement req, long openBugCount) {
        if (openBugCount > 0) {
            return true;
        }
        if (req.getTestCases() == null) {
            return false;
        }
        return req.getTestCases().stream().anyMatch(tc -> tc.getResultStatus() == TestResult.FAIL);
    }

    public RequirementDTO toDto(Requirement req) {
        RequirementDTO dto = new RequirementDTO();
        dto.setId(req.getId());
        dto.setReqCode(req.getReqCode());
        dto.setProjectId(req.getProject().getId());
        dto.setProjectKey(req.getProject().getProjectKey());
        dto.setProjectName(req.getProject().getName());
        dto.setTitle(req.getTitle());
        dto.setDescription(req.getDescription());
        dto.setPriority(req.getPriority());
        dto.setStatus(req.getStatus());
        dto.setCurrentVersion(req.getCurrentVersion());
        dto.setCreatedBy(req.getCreatedBy().getUsername());
        dto.setUpdatedBy(req.getUpdatedBy() != null ? req.getUpdatedBy().getUsername() : null);
        dto.setCreatedAt(req.getCreatedAt());
        dto.setUpdatedAt(req.getUpdatedAt());

        int testCount = req.getTestCases() != null ? req.getTestCases().size() : 0;
        long openBugs = bugRepository.countByRequirementIdAndStatus(req.getId(), BugStatus.OPEN);
        boolean failing = isRequirementFailing(req, openBugs);

        dto.setLinkedTestCount(testCount);
        dto.setOpenBugCount(openBugs);
        dto.setFailing(failing);
        if (testCount == 0) {
            dto.setCoverageHealth("UNCOVERED");
        } else if (failing) {
            dto.setCoverageHealth("FAILING");
        } else if (req.getStatus() == RequirementStatus.VERIFIED) {
            dto.setCoverageHealth("VERIFIED");
        } else {
            dto.setCoverageHealth("COVERED");
        }
        return dto;
    }

    private String generateNextReqCode() {
        String maxCode = requirementRepository.findMaxReqCode();
        int next = 1;
        if (maxCode != null && maxCode.startsWith("REQ-")) {
            try {
                next = Integer.parseInt(maxCode.substring(4)) + 1;
            } catch (NumberFormatException ignored) {
                next = (int) requirementRepository.count() + 1;
            }
        }
        return String.format("REQ-%03d", next);
    }
}
