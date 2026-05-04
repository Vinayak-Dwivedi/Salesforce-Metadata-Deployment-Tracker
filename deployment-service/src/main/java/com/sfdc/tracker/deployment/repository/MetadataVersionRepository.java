package com.sfdc.tracker.deployment.repository;

import com.sfdc.tracker.deployment.entity.MetadataVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MetadataVersionRepository extends JpaRepository<MetadataVersion, UUID> {

    List<MetadataVersion> findByDeploymentIdOrderByCreatedAtDesc(UUID deploymentId);

    long countByDeploymentId(UUID deploymentId);
}
