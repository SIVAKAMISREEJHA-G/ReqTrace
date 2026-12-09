package com.reqtrace.dto;

import com.reqtrace.model.Bug;
import com.reqtrace.model.enums.BugSeverity;
import com.reqtrace.model.enums.BugStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public class BugDTO {
    private Long id;
    private String bugCode;

    @NotBlank(message = "Bug title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    private String description;

    @NotNull(message = "Severity is required")
    private BugSeverity severity;

    private BugStatus status = BugStatus.OPEN;

    @NotNull(message = "Requirement ID is required")
    private Long requirementId;
    private String reqCode;
    private String requirementTitle;

    private Long testCaseId;
    private String tcCode;
    private String testCaseTitle;

    private String reportedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static BugDTO fromEntity(Bug b) {
        BugDTO dto = new BugDTO();
        dto.setId(b.getId());
        dto.setBugCode(b.getBugCode());
        dto.setTitle(b.getTitle());
        dto.setDescription(b.getDescription());
        dto.setSeverity(b.getSeverity());
        dto.setStatus(b.getStatus());
        dto.setRequirementId(b.getRequirement().getId());
        dto.setReqCode(b.getRequirement().getReqCode());
        dto.setRequirementTitle(b.getRequirement().getTitle());
        if (b.getTestCase() != null) {
            dto.setTestCaseId(b.getTestCase().getId());
            dto.setTcCode(b.getTestCase().getTcCode());
            dto.setTestCaseTitle(b.getTestCase().getTitle());
        }
        dto.setReportedBy(b.getReportedBy().getUsername());
        dto.setCreatedAt(b.getCreatedAt());
        dto.setUpdatedAt(b.getUpdatedAt());
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBugCode() { return bugCode; }
    public void setBugCode(String bugCode) { this.bugCode = bugCode; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BugSeverity getSeverity() { return severity; }
    public void setSeverity(BugSeverity severity) { this.severity = severity; }

    public BugStatus getStatus() { return status; }
    public void setStatus(BugStatus status) { this.status = status; }

    public Long getRequirementId() { return requirementId; }
    public void setRequirementId(Long requirementId) { this.requirementId = requirementId; }

    public String getReqCode() { return reqCode; }
    public void setReqCode(String reqCode) { this.reqCode = reqCode; }

    public String getRequirementTitle() { return requirementTitle; }
    public void setRequirementTitle(String requirementTitle) { this.requirementTitle = requirementTitle; }

    public Long getTestCaseId() { return testCaseId; }
    public void setTestCaseId(Long testCaseId) { this.testCaseId = testCaseId; }

    public String getTcCode() { return tcCode; }
    public void setTcCode(String tcCode) { this.tcCode = tcCode; }

    public String getTestCaseTitle() { return testCaseTitle; }
    public void setTestCaseTitle(String testCaseTitle) { this.testCaseTitle = testCaseTitle; }

    public String getReportedBy() { return reportedBy; }
    public void setReportedBy(String reportedBy) { this.reportedBy = reportedBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
