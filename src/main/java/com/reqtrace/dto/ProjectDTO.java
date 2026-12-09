package com.reqtrace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public class ProjectDTO {
    private Long id;

    @NotBlank(message = "Project key is required")
    @Size(min = 2, max = 20, message = "Project key must be 2-20 characters")
    @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "Project key may only contain letters, digits, hyphens, and underscores")
    private String projectKey;

    @NotBlank(message = "Project name is required")
    @Size(max = 150, message = "Project name must not exceed 150 characters")
    private String name;

    private String description;
    private String createdBy;
    private LocalDateTime createdAt;
    private long requirementCount;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getProjectKey() { return projectKey; }
    public void setProjectKey(String projectKey) { this.projectKey = projectKey; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public long getRequirementCount() { return requirementCount; }
    public void setRequirementCount(long requirementCount) { this.requirementCount = requirementCount; }
}
