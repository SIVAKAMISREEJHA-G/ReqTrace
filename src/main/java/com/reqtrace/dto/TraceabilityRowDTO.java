package com.reqtrace.dto;

import com.reqtrace.model.enums.BugSeverity;
import com.reqtrace.model.enums.BugStatus;
import com.reqtrace.model.enums.Priority;
import com.reqtrace.model.enums.RequirementStatus;
import com.reqtrace.model.enums.TestResult;
import java.util.ArrayList;
import java.util.List;

public class TraceabilityRowDTO {
    private Long requirementId;
    private String reqCode;
    private Long projectId;
    private String projectKey;
    private String projectName;
    private String title;
    private Priority priority;
    private RequirementStatus status;
    private String coverageHealth;
    private List<LinkedTestDTO> testCases = new ArrayList<>();
    private List<LinkedBugDTO> bugs = new ArrayList<>();

    public static class LinkedTestDTO {
        private Long id;
        private String tcCode;
        private String title;
        private TestResult resultStatus;

        public LinkedTestDTO() {}
        public LinkedTestDTO(Long id, String tcCode, String title, TestResult resultStatus) {
            this.id = id;
            this.tcCode = tcCode;
            this.title = title;
            this.resultStatus = resultStatus;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getTcCode() { return tcCode; }
        public void setTcCode(String tcCode) { this.tcCode = tcCode; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public TestResult getResultStatus() { return resultStatus; }
        public void setResultStatus(TestResult resultStatus) { this.resultStatus = resultStatus; }
    }

    public static class LinkedBugDTO {
        private Long id;
        private String bugCode;
        private String title;
        private BugSeverity severity;
        private BugStatus status;

        public LinkedBugDTO() {}
        public LinkedBugDTO(Long id, String bugCode, String title, BugSeverity severity, BugStatus status) {
            this.id = id;
            this.bugCode = bugCode;
            this.title = title;
            this.severity = severity;
            this.status = status;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getBugCode() { return bugCode; }
        public void setBugCode(String bugCode) { this.bugCode = bugCode; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public BugSeverity getSeverity() { return severity; }
        public void setSeverity(BugSeverity severity) { this.severity = severity; }
        public BugStatus getStatus() { return status; }
        public void setStatus(BugStatus status) { this.status = status; }
    }

    public Long getRequirementId() { return requirementId; }
    public void setRequirementId(Long requirementId) { this.requirementId = requirementId; }

    public String getReqCode() { return reqCode; }
    public void setReqCode(String reqCode) { this.reqCode = reqCode; }

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public String getProjectKey() { return projectKey; }
    public void setProjectKey(String projectKey) { this.projectKey = projectKey; }

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public RequirementStatus getStatus() { return status; }
    public void setStatus(RequirementStatus status) { this.status = status; }

    public String getCoverageHealth() { return coverageHealth; }
    public void setCoverageHealth(String coverageHealth) { this.coverageHealth = coverageHealth; }

    public List<LinkedTestDTO> getTestCases() { return testCases; }
    public void setTestCases(List<LinkedTestDTO> testCases) { this.testCases = testCases; }

    public List<LinkedBugDTO> getBugs() { return bugs; }
    public void setBugs(List<LinkedBugDTO> bugs) { this.bugs = bugs; }
}
