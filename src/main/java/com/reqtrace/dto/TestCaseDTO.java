package com.reqtrace.dto;

import com.reqtrace.model.enums.TestResult;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TestCaseDTO {
    private Long id;
    private String tcCode;

    @NotNull(message = "Project ID is required")
    private Long projectId;
    private String projectKey;
    private String projectName;

    @NotBlank(message = "Test case title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    @NotBlank(message = "Test steps are required")
    private String steps;

    @NotBlank(message = "Expected result is required")
    private String expectedResult;

    private TestResult resultStatus = TestResult.NOT_RUN;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private List<Long> linkedRequirementIds = new ArrayList<>();
    private List<LinkedRequirementSummary> linkedRequirements = new ArrayList<>();

    public static class LinkedRequirementSummary {
        private Long id;
        private String reqCode;
        private String title;

        public LinkedRequirementSummary() {}
        public LinkedRequirementSummary(Long id, String reqCode, String title) {
            this.id = id;
            this.reqCode = reqCode;
            this.title = title;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getReqCode() { return reqCode; }
        public void setReqCode(String reqCode) { this.reqCode = reqCode; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTcCode() { return tcCode; }
    public void setTcCode(String tcCode) { this.tcCode = tcCode; }

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public String getProjectKey() { return projectKey; }
    public void setProjectKey(String projectKey) { this.projectKey = projectKey; }

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSteps() { return steps; }
    public void setSteps(String steps) { this.steps = steps; }

    public String getExpectedResult() { return expectedResult; }
    public void setExpectedResult(String expectedResult) { this.expectedResult = expectedResult; }

    public TestResult getResultStatus() { return resultStatus; }
    public void setResultStatus(TestResult resultStatus) { this.resultStatus = resultStatus; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<Long> getLinkedRequirementIds() { return linkedRequirementIds; }
    public void setLinkedRequirementIds(List<Long> linkedRequirementIds) { this.linkedRequirementIds = linkedRequirementIds; }

    public List<LinkedRequirementSummary> getLinkedRequirements() { return linkedRequirements; }
    public void setLinkedRequirements(List<LinkedRequirementSummary> linkedRequirements) { this.linkedRequirements = linkedRequirements; }
}
