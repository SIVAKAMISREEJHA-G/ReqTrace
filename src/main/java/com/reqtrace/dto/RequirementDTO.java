package com.reqtrace.dto;

import com.reqtrace.model.enums.Priority;
import com.reqtrace.model.enums.RequirementStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public class RequirementDTO {
    private Long id;
    private String reqCode;

    @NotNull(message = "Project ID is required")
    private Long projectId;
    private String projectKey;
    private String projectName;

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Priority is required")
    private Priority priority;

    private RequirementStatus status;
    private Integer currentVersion;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String changeSummary;

    private int linkedTestCount;
    private long openBugCount;
    private boolean failing;
    private String coverageHealth;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public RequirementStatus getStatus() { return status; }
    public void setStatus(RequirementStatus status) { this.status = status; }

    public Integer getCurrentVersion() { return currentVersion; }
    public void setCurrentVersion(Integer currentVersion) { this.currentVersion = currentVersion; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getChangeSummary() { return changeSummary; }
    public void setChangeSummary(String changeSummary) { this.changeSummary = changeSummary; }

    public int getLinkedTestCount() { return linkedTestCount; }
    public void setLinkedTestCount(int linkedTestCount) { this.linkedTestCount = linkedTestCount; }

    public long getOpenBugCount() { return openBugCount; }
    public void setOpenBugCount(long openBugCount) { this.openBugCount = openBugCount; }

    public boolean isFailing() { return failing; }
    public void setFailing(boolean failing) { this.failing = failing; }

    public String getCoverageHealth() { return coverageHealth; }
    public void setCoverageHealth(String coverageHealth) { this.coverageHealth = coverageHealth; }
}
