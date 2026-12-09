package com.reqtrace.repository;

import com.reqtrace.model.TestCase;
import com.reqtrace.model.enums.TestResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TestCaseRepository extends JpaRepository<TestCase, Long> {

    @Query("SELECT tc FROM TestCase tc LEFT JOIN FETCH tc.project " +
           "WHERE (:projectId IS NULL OR tc.project.id = :projectId) " +
           "AND (:resultStatus IS NULL OR tc.resultStatus = :resultStatus) " +
           "ORDER BY tc.id ASC")
    List<TestCase> searchTestCases(@Param("projectId") Long projectId,
                                   @Param("resultStatus") TestResult resultStatus);

    @Query("SELECT MAX(tc.tcCode) FROM TestCase tc")
    String findMaxTcCode();

    @Query("SELECT tc.resultStatus, COUNT(tc) FROM TestCase tc " +
           "WHERE (:projectId IS NULL OR tc.project.id = :projectId) " +
           "GROUP BY tc.resultStatus")
    List<Object[]> countGroupedByResult(@Param("projectId") Long projectId);

    @Query("SELECT COUNT(tc) FROM TestCase tc WHERE (:projectId IS NULL OR tc.project.id = :projectId)")
    long countTotalTestCases(@Param("projectId") Long projectId);

    @Query("SELECT COUNT(tc) FROM TestCase tc WHERE tc.resultStatus = :status " +
           "AND (:projectId IS NULL OR tc.project.id = :projectId)")
    long countByResultStatus(@Param("projectId") Long projectId, @Param("status") TestResult status);
}
