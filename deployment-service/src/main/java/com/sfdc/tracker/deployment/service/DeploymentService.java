package com.sfdc.tracker.deployment.service;

import com.sfdc.tracker.deployment.dto.*;
import com.sfdc.tracker.deployment.entity.Deployment;
import com.sfdc.tracker.deployment.entity.MetadataVersion;
import com.sfdc.tracker.deployment.enums.DeploymentStatus;
import com.sfdc.tracker.deployment.enums.Environment;
import com.sfdc.tracker.deployment.enums.MetadataType;
import com.sfdc.tracker.deployment.repository.DeploymentRepository;
import com.sfdc.tracker.deployment.repository.MetadataVersionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeploymentService {

    private final DeploymentRepository deploymentRepository;
    private final MetadataVersionRepository metadataVersionRepository;
    private final RestTemplate restTemplate;

    @Value("${services.audit-url}")
    private String auditServiceUrl;

    @Value("${services.notification-url}")
    private String notificationServiceUrl;

    @Transactional
    public DeploymentResponse createDeployment(DeploymentRequest request, String deployedBy) {
        Deployment deployment = Deployment.builder()
                .name(request.getName())
                .description(request.getDescription())
                .sourceOrg(request.getSourceOrg())
                .targetOrg(request.getTargetOrg())
                .sourceEnvironment(Environment.valueOf(request.getSourceEnvironment()))
                .targetEnvironment(Environment.valueOf(request.getTargetEnvironment()))
                .status(DeploymentStatus.PENDING)
                .deployedBy(deployedBy)
                .componentCount(request.getComponents() != null ? request.getComponents().size() : 0)
                .build();

        deployment = deploymentRepository.save(deployment);

        // Save metadata components
        if (request.getComponents() != null && !request.getComponents().isEmpty()) {
            final Deployment savedDeployment = deployment;
            List<MetadataVersion> versions = request.getComponents().stream()
                    .map(comp -> MetadataVersion.builder()
                            .deployment(savedDeployment)
                            .componentName(comp.getComponentName())
                            .componentType(MetadataType.valueOf(comp.getComponentType()))
                            .version(comp.getVersion() != null ? comp.getVersion() : 1)
                            .checksum(comp.getChecksum())
                            .sourceContentHash(comp.getSourceContentHash())
                            .previousVersionId(comp.getPreviousVersionId())
                            .status("PENDING")
                            .build())
                    .collect(Collectors.toList());

            metadataVersionRepository.saveAll(versions);
        }

        // Notify audit service
        notifyAuditService("DEPLOY", "DEPLOYMENT", deployment.getId().toString(),
                deployedBy, "Deployment created: " + deployment.getName());

        // Notify notification service
        notifyNotificationService(deployedBy, "DEPLOYMENT_CREATED",
                "Deployment Created", "Deployment '" + deployment.getName() + "' has been created.",
                deployment.getId().toString());

        return toResponse(deployment);
    }

    public Page<DeploymentResponse> getDeployments(String status, String deployedBy,
                                                    String search, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        DeploymentStatus deploymentStatus = null;

        if (status != null && !status.isBlank()) {
            try {
                deploymentStatus = DeploymentStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                // Ignore invalid status
            }
        }

        Page<Deployment> deployments = deploymentRepository.findWithFilters(
                deploymentStatus, deployedBy, search, pageable);

        return deployments.map(this::toResponse);
    }

    public DeploymentResponse getDeploymentById(UUID id) {
        Deployment deployment = deploymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Deployment not found: " + id));
        DeploymentResponse response = toResponse(deployment);

        // Load metadata versions
        List<MetadataVersion> versions = metadataVersionRepository
                .findByDeploymentIdOrderByCreatedAtDesc(id);
        response.setComponents(versions.stream().map(this::toComponentDTO).collect(Collectors.toList()));

        return response;
    }

    @Transactional
    public DeploymentResponse updateStatus(UUID id, StatusUpdateRequest request, String username) {
        Deployment deployment = deploymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Deployment not found: " + id));

        DeploymentStatus newStatus = DeploymentStatus.valueOf(request.getStatus().toUpperCase());
        DeploymentStatus oldStatus = deployment.getStatus();

        deployment.setStatus(newStatus);

        if (newStatus == DeploymentStatus.IN_PROGRESS && deployment.getStartedAt() == null) {
            deployment.setStartedAt(LocalDateTime.now());
        }

        if (newStatus == DeploymentStatus.SUCCESS || newStatus == DeploymentStatus.FAILED) {
            deployment.setCompletedAt(LocalDateTime.now());
        }

        if (newStatus == DeploymentStatus.FAILED && request.getErrorMessage() != null) {
            deployment.setErrorMessage(request.getErrorMessage());
        }

        deployment = deploymentRepository.save(deployment);

        // Notify audit service
        notifyAuditService("STATUS_CHANGE", "DEPLOYMENT", deployment.getId().toString(),
                username, "Status changed from " + oldStatus + " to " + newStatus);

        // Notify notification service
        String notifType = newStatus == DeploymentStatus.SUCCESS ? "DEPLOYMENT_SUCCESS" : "DEPLOYMENT_FAILED";
        notifyNotificationService(deployment.getDeployedBy(), notifType,
                "Deployment " + newStatus, "Deployment '" + deployment.getName() + "' is now " + newStatus,
                deployment.getId().toString());

        return toResponse(deployment);
    }

    @Transactional
    public DeploymentResponse rollbackDeployment(UUID id, String username) {
        Deployment deployment = deploymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Deployment not found: " + id));

        if (deployment.getStatus() != DeploymentStatus.SUCCESS &&
                deployment.getStatus() != DeploymentStatus.FAILED) {
            throw new RuntimeException("Can only rollback completed or failed deployments");
        }

        deployment.setStatus(DeploymentStatus.ROLLBACK);
        deployment.setRollbackVersion("v" + System.currentTimeMillis());
        deployment.setCompletedAt(LocalDateTime.now());

        deployment = deploymentRepository.save(deployment);

        // Notify audit service
        notifyAuditService("ROLLBACK", "DEPLOYMENT", deployment.getId().toString(),
                username, "Deployment rolled back: " + deployment.getName());

        // Notify notification service
        notifyNotificationService(deployment.getDeployedBy(), "ROLLBACK_INITIATED",
                "Deployment Rolled Back",
                "Deployment '" + deployment.getName() + "' has been rolled back by " + username,
                deployment.getId().toString());

        return toResponse(deployment);
    }

    public List<MetadataComponentDTO> getMetadataVersions(UUID deploymentId) {
        // Verify deployment exists
        deploymentRepository.findById(deploymentId)
                .orElseThrow(() -> new RuntimeException("Deployment not found: " + deploymentId));

        List<MetadataVersion> versions = metadataVersionRepository
                .findByDeploymentIdOrderByCreatedAtDesc(deploymentId);

        return versions.stream().map(this::toComponentDTO).collect(Collectors.toList());
    }

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", deploymentRepository.count());
        stats.put("pending", deploymentRepository.countByStatus(DeploymentStatus.PENDING));
        stats.put("inProgress", deploymentRepository.countByStatus(DeploymentStatus.IN_PROGRESS));
        stats.put("success", deploymentRepository.countByStatus(DeploymentStatus.SUCCESS));
        stats.put("failed", deploymentRepository.countByStatus(DeploymentStatus.FAILED));
        stats.put("rollback", deploymentRepository.countByStatus(DeploymentStatus.ROLLBACK));

        long total = (long) stats.get("total");
        long success = (long) stats.get("success");
        stats.put("successRate", total > 0 ? Math.round((double) success / total * 100) : 0);

        return stats;
    }

    // --- Inter-service communication (fire-and-forget) ---

    private void notifyAuditService(String action, String entityType, String entityId,
                                     String performedBy, String details) {
        try {
            Map<String, Object> auditLog = new HashMap<>();
            auditLog.put("action", action);
            auditLog.put("entityType", entityType);
            auditLog.put("entityId", entityId);
            auditLog.put("performedBy", performedBy);
            auditLog.put("details", Map.of("message", details));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(auditLog, headers);

            restTemplate.postForEntity(auditServiceUrl + "/api/audit/logs", request, String.class);
        } catch (Exception e) {
            log.warn("Failed to notify audit service: {}", e.getMessage());
        }
    }

    private void notifyNotificationService(String userId, String type, String title,
                                            String message, String referenceId) {
        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("userId", userId);
            notification.put("type", type);
            notification.put("title", title);
            notification.put("message", message);
            notification.put("referenceId", referenceId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(notification, headers);

            restTemplate.postForEntity(notificationServiceUrl + "/api/notifications", request, String.class);
        } catch (Exception e) {
            log.warn("Failed to notify notification service: {}", e.getMessage());
        }
    }

    // --- Mappers ---

    private DeploymentResponse toResponse(Deployment d) {
        return DeploymentResponse.builder()
                .id(d.getId())
                .name(d.getName())
                .description(d.getDescription())
                .sourceOrg(d.getSourceOrg())
                .targetOrg(d.getTargetOrg())
                .sourceEnvironment(d.getSourceEnvironment().name())
                .targetEnvironment(d.getTargetEnvironment().name())
                .status(d.getStatus().name())
                .deployedBy(d.getDeployedBy())
                .startedAt(d.getStartedAt())
                .completedAt(d.getCompletedAt())
                .errorMessage(d.getErrorMessage())
                .rollbackVersion(d.getRollbackVersion())
                .componentCount(d.getComponentCount())
                .createdAt(d.getCreatedAt())
                .updatedAt(d.getUpdatedAt())
                .build();
    }

    private MetadataComponentDTO toComponentDTO(MetadataVersion v) {
        return MetadataComponentDTO.builder()
                .id(v.getId())
                .componentName(v.getComponentName())
                .componentType(v.getComponentType().name())
                .version(v.getVersion())
                .checksum(v.getChecksum())
                .sourceContentHash(v.getSourceContentHash())
                .previousVersionId(v.getPreviousVersionId())
                .status(v.getStatus())
                .createdAt(v.getCreatedAt())
                .build();
    }
}
