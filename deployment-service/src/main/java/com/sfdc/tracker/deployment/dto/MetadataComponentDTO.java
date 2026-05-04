package com.sfdc.tracker.deployment.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MetadataComponentDTO {

    private UUID id;

    @NotBlank(message = "Component name is required")
    private String componentName;

    @NotBlank(message = "Component type is required")
    private String componentType;

    private Integer version;
    private String checksum;
    private String sourceContentHash;
    private UUID previousVersionId;
    private String status;
    private LocalDateTime createdAt;
}
