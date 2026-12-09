package com.reqtrace.repository;

import com.reqtrace.model.Clarification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClarificationRepository extends JpaRepository<Clarification, Long> {
    List<Clarification> findByRequirementIdOrderByAskedAtAsc(Long requirementId);
    long countByRequirementIdAndStatus(Long requirementId, com.reqtrace.model.enums.ClarificationStatus status);
}
