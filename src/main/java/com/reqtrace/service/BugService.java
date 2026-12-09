package com.reqtrace.service;

import com.reqtrace.dto.BugDTO;
import com.reqtrace.exception.ResourceNotFoundException;
import com.reqtrace.model.Bug;
import com.reqtrace.model.Requirement;
import com.reqtrace.model.TestCase;
import com.reqtrace.model.User;
import com.reqtrace.model.enums.BugSeverity;
import com.reqtrace.model.enums.BugStatus;
import com.reqtrace.repository.BugRepository;
import com.reqtrace.repository.RequirementRepository;
import com.reqtrace.repository.TestCaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BugService {

    private final BugRepository bugRepository;
    private final RequirementRepository requirementRepository;
    private final TestCaseRepository testCaseRepository;
    private final AuthService authService;
    private final AuditService auditService;

    public BugService(BugRepository bugRepository,
                      RequirementRepository requirementRepository,
                      TestCaseRepository testCaseRepository,
                      AuthService authService,
                      AuditService auditService) {
        this.bugRepository = bugRepository;
        this.requirementRepository = requirementRepository;
        this.testCaseRepository = testCaseRepository;
        this.authService = authService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<BugDTO> search(Long projectId, BugStatus status, BugSeverity severity) {
        return bugRepository.searchBugs(projectId, status, severity)
                .stream()
                .map(BugDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public BugDTO findById(Long id) {
        Bug bug = bugRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bug not found with id: " + id));
        return BugDTO.fromEntity(bug);
    }

    @Transactional(readOnly = true)
    public List<BugDTO> findByRequirementId(Long requirementId) {
        if (!requirementRepository.existsById(requirementId)) {
            throw new ResourceNotFoundException("Requirement not found with id: " + requirementId);
        }
        return bugRepository.findByRequirementIdOrderByCreatedAtDesc(requirementId)
                .stream()
                .map(BugDTO::fromEntity)
                .toList();
    }

    @Transactional
    public BugDTO create(BugDTO dto) {
        Requirement req = requirementRepository.findById(dto.getRequirementId())
                .orElseThrow(() -> new ResourceNotFoundException("Requirement not found with id: " + dto.getRequirementId()));
        TestCase tc = null;
        if (dto.getTestCaseId() != null) {
            tc = testCaseRepository.findById(dto.getTestCaseId())
                    .orElseThrow(() -> new ResourceNotFoundException("Test case not found with id: " + dto.getTestCaseId()));
        }
        User user = authService.getCurrentUserEntity();

        Bug bug = new Bug();
        bug.setBugCode(generateNextBugCode());
        bug.setTitle(dto.getTitle().trim());
        bug.setDescription(dto.getDescription());
        bug.setSeverity(dto.getSeverity());
        bug.setStatus(BugStatus.OPEN);
        bug.setRequirement(req);
        bug.setTestCase(tc);
        bug.setReportedBy(user);

        Bug saved = bugRepository.save(bug);
        auditService.log("BUG", saved.getId(), saved.getBugCode(), "CREATED",
                "Reported " + saved.getSeverity() + " bug " + saved.getBugCode() + " against " + req.getReqCode());
        return BugDTO.fromEntity(saved);
    }

    @Transactional
    public BugDTO update(Long id, BugDTO dto) {
        Bug bug = bugRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bug not found with id: " + id));

        Requirement req = requirementRepository.findById(dto.getRequirementId())
                .orElseThrow(() -> new ResourceNotFoundException("Requirement not found with id: " + dto.getRequirementId()));
        TestCase tc = null;
        if (dto.getTestCaseId() != null) {
            tc = testCaseRepository.findById(dto.getTestCaseId())
                    .orElseThrow(() -> new ResourceNotFoundException("Test case not found with id: " + dto.getTestCaseId()));
        }

        bug.setTitle(dto.getTitle().trim());
        bug.setDescription(dto.getDescription());
        bug.setSeverity(dto.getSeverity());
        if (dto.getStatus() != null) {
            bug.setStatus(dto.getStatus());
        }
        bug.setRequirement(req);
        bug.setTestCase(tc);

        Bug saved = bugRepository.save(bug);
        auditService.log("BUG", saved.getId(), saved.getBugCode(), "UPDATED",
                "Updated bug " + saved.getBugCode() + " (" + saved.getStatus() + ")");
        return BugDTO.fromEntity(saved);
    }

    @Transactional
    public BugDTO updateStatus(Long id, BugStatus newStatus) {
        Bug bug = bugRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bug not found with id: " + id));
        BugStatus oldStatus = bug.getStatus();
        bug.setStatus(newStatus);
        Bug saved = bugRepository.save(bug);
        auditService.log("BUG", saved.getId(), saved.getBugCode(), "STATUS_CHANGED",
                "Changed " + saved.getBugCode() + " status from " + oldStatus + " to " + newStatus);
        return BugDTO.fromEntity(saved);
    }

    @Transactional
    public void delete(Long id) {
        Bug bug = bugRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bug not found with id: " + id));
        String code = bug.getBugCode();
        bugRepository.delete(bug);
        auditService.log("BUG", id, code, "DELETED", "Deleted bug " + code);
    }

    private String generateNextBugCode() {
        String maxCode = bugRepository.findMaxBugCode();
        int next = 1;
        if (maxCode != null && maxCode.startsWith("BUG-")) {
            try {
                next = Integer.parseInt(maxCode.substring(4)) + 1;
            } catch (NumberFormatException ignored) {
                next = (int) bugRepository.count() + 1;
            }
        }
        return String.format("BUG-%03d", next);
    }
}
