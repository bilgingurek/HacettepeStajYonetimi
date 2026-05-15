package com.pluribus.iwms.common.audit.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pluribus.iwms.common.audit.entity.AuditLog;
import com.pluribus.iwms.common.audit.repository.AuditLogRepository;

@ExtendWith(MockitoExtension.class)
class AuditLogServiceTest {

    @Mock
    private AuditLogRepository auditLogRepository;

    @InjectMocks
    private AuditLogService auditLogService;

    private AuditLog sampleLog;

    @BeforeEach
    void setUp() {
        sampleLog = AuditLog.builder()
                .id(1L)
                .email("admin@cs.edu")
                .actionType("AUTH")
                .targetEntity("USER")
                .status("SUCCESS")
                .details("User authentication event")
                .payload("[]")
                .ipAddress("127.0.0.1")
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void log_ShouldSaveToRepository() {
        // When
        auditLogService.log(sampleLog);

        // Then
        verify(auditLogRepository, times(1)).save(sampleLog);
    }

    @Test
    void log_ShouldHandleRepositoryExceptionSilently() {
        // Given
        doThrow(new RuntimeException("DB Error")).when(auditLogRepository).save(any());

        // When & Then (Should not throw exception because of try-catch in service)
        assertDoesNotThrow(() -> auditLogService.log(sampleLog));
        verify(auditLogRepository, times(1)).save(sampleLog);
    }

    @Test
    void getAllLogs_ShouldReturnSortedLogs() {
        // Given
        List<AuditLog> expectedLogs = List.of(sampleLog);
        when(auditLogRepository.findAllByOrderByCreatedAtDesc()).thenReturn(expectedLogs);

        // When
        List<AuditLog> actualLogs = auditLogService.getAllLogs();

        // Then
        assertEquals(1, actualLogs.size());
        assertEquals("admin@cs.edu", actualLogs.get(0).getEmail());
        verify(auditLogRepository, times(1)).findAllByOrderByCreatedAtDesc();
    }
}
