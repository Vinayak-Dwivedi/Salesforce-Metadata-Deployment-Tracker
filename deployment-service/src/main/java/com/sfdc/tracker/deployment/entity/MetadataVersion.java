package com.sfdc.tracker.deployment.entity;

import com.sfdc.tracker.deployment.enums.MetadataType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "metadata_versions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MetadataVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deployment_id", nullable = false)
    private Deployment deployment;

    @Column(name = "component_name", nullable = false)
    private String componentName;

    @Enumerated(EnumType.STRING)
    @Column(name = "component_type", nullable = false, length = 50)
    private MetadataType componentType;

    @Column(nullable = false)
    @Builder.Default
    private Integer version = 1;

    @Column(length = 64)
    private String checksum;

    @Column(name = "source_content_hash", length = 64)
    private String sourceContentHash;

    @Column(name = "previous_version_id")
    private UUID previousVersionId;

    @Column(length = 30)
    @Builder.Default
    private String status = "PENDING";

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
