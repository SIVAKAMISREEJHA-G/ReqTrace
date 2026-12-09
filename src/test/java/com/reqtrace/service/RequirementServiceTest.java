package com.reqtrace.service;

import com.reqtrace.dto.RequirementDTO;
import com.reqtrace.exception.InvalidStatusTransitionException;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RequirementServiceTest {

    @Mock private RequirementRepository requirementRepository;
    @Mock private ProjectRepository projectRepository;
    @Mock private BugRepository bugRepository;
    @Mock private VersionService versionService;
    @Mock private AuthService authService;
    @Mock private AuditService auditService;

    @InjectMocks
    private RequirementService requirementService;

    private User analyst;
    private Project project;
    private Requirement requirement;

    @BeforeEach
    void setUp() {
        analyst = new User();
        analyst.setId(2L);
        analyst.setUsername("analyst");

        project = new Project();
        project.setId(1L);
        project.setProjectKey("ECOM");
        project.setName("E-Commerce");

        requirement = new Requirement();
        requirement.setId(100L);
        requirement.setReqCode("REQ-100");
        requirement.setProject(project);
        requirement.setTitle("Checkout Tax");
        requirement.setDescription("Calculate tax");
        requirement.setPriority(Priority.HIGH);
        requirement.setStatus(RequirementStatus.IMPLEMENTED);
        requirement.setCurrentVersion(1);
        requirement.setCreatedBy(analyst);
        requirement.setUpdatedBy(analyst);
        requirement.setTestCases(new HashSet<>());
    }

    @Test
    void transitionToVerified_failsWhenNoLinkedTests() {
        when(requirementRepository.findById(100L)).thenReturn(Optional.of(requirement));
        when(authService.getCurrentUserEntity()).thenReturn(analyst);

        InvalidStatusTransitionException ex = assertThrows(
                InvalidStatusTransitionException.class,
                () -> requirementService.transitionStatus(100L, RequirementStatus.VERIFIED)
        );
        assertTrue(ex.getMessage().contains("no test cases are linked"));
    }

    @Test
    void transitionToVerified_failsWhenAnyLinkedTestIsNotPass() {
        TestCase passTc = new TestCase();
        passTc.setId(1L);
        passTc.setResultStatus(TestResult.PASS);

        TestCase failTc = new TestCase();
        failTc.setId(2L);
        failTc.setResultStatus(TestResult.FAIL);

        requirement.setTestCases(Set.of(passTc, failTc));
        when(requirementRepository.findById(100L)).thenReturn(Optional.of(requirement));
        when(authService.getCurrentUserEntity()).thenReturn(analyst);

        InvalidStatusTransitionException ex = assertThrows(
                InvalidStatusTransitionException.class,
                () -> requirementService.transitionStatus(100L, RequirementStatus.VERIFIED)
        );
        assertTrue(ex.getMessage().contains("all linked test cases must be PASS"));
    }

    @Test
    void transitionToVerified_failsWhenOpenBugExists() {
        TestCase passTc = new TestCase();
        passTc.setId(1L);
        passTc.setResultStatus(TestResult.PASS);
        requirement.setTestCases(Set.of(passTc));

        when(requirementRepository.findById(100L)).thenReturn(Optional.of(requirement));
        when(authService.getCurrentUserEntity()).thenReturn(analyst);
        when(bugRepository.countByRequirementIdAndStatus(100L, BugStatus.OPEN)).thenReturn(1L);

        InvalidStatusTransitionException ex = assertThrows(
                InvalidStatusTransitionException.class,
                () -> requirementService.transitionStatus(100L, RequirementStatus.VERIFIED)
        );
        assertTrue(ex.getMessage().contains("open bug"));
    }

    @Test
    void transitionToVerified_succeedsWhenAllTestsPassAndZeroOpenBugs() {
        TestCase passTc = new TestCase();
        passTc.setId(1L);
        passTc.setResultStatus(TestResult.PASS);
        requirement.setTestCases(Set.of(passTc));

        when(requirementRepository.findById(100L)).thenReturn(Optional.of(requirement));
        when(authService.getCurrentUserEntity()).thenReturn(analyst);
        when(bugRepository.countByRequirementIdAndStatus(100L, BugStatus.OPEN)).thenReturn(0L);
        when(requirementRepository.save(any(Requirement.class))).thenAnswer(inv -> inv.getArgument(0));

        RequirementDTO result = requirementService.transitionStatus(100L, RequirementStatus.VERIFIED);

        assertEquals(RequirementStatus.VERIFIED, result.getStatus());
        assertFalse(result.isFailing());
        verify(versionService).saveNewVersion(eq(requirement), eq(analyst), anyString());
    }

    @Test
    void updateRequirement_createsNewVersionAutomatically() {
        when(requirementRepository.findById(100L)).thenReturn(Optional.of(requirement));
        when(authService.getCurrentUserEntity()).thenReturn(analyst);
        when(bugRepository.countByRequirementIdAndStatus(100L, BugStatus.OPEN)).thenReturn(0L);
        when(requirementRepository.save(any(Requirement.class))).thenAnswer(inv -> inv.getArgument(0));

        RequirementDTO dto = new RequirementDTO();
        dto.setProjectId(1L);
        dto.setTitle("Updated Checkout Tax");
        dto.setDescription("Calculate state & local tax");
        dto.setPriority(Priority.HIGH);
        dto.setChangeSummary("Added local tax rule");

        requirementService.update(100L, dto);

        verify(versionService).saveNewVersion(requirement, analyst, "Added local tax rule");
        verify(requirementRepository).save(requirement);
    }

    @Test
    void isRequirementFailing_trueOnFailedTestOrOpenBug() {
        TestCase failTc = new TestCase();
        failTc.setResultStatus(TestResult.FAIL);
        requirement.setTestCases(Set.of(failTc));
        assertTrue(requirementService.isRequirementFailing(requirement, 0L));

        TestCase passTc = new TestCase();
        passTc.setResultStatus(TestResult.PASS);
        requirement.setTestCases(Set.of(passTc));
        assertTrue(requirementService.isRequirementFailing(requirement, 1L));
        assertFalse(requirementService.isRequirementFailing(requirement, 0L));
    }

    @Test
    void invalidWorkflowJump_throwsException() {
        requirement.setStatus(RequirementStatus.DRAFT);
        when(requirementRepository.findById(100L)).thenReturn(Optional.of(requirement));
        when(authService.getCurrentUserEntity()).thenReturn(analyst);

        assertThrows(
                InvalidStatusTransitionException.class,
                () -> requirementService.transitionStatus(100L, RequirementStatus.VERIFIED)
        );
    }
}
