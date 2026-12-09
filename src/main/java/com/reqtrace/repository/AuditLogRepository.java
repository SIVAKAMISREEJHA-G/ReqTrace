package com.reqtrace.repository;

import com.reqtrace.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findAllByOrderByPerformedAtDescIdDesc();
    List<AuditLog> findByEntityTypeIgnoreCaseOrderByPerformedAtDescIdDesc(String entityType);
    List<AuditLog> findByPerformedByIgnoreCaseOrderByPerformedAtDescIdDesc(String performedBy);
}
