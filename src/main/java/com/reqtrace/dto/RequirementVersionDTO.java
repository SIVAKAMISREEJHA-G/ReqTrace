package com.reqtrace.dto;

import com.reqtrace.model.RequirementVersion;
import com.reqtrace.model.enums.Priority;
import com.reqtrace.model.enums.RequirementStatus;
import java.time.LocalDateTime;

public class RequirementVersionDTO {
    private Long id;
    private Long requirementId;
    private Integer versionNumber;
    private String title;
    private String description;
    private Priority priority;
    private RequirementStatus status;
    private String changeSummary;
    private String changedBy;
    private LocalDateTime changedAt;

    public static RequirementVersionDTO fromEntity(RequirementVersion rv) {
        RequirementVersionDTO dto = new RequirementVersionDTO();
        dto.setId(rv.getId());
        dto.setRequirementId(rv.getRequirement().getId());
        dto.setVersionNumber(rv.getVersionNumber());
        dto.setTitle(rv.getTitle());
        dto.setDescription(rv.getDescription());
        dto.setPriority(rv.getPriority());
        dto.setStatus(rv.getStatus());
        dto.setChangeSummary(rv.getChangeSummary());
        dto.setChangedBy(rv.getChangedBy().getUsername());
        dto.setChangedAt(rv.getChangedAt());
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getRequirementId() { return requirementId; }
    public void setRequirementId(Long requirementId) { this.requirementId = requirementId; }

    public Integer getVersionNumber() { return versionNumber; }
    public void setVersionNumber(Integer versionNumber) { this.versionNumber = versionNumber; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public RequirementStatus getStatus() { return status; }
    public void setStatus(RequirementStatus status) { this.status = status; }

    public String getChangeSummary() { return changeSummary; }
    public void setChangeSummary(String changeSummary) { this.changeSummary = changeSummary; }

    public String getChangedBy() { return changedBy; }
    public void setChangedBy(String changedBy) { this.changedBy = changedBy; }

    public LocalDateTime getChangedAt() { return changedAt; }
    public void setChangedAt(LocalDateTime changedAt) { this.changedAt = changedAt; }
}
