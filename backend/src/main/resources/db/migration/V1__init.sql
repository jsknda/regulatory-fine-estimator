CREATE TABLE app_user (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(40) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE regulatory_fine (
    id BIGSERIAL PRIMARY KEY,
    company_name VARCHAR(180) NOT NULL,
    regulation VARCHAR(120) NOT NULL,
    jurisdiction VARCHAR(120) NOT NULL,
    violation_type VARCHAR(160) NOT NULL,
    severity VARCHAR(30) NOT NULL,
    incident_date DATE NOT NULL,
    annual_revenue NUMERIC(15,2) NOT NULL,
    affected_records INTEGER NOT NULL,
    repeat_offense BOOLEAN NOT NULL DEFAULT FALSE,
    cooperation_level VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL,
    estimated_fine_min NUMERIC(15,2) NOT NULL,
    estimated_fine_max NUMERIC(15,2) NOT NULL,
    risk_score INTEGER NOT NULL,
    ai_description TEXT,
    ai_recommendations TEXT,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_by VARCHAR(160) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE audit_log (
    id BIGSERIAL PRIMARY KEY,
    actor VARCHAR(160) NOT NULL,
    action VARCHAR(80) NOT NULL,
    entity_type VARCHAR(80) NOT NULL,
    entity_id BIGINT,
    details TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_fine_status ON regulatory_fine(status);
CREATE INDEX idx_fine_regulation ON regulatory_fine(regulation);
CREATE INDEX idx_fine_company_name ON regulatory_fine(company_name);
CREATE INDEX idx_audit_created_at ON audit_log(created_at);

