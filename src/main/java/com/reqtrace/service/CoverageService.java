package com.reqtrace.service;

import com.reqtrace.dto.CoverageSummaryDTO;
import com.reqtrace.dto.RequirementDTO;
import com.reqtrace.dto.TraceabilityRowDTO;
import com.reqtrace.model.Bug;
import com.reqtrace.model.Requirement;
import com.reqtrace.model.TestCase;
import com.reqtrace.model.enums.BugStatus;
import com.reqtrace.model.enums.RequirementStatus;
import com.reqtrace.model.enums.TestResult;
import com.reqtrace.repository.BugRepository;
import com.reqtrace.repository.RequirementRepository;
import com.reqtrace.repository.TestCaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class CoverageService {

    private final RequirementRepository requirementRepository;
    private final TestCaseRepository testCaseRepository;
    private final BugRepository bugRepository;
    private final RequirementService requirementService;

    public CoverageService(RequirementRepository requirementRepository,
                           TestCaseRepository testCaseRepository,
                           BugRepository bugRepository,
                           RequirementService requirementService) {
        this.requirementRepository = requirementRepository;
        this.testCaseRepository = testCaseRepository;
        this.bugRepository = bugRepository;
        this.requirementService = requirementService;
    }

    @Transactional(readOnly = true)
    public CoverageSummaryDTO getDashboardSummary(Long projectId) {
        CoverageSummaryDTO summary = new CoverageSummaryDTO();

        long totalReqs = requirementRepository.countTotalRequirements(projectId);
        long coveredReqs = requirementRepository.countCoveredRequirements(projectId);
        long uncoveredReqs = Math.max(0, totalReqs - coveredReqs);

        summary.setTotalRequirements(totalReqs);
        summary.setCoveredRequirements(coveredReqs);
        summary.setUncoveredRequirements(uncoveredReqs);
        summary.setCoveragePercentage(computePercentage(coveredReqs, totalReqs));

        Map<String, Long> statusMap = new LinkedHashMap<>();
        for (RequirementStatus s : RequirementStatus.values()) {
            statusMap.put(s.name(), 0L);
        }
        for (Object[] row : requirementRepository.countGroupedByStatus(projectId)) {
            RequirementStatus st = (RequirementStatus) row[0];
            Long count = (Long) row[1];
            statusMap.put(st.name(), count);
        }
        summary.setRequirementsByStatus(statusMap);

        Map<String, Long> testMap = new LinkedHashMap<>();
        for (TestResult tr : TestResult.values()) {
            testMap.put(tr.name(), 0L);
        }
        for (Object[] row : testCaseRepository.countGroupedByResult(projectId)) {
            TestResult tr = (TestResult) row[0];
            Long count = (Long) row[1];
            testMap.put(tr.name(), count);
        }
        summary.setTestResultsBreakdown(testMap);

        long totalTests = testCaseRepository.countTotalTestCases(projectId);
        long passedTests = testMap.getOrDefault(TestResult.PASS.name(), 0L);
        long failedTests = testMap.getOrDefault(TestResult.FAIL.name(), 0L);
        long notRunTests = testMap.getOrDefault(TestResult.NOT_RUN.name(), 0L);

        summary.setTotalTestCases(totalTests);
        summary.setPassedTestCases(passedTests);
        summary.setFailedTestCases(failedTests);
        summary.setNotRunTestCases(notRunTests);
        summary.setTestsPassedPercentage(computePercentage(passedTests, totalTests));

        summary.setOpenBugs(bugRepository.countByStatusAndProject(projectId, BugStatus.OPEN));
        summary.setFixedBugs(bugRepository.countByStatusAndProject(projectId, BugStatus.FIXED));
        summary.setClosedBugs(bugRepository.countByStatusAndProject(projectId, BugStatus.CLOSED));

        List<RequirementDTO> uncoveredList = requirementRepository.findUncoveredRequirements(projectId)
                .stream()
                .map(requirementService::toDto)
                .toList();
        summary.setUncoveredList(uncoveredList);

        return summary;
    }

    @Transactional(readOnly = true)
    public List<TraceabilityRowDTO> getTraceabilityMatrix(Long projectId) {
        List<Requirement> requirements = requirementRepository.findAllWithTestCases(projectId);
        List<Bug> allBugs = bugRepository.searchBugs(projectId, null, null);

        Map<Long, List<Bug>> bugsByReqId = new LinkedHashMap<>();
        for (Bug b : allBugs) {
            bugsByReqId.computeIfAbsent(b.getRequirement().getId(), k -> new java.util.ArrayList<>()).add(b);
        }

        return requirements.stream().map(req -> {
            TraceabilityRowDTO row = new TraceabilityRowDTO();
            row.setRequirementId(req.getId());
            row.setReqCode(req.getReqCode());
            row.setProjectId(req.getProject().getId());
            row.setProjectKey(req.getProject().getProjectKey());
            row.setProjectName(req.getProject().getName());
            row.setTitle(req.getTitle());
            row.setPriority(req.getPriority());
            row.setStatus(req.getStatus());

            List<TraceabilityRowDTO.LinkedTestDTO> tests = req.getTestCases().stream()
                    .sorted(Comparator.comparing(TestCase::getId))
                    .map(tc -> new TraceabilityRowDTO.LinkedTestDTO(
                            tc.getId(), tc.getTcCode(), tc.getTitle(), tc.getResultStatus()))
                    .toList();
            row.setTestCases(tests);

            List<Bug> reqBugs = bugsByReqId.getOrDefault(req.getId(), List.of());
            List<TraceabilityRowDTO.LinkedBugDTO> bugDtos = reqBugs.stream()
                    .map(b -> new TraceabilityRowDTO.LinkedBugDTO(
                            b.getId(), b.getBugCode(), b.getTitle(), b.getSeverity(), b.getStatus()))
                    .toList();
            row.setBugs(bugDtos);

            boolean hasTests = !tests.isEmpty();
            boolean anyTestFailed = tests.stream().anyMatch(t -> t.getResultStatus() == TestResult.FAIL);
            boolean anyOpenBug = bugDtos.stream().anyMatch(b -> b.getStatus() == BugStatus.OPEN);

            if (!hasTests) {
                row.setCoverageHealth("UNCOVERED");
            } else if (anyTestFailed || anyOpenBug) {
                row.setCoverageHealth("FAILING");
            } else if (req.getStatus() == RequirementStatus.VERIFIED) {
                row.setCoverageHealth("VERIFIED");
            } else {
                row.setCoverageHealth("COVERED");
            }
            return row;
        }).toList();
    }

    public double computePercentage(long numerator, long denominator) {
        if (denominator <= 0) {
            return 0.0;
        }
        return Math.round((numerator * 1000.0) / denominator) / 10.0;
    }
}
