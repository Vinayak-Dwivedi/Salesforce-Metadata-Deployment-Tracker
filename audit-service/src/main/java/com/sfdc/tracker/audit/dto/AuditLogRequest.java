package com.sfdc.tracker.audit.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogRequest {

    private String action;
    private String entityType;
    private String entityId;
    private String performedBy;
    private Map<String, Object> details;
    private String ipAddress;
}
