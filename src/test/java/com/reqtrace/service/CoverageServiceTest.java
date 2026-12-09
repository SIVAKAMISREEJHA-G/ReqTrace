package com.reqtrace.service;

import com.reqtrace.dto.CoverageSummaryDTO;
import com.reqtrace.dto.TraceabilityRowDTO;
import com.reqtrace.model.Bug;
import com.reqtrace.model.Project;
import com.reqtrace.model.Requirement;
import com.reqtrace.model.TestCase;
import com.reqtrace.model.enums.BugSeverity;
import com.reqtrace.model.enums.BugStatus;
import com.reqtrace.model.enums.Priority;
import com.reqtrace.model.enums.RequirementStatus;
import com.reqtrace.model.enums.TestResult;
import com.reqtrace.repository.BugRepository;
import com.reqtrace.repository.RequirementRepository;
import com.reqtrace.repository.TestCaseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CoverageServiceTest {

    @Mock private RequirementRepository requirementRepository;
    @Mock private TestCaseRepository testCaseRepository;
    @Mock private BugRepository bugRepository;
    @Mock private RequirementService requirementService;

    @InjectMocks
    private CoverageService coverageService;

    @Test
    void computePercentage_handlesZeroAndRoundsToOneDecimal() {
        assertEquals(0.0, coverageService.computePercentage(0, 0));
        assertEquals(90.0, coverageService.computePercentage(18, 20));
        assertEquals(86.7, coverageService.computePercentage(13, 15));
    }

    @Test
    void getDashboardSummary_aggregatesSqlMetrics() {
        when(requirementRepository.countTotalRequirements(null)).thenReturn(20L);
        when(requirementRepository.countCoveredRequirements(null)).thenReturn(18L);
        when(requirementRepository.countGroupedByStatus(null)).thenReturn(List.of(
                new Object[]{RequirementStatus.VERIFIED, 10L},
                new Object[]{RequirementStatus.DRAFT, 2L}
        ));
        when(testCaseRepository.countGroupedByResult(null)).thenReturn(List.of(
                new Object[]{TestResult.PASS, 15L},
                new Object[]{TestResult.FAIL, 3L},
                new Object[]{TestResult.NOT_RUN, 2L}
        ));
        when(testCaseRepository.countTotalTestCases(null)).thenReturn(20L);
        when(bugRepository.countByStatusAndProject(null, BugStatus.OPEN)).thenReturn(3L);
        when(bugRepository.countByStatusAndProject(null, BugStatus.FIXED)).thenReturn(2L);
        when(bugRepository.countByStatusAndProject(null, BugStatus.CLOSED)).thenReturn(1L);
        when(requirementRepository.findUncoveredRequirements(null)).thenReturn(List.of());

        CoverageSummaryDTO summary = coverageService.getDashboardSummary(null);

        assertEquals(20L, summary.getTotalRequirements());
        assertEquals(18L, summary.getCoveredRequirements());
        assertEquals(2L, summary.getUncoveredRequirements());
        assertEquals(90.0, summary.getCoveragePercentage());
        assertEquals(75.0, summary.getTestsPassedPercentage());
        assertEquals(3L, summary.getOpenBugs());
    }

    @Test
    void getTraceabilityMatrix_marksFailingUncoveredAndVerifiedCorrectly() {
        Project p = new Project();
        p.setId(1L);
        p.setProjectKey("ECOM");
        p.setName("E-Commerce");

        // Verified requirement with PASS test and no open bugs
        TestCase tcPass = new TestCase();
        tcPass.setId(1L);
        tcPass.setTcCode("TC-001");
        tcPass.setTitle("Pass test");
        tcPass.setResultStatus(TestResult.PASS);

        Requirement reqVerified = new Requirement();
        reqVerified.setId(1L);
        reqVerified.setReqCode("REQ-001");
        reqVerified.setProject(p);
        reqVerified.setTitle("Verified Req");
        reqVerified.setPriority(Priority.HIGH);
        reqVerified.setStatus(RequirementStatus.VERIFIED);
        reqVerified.setTestCases(Set.of(tcPass));

        // Failing requirement because of OPEN bug even though test passes
        Requirement reqOpenBug = new Requirement();
        reqOpenBug.setId(2L);
        reqOpenBug.setReqCode("REQ-002");
        reqOpenBug.setProject(p);
        reqOpenBug.setTitle("Open Bug Req");
        reqOpenBug.setPriority(Priority.HIGH);
        reqOpenBug.setStatus(RequirementStatus.IMPLEMENTED);
        reqOpenBug.setTestCases(Set.of(tcPass));

        Bug openBug = new Bug();
        openBug.setId(10L);
        openBug.setBugCode("BUG-001");
        openBug.setTitle("Crash");
        openBug.setSeverity(BugSeverity.CRITICAL);
        openBug.setStatus(BugStatus.OPEN);
        openBug.setRequirement(reqOpenBug);

        // Uncovered requirement
        Requirement reqUncovered = new Requirement();
        reqUncovered.setId(3L);
        reqUncovered.setReqCode("REQ-003");
        reqUncovered.setProject(p);
        reqUncovered.setTitle("Uncovered Req");
        reqUncovered.setPriority(Priority.LOW);
        reqUncovered.setStatus(RequirementStatus.DRAFT);
        reqUncovered.setTestCases(Set.of());

        when(requirementRepository.findAllWithTestCases(null))
                .thenReturn(List.of(reqVerified, reqOpenBug, reqUncovered));
        when(bugRepository.searchBugs(null, null, null))
                .thenReturn(List.of(openBug));

        List<TraceabilityRowDTO> matrix = coverageService.getTraceabilityMatrix(null);

        assertEquals(3, matrix.size());
        assertEquals("VERIFIED", matrix.get(0).getCoverageHealth());
        assertEquals("FAILING", matrix.get(1).getCoverageHealth());
        assertEquals("UNCOVERED", matrix.get(2).getCoverageHealth());
    }
}
