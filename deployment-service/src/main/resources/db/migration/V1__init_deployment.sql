-- Deployment Service Schema Migration V1
-- Creates deployments and metadata_versions tables

CREATE TABLE IF NOT EXISTS deployments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    description TEXT,
    source_org VARCHAR(100) NOT NULL,
    target_org VARCHAR(100) NOT NULL,
    source_environment VARCHAR(50) NOT NULL,
    target_environment VARCHAR(50) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    deployed_by VARCHAR(100) NOT NULL,
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    error_message TEXT,
    rollback_version VARCHAR(50),
    component_count INTEGER DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS metadata_versions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    deployment_id UUID NOT NULL REFERENCES deployments(id) ON DELETE CASCADE,
    component_name VARCHAR(255) NOT NULL,
    component_type VARCHAR(50) NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    checksum VARCHAR(64),
    source_content_hash VARCHAR(64),
    previous_version_id UUID,
    status VARCHAR(30) DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Performance indexes
CREATE INDEX idx_deployments_status ON deployments(status);
CREATE INDEX idx_deployments_deployed_by ON deployments(deployed_by);
CREATE INDEX idx_deployments_created_at ON deployments(created_at DESC);
CREATE INDEX idx_deployments_source_org ON deployments(source_org);
CREATE INDEX idx_deployments_target_org ON deployments(target_org);
CREATE INDEX idx_metadata_versions_deployment ON metadata_versions(deployment_id);
CREATE INDEX idx_metadata_versions_type ON metadata_versions(component_type);
CREATE INDEX idx_metadata_versions_name ON metadata_versions(component_name);
