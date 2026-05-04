package com.sfdc.tracker.deployment.controller;

import com.sfdc.tracker.deployment.dto.*;
import com.sfdc.tracker.deployment.service.DeploymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/deployments")
@RequiredArgsConstructor
@Tag(name = "Deployments", description = "Salesforce Metadata Deployment Management endpoints")
public class DeploymentController {

    private final DeploymentService deploymentService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DEVELOPER')")
    @Operation(summary = "Create deployment", description = "Creates a new metadata deployment with components")
    public ResponseEntity<DeploymentResponse> createDeployment(
            @Valid @RequestBody DeploymentRequest request,
            Authentication authentication) {
        DeploymentResponse response = deploymentService.createDeployment(
                request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "List deployments", description = "Returns paginated list of deployments with optional filters")
    public ResponseEntity<Page<DeploymentResponse>> getDeployments(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String deployedBy,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<DeploymentResponse> deployments = deploymentService.getDeployments(
                status, deployedBy, search, page, size);
        return ResponseEntity.ok(deployments);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get deployment", description = "Returns a specific deployment with all metadata components")
    public ResponseEntity<DeploymentResponse> getDeploymentById(@PathVariable UUID id) {
        DeploymentResponse response = deploymentService.getDeploymentById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'DEVELOPER')")
    @Operation(summary = "Update deployment status", description = "Updates the status of a deployment")
    public ResponseEntity<DeploymentResponse> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody StatusUpdateRequest request,
            Authentication authentication) {
        DeploymentResponse response = deploymentService.updateStatus(
                id, request, authentication.getName());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/rollback")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Rollback deployment", description = "Triggers a rollback for a completed/failed deployment")
    public ResponseEntity<DeploymentResponse> rollbackDeployment(
            @PathVariable UUID id,
            Authentication authentication) {
        DeploymentResponse response = deploymentService.rollbackDeployment(
                id, authentication.getName());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/versions")
    @Operation(summary = "Get metadata versions", description = "Returns all metadata component versions for a deployment")
    public ResponseEntity<List<MetadataComponentDTO>> getMetadataVersions(@PathVariable UUID id) {
        List<MetadataComponentDTO> versions = deploymentService.getMetadataVersions(id);
        return ResponseEntity.ok(versions);
    }

    @GetMapping("/stats")
    @Operation(summary = "Get deployment statistics", description = "Returns deployment counts and success rate")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = deploymentService.getStats();
        return ResponseEntity.ok(stats);
    }
}
