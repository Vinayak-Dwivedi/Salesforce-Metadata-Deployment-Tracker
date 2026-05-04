package com.sfdc.tracker.deployment.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeploymentRequest {

    @NotBlank(message = "Deployment name is required")
    private String name;

    private String description;

    @NotBlank(message = "Source org is required")
    private String sourceOrg;

    @NotBlank(message = "Target org is required")
    private String targetOrg;

    @NotNull(message = "Source environment is required")
    private String sourceEnvironment;

    @NotNull(message = "Target environment is required")
    private String targetEnvironment;

    @Valid
    private List<MetadataComponentDTO> components;
}
