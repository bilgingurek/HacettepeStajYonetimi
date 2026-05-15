package com.pluribus.iwms.common.audit.service;

import com.pluribus.iwms.common.audit.entity.AuditLog;
import com.pluribus.iwms.common.audit.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private static final Logger AUDIT_LOGGER = LoggerFactory.getLogger("AUDIT_LOGS");

    @Async
    public void log(AuditLog auditLog) {
        try {
            // Save to DB
            auditLogRepository.save(auditLog);

            // Log to file via SLF4J
            String fileLogEntry = String.format("[%s] [%s] [%s] [%s] %s | Payload: %s",
                auditLog.getStatus(),
                auditLog.getActionType(),
                auditLog.getTargetEntity() != null ? auditLog.getTargetEntity() : "N/A",
                auditLog.getEmail() != null ? auditLog.getEmail() : "ANONYMOUS",
                auditLog.getDetails() != null ? auditLog.getDetails() : "",
                auditLog.getPayload() != null ? auditLog.getPayload() : "[]"
            );
            
            if ("SUCCESS".equals(auditLog.getStatus())) {
                AUDIT_LOGGER.info(fileLogEntry);
            } else {
                AUDIT_LOGGER.error(fileLogEntry);
            }
        } catch (Exception e) {
            log.error("Failed to save audit log", e);
        }
    }

    public List<AuditLog> getAllLogs() {
        return auditLogRepository.findAllByOrderByCreatedAtDesc();
    }
}
