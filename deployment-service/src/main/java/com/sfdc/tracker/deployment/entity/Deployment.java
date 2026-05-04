package com.sfdc.tracker.deployment.entity;

import com.sfdc.tracker.deployment.enums.DeploymentStatus;
import com.sfdc.tracker.deployment.enums.Environment;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "deployments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Deployment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "source_org", nullable = false, length = 100)
    private String sourceOrg;

    @Column(name = "target_org", nullable = false, length = 100)
    private String targetOrg;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_environment", nullable = false, length = 50)
    private Environment sourceEnvironment;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_environment", nullable = false, length = 50)
    private Environment targetEnvironment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private DeploymentStatus status = DeploymentStatus.PENDING;

    @Column(name = "deployed_by", nullable = false, length = 100)
    private String deployedBy;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "rollback_version", length = 50)
    private String rollbackVersion;

    @Column(name = "component_count")
    @Builder.Default
    private Integer componentCount = 0;

    @OneToMany(mappedBy = "deployment", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<MetadataVersion> metadataVersions = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
