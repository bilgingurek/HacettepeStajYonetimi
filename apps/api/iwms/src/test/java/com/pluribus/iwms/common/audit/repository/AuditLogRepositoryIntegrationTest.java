package com.pluribus.iwms.common.audit.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import com.pluribus.iwms.common.audit.entity.AuditLog;

@DataJpaTest
@ActiveProfiles("test")
class AuditLogRepositoryIntegrationTest {

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Test
    void findAllByOrderByCreatedAtDesc_ShouldReturnLogsInCorrectOrder() {
        // Given
        AuditLog oldLog = AuditLog.builder()
                .email("old@test.com")
                .actionType("AUTH")
                .status("SUCCESS")
                .createdAt(LocalDateTime.now().minusDays(1))
                .build();

        AuditLog newLog = AuditLog.builder()
                .email("new@test.com")
                .actionType("CREATE")
                .status("SUCCESS")
                .createdAt(LocalDateTime.now())
                .build();

        auditLogRepository.save(oldLog);
        auditLogRepository.save(newLog);

        // When
        List<AuditLog> logs = auditLogRepository.findAllByOrderByCreatedAtDesc();

        // Then
        assertThat(logs).hasSizeGreaterThanOrEqualTo(2);
        assertThat(logs.get(0).getEmail()).isEqualTo("new@test.com");
        assertThat(logs.get(1).getEmail()).isEqualTo("old@test.com");
    }
}
