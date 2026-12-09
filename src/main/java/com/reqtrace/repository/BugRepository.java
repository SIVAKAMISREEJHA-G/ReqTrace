package com.reqtrace.repository;

import com.reqtrace.model.Bug;
import com.reqtrace.model.enums.BugSeverity;
import com.reqtrace.model.enums.BugStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BugRepository extends JpaRepository<Bug, Long> {

    @Query("SELECT b FROM Bug b JOIN FETCH b.requirement r LEFT JOIN FETCH b.testCase tc " +
           "WHERE (:projectId IS NULL OR r.project.id = :projectId) " +
           "AND (:status IS NULL OR b.status = :status) " +
           "AND (:severity IS NULL OR b.severity = :severity) " +
           "ORDER BY b.id DESC")
    List<Bug> searchBugs(@Param("projectId") Long projectId,
                         @Param("status") BugStatus status,
                         @Param("severity") BugSeverity severity);

    List<Bug> findByRequirementIdOrderByCreatedAtDesc(Long requirementId);

    long countByRequirementIdAndStatus(Long requirementId, BugStatus status);

    @Query("SELECT MAX(b.bugCode) FROM Bug b")
    String findMaxBugCode();

    @Query("SELECT COUNT(b) FROM Bug b WHERE b.status = :status " +
           "AND (:projectId IS NULL OR b.requirement.project.id = :projectId)")
    long countByStatusAndProject(@Param("projectId") Long projectId, @Param("status") BugStatus status);
}
