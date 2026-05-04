package com.sfdc.tracker.audit.controller;

import com.sfdc.tracker.audit.dto.AuditLogRequest;
import com.sfdc.tracker.audit.dto.AuditLogResponse;
import com.sfdc.tracker.audit.service.AuditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/audit/logs")
@RequiredArgsConstructor
@Tag(name = "Audit Logs", description = "System audit logging endpoints")
public class AuditController {

    private final AuditService auditService;

    @PostMapping
    @Operation(summary = "Create audit log", description = "Creates a new audit log entry (internal service use)")
    public ResponseEntity<AuditLogResponse> createAuditLog(@RequestBody AuditLogRequest request) {
        AuditLogResponse response = auditService.createAuditLog(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List audit logs", description = "Returns paginated audit logs with optional filters (Admin only)")
    public ResponseEntity<Page<AuditLogResponse>> getAuditLogs(
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) String performedBy,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<AuditLogResponse> logs = auditService.getAuditLogs(
                action, entityType, performedBy, page, size);
        return ResponseEntity.ok(logs);
    }
}
