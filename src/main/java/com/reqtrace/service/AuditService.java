package com.reqtrace.service;

import com.reqtrace.model.AuditLog;
import com.reqtrace.repository.AuditLogRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(String entityType, Long entityId, String entityCode, String action, String details) {
        log(entityType, entityId, entityCode, action, details, getCurrentUsername());
    }

    public void log(String entityType, Long entityId, String entityCode, String action, String details, String performedBy) {
        AuditLog entry = new AuditLog();
        entry.setEntityType(entityType);
        entry.setEntityId(entityId != null ? entityId : 0L);
        entry.setEntityCode(entityCode);
        entry.setAction(action);
        entry.setDetails(details);
        entry.setPerformedBy(performedBy != null ? performedBy : "system");
        auditLogRepository.save(entry);
    }

    public List<AuditLog> findAll(String entityType) {
        if (entityType != null && !entityType.isBlank()) {
            return auditLogRepository.findByEntityTypeIgnoreCaseOrderByPerformedAtDescIdDesc(entityType.trim());
        }
        return auditLogRepository.findAllByOrderByPerformedAtDescIdDesc();
    }

    public String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            return auth.getName();
        }
        return "system";
    }
}
