package com.sfdc.tracker.deployment.repository;

import com.sfdc.tracker.deployment.entity.Deployment;
import com.sfdc.tracker.deployment.enums.DeploymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface DeploymentRepository extends JpaRepository<Deployment, UUID> {

    Page<Deployment> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Page<Deployment> findByStatus(DeploymentStatus status, Pageable pageable);

    Page<Deployment> findByDeployedBy(String deployedBy, Pageable pageable);

    @Query("SELECT d FROM Deployment d WHERE " +
            "(:status IS NULL OR d.status = :status) AND " +
            "(:deployedBy IS NULL OR d.deployedBy = :deployedBy) AND " +
            "(:search IS NULL OR LOWER(d.name) LIKE LOWER(CONCAT('%', :search, '%')))" +
            " ORDER BY d.createdAt DESC")
    Page<Deployment> findWithFilters(
            @Param("status") DeploymentStatus status,
            @Param("deployedBy") String deployedBy,
            @Param("search") String search,
            Pageable pageable);

    @Query("SELECT COUNT(d) FROM Deployment d WHERE d.status = :status")
    long countByStatus(@Param("status") DeploymentStatus status);
}
