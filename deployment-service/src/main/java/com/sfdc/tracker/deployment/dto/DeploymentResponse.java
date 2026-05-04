package com.sfdc.tracker.deployment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeploymentResponse {

    private UUID id;
    private String name;
    private String description;
    private String sourceOrg;
    private String targetOrg;
    private String sourceEnvironment;
    private String targetEnvironment;
    private String status;
    private String deployedBy;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private String errorMessage;
    private String rollbackVersion;
    private Integer componentCount;
    private List<MetadataComponentDTO> components;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
