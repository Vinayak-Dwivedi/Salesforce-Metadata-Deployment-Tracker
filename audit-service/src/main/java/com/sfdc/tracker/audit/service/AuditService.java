package com.sfdc.tracker.audit.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sfdc.tracker.audit.dto.AuditLogRequest;
import com.sfdc.tracker.audit.dto.AuditLogResponse;
import com.sfdc.tracker.audit.entity.AuditLog;
import com.sfdc.tracker.audit.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public AuditLogResponse createAuditLog(AuditLogRequest request) {
        String detailsJson = null;
        try {
            if (request.getDetails() != null) {
                detailsJson = objectMapper.writeValueAsString(request.getDetails());
            }
        } catch (Exception e) {
            log.warn("Failed to serialize audit details: {}", e.getMessage());
        }

        AuditLog auditLog = AuditLog.builder()
                .action(request.getAction())
                .entityType(request.getEntityType())
                .entityId(request.getEntityId())
                .performedBy(request.getPerformedBy())
                .details(detailsJson)
                .ipAddress(request.getIpAddress())
                .build();

        auditLog = auditLogRepository.save(auditLog);
        return toResponse(auditLog);
    }

    public Page<AuditLogResponse> getAuditLogs(String action, String entityType,
                                                 String performedBy, int page, int size) {
        Page<AuditLog> logs = auditLogRepository.findWithFilters(
                action, entityType, performedBy, PageRequest.of(page, size));
        return logs.map(this::toResponse);
    }

    private AuditLogResponse toResponse(AuditLog log) {
        return AuditLogResponse.builder()
                .id(log.getId())
                .action(log.getAction())
                .entityType(log.getEntityType())
                .entityId(log.getEntityId())
                .performedBy(log.getPerformedBy())
                .details(log.getDetails())
                .ipAddress(log.getIpAddress())
                .timestamp(log.getTimestamp())
                .build();
    }
}
