package com.reqtrace.dto;

import com.reqtrace.model.Clarification;
import com.reqtrace.model.enums.ClarificationStatus;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

public class ClarificationDTO {
    private Long id;
    private Long requirementId;
    private String reqCode;

    @NotBlank(message = "Question is required")
    private String question;

    private String answer;
    private ClarificationStatus status;
    private String askedBy;
    private String answeredBy;
    private LocalDateTime askedAt;
    private LocalDateTime answeredAt;

    public static ClarificationDTO fromEntity(Clarification c) {
        ClarificationDTO dto = new ClarificationDTO();
        dto.setId(c.getId());
        dto.setRequirementId(c.getRequirement().getId());
        dto.setReqCode(c.getRequirement().getReqCode());
        dto.setQuestion(c.getQuestion());
        dto.setAnswer(c.getAnswer());
        dto.setStatus(c.getStatus());
        dto.setAskedBy(c.getAskedBy().getUsername());
        dto.setAnsweredBy(c.getAnsweredBy() != null ? c.getAnsweredBy().getUsername() : null);
        dto.setAskedAt(c.getAskedAt());
        dto.setAnsweredAt(c.getAnsweredAt());
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getRequirementId() { return requirementId; }
    public void setRequirementId(Long requirementId) { this.requirementId = requirementId; }

    public String getReqCode() { return reqCode; }
    public void setReqCode(String reqCode) { this.reqCode = reqCode; }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }

    public ClarificationStatus getStatus() { return status; }
    public void setStatus(ClarificationStatus status) { this.status = status; }

    public String getAskedBy() { return askedBy; }
    public void setAskedBy(String askedBy) { this.askedBy = askedBy; }

    public String getAnsweredBy() { return answeredBy; }
    public void setAnsweredBy(String answeredBy) { this.answeredBy = answeredBy; }

    public LocalDateTime getAskedAt() { return askedAt; }
    public void setAskedAt(LocalDateTime askedAt) { this.askedAt = askedAt; }

    public LocalDateTime getAnsweredAt() { return answeredAt; }
    public void setAnsweredAt(LocalDateTime answeredAt) { this.answeredAt = answeredAt; }
}
