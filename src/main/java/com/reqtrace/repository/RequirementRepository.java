package com.reqtrace.repository;

import com.reqtrace.model.Requirement;
import com.reqtrace.model.enums.Priority;
import com.reqtrace.model.enums.RequirementStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RequirementRepository extends JpaRepository<Requirement, Long> {

    Optional<Requirement> findByReqCode(String reqCode);

    @Query("SELECT r FROM Requirement r " +
           "WHERE (:projectId IS NULL OR r.project.id = :projectId) " +
           "AND (:status IS NULL OR r.status = :status) " +
           "AND (:priority IS NULL OR r.priority = :priority) " +
           "AND (:keyword IS NULL OR :keyword = '' OR " +
           "     LOWER(r.reqCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "     LOWER(r.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "     LOWER(r.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY r.id ASC")
    List<Requirement> searchRequirements(@Param("projectId") Long projectId,
                                         @Param("status") RequirementStatus status,
                                         @Param("priority") Priority priority,
                                         @Param("keyword") String keyword);

    @Query("SELECT MAX(r.reqCode) FROM Requirement r")
    String findMaxReqCode();

    long countByProjectId(Long projectId);

    @Query("SELECT COUNT(DISTINCT r.id) FROM Requirement r JOIN r.testCases tc " +
           "WHERE (:projectId IS NULL OR r.project.id = :projectId)")
    long countCoveredRequirements(@Param("projectId") Long projectId);

    @Query("SELECT COUNT(r.id) FROM Requirement r " +
           "WHERE (:projectId IS NULL OR r.project.id = :projectId)")
    long countTotalRequirements(@Param("projectId") Long projectId);

    @Query("SELECT r FROM Requirement r WHERE r.testCases IS EMPTY " +
           "AND (:projectId IS NULL OR r.project.id = :projectId) " +
           "ORDER BY r.id ASC")
    List<Requirement> findUncoveredRequirements(@Param("projectId") Long projectId);

    @Query("SELECT r.status, COUNT(r) FROM Requirement r " +
           "WHERE (:projectId IS NULL OR r.project.id = :projectId) " +
           "GROUP BY r.status")
    List<Object[]> countGroupedByStatus(@Param("projectId") Long projectId);

    @Query("SELECT r FROM Requirement r LEFT JOIN FETCH r.testCases LEFT JOIN FETCH r.project " +
           "WHERE (:projectId IS NULL OR r.project.id = :projectId) " +
           "ORDER BY r.id ASC")
    List<Requirement> findAllWithTestCases(@Param("projectId") Long projectId);
}
