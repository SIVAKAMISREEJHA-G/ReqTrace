-- ReqTrace Normalized Database Schema (MySQL 8 & H2 MySQL Mode Compatible)

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_users_username UNIQUE (username),
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT chk_users_role CHECK (role IN ('ADMIN', 'ANALYST', 'TESTER')),
    INDEX idx_users_role (role)
);

CREATE TABLE IF NOT EXISTS projects (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_key VARCHAR(20) NOT NULL,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_projects_key UNIQUE (project_key),
    CONSTRAINT fk_projects_created_by FOREIGN KEY (created_by) REFERENCES users(id),
    INDEX idx_projects_created_by (created_by)
);

CREATE TABLE IF NOT EXISTS requirements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    req_code VARCHAR(20) NOT NULL,
    project_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    priority VARCHAR(20) NOT NULL,
    status VARCHAR(30) NOT NULL,
    current_version INT NOT NULL DEFAULT 1,
    created_by BIGINT NOT NULL,
    updated_by BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_requirements_code UNIQUE (req_code),
    CONSTRAINT fk_req_project FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    CONSTRAINT fk_req_created_by FOREIGN KEY (created_by) REFERENCES users(id),
    CONSTRAINT fk_req_updated_by FOREIGN KEY (updated_by) REFERENCES users(id),
    CONSTRAINT chk_req_priority CHECK (priority IN ('HIGH', 'MEDIUM', 'LOW')),
    CONSTRAINT chk_req_status CHECK (status IN ('DRAFT', 'UNDER_REVIEW', 'APPROVED', 'IMPLEMENTED', 'VERIFIED')),
    INDEX idx_req_project (project_id),
    INDEX idx_req_status (status),
    INDEX idx_req_priority (priority)
);

CREATE TABLE IF NOT EXISTS requirement_versions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    requirement_id BIGINT NOT NULL,
    version_number INT NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    priority VARCHAR(20) NOT NULL,
    status VARCHAR(30) NOT NULL,
    change_summary VARCHAR(255),
    changed_by BIGINT NOT NULL,
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_req_version UNIQUE (requirement_id, version_number),
    CONSTRAINT fk_rv_requirement FOREIGN KEY (requirement_id) REFERENCES requirements(id) ON DELETE CASCADE,
    CONSTRAINT fk_rv_changed_by FOREIGN KEY (changed_by) REFERENCES users(id),
    INDEX idx_rv_requirement (requirement_id)
);

CREATE TABLE IF NOT EXISTS clarifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    requirement_id BIGINT NOT NULL,
    question TEXT NOT NULL,
    answer TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    asked_by BIGINT NOT NULL,
    answered_by BIGINT,
    asked_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    answered_at TIMESTAMP NULL,
    CONSTRAINT fk_clar_requirement FOREIGN KEY (requirement_id) REFERENCES requirements(id) ON DELETE CASCADE,
    CONSTRAINT fk_clar_asked_by FOREIGN KEY (asked_by) REFERENCES users(id),
    CONSTRAINT fk_clar_answered_by FOREIGN KEY (answered_by) REFERENCES users(id),
    CONSTRAINT chk_clar_status CHECK (status IN ('OPEN', 'ANSWERED', 'CLOSED')),
    INDEX idx_clar_requirement (requirement_id),
    INDEX idx_clar_status (status)
);

CREATE TABLE IF NOT EXISTS test_cases (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tc_code VARCHAR(20) NOT NULL,
    project_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    steps TEXT NOT NULL,
    expected_result TEXT NOT NULL,
    result_status VARCHAR(20) NOT NULL DEFAULT 'NOT_RUN',
    created_by BIGINT NOT NULL,
    updated_by BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_tc_code UNIQUE (tc_code),
    CONSTRAINT fk_tc_project FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    CONSTRAINT fk_tc_created_by FOREIGN KEY (created_by) REFERENCES users(id),
    CONSTRAINT fk_tc_updated_by FOREIGN KEY (updated_by) REFERENCES users(id),
    CONSTRAINT chk_tc_result CHECK (result_status IN ('PASS', 'FAIL', 'NOT_RUN')),
    INDEX idx_tc_project (project_id),
    INDEX idx_tc_result (result_status)
);

CREATE TABLE IF NOT EXISTS requirement_test_map (
    requirement_id BIGINT NOT NULL,
    test_case_id BIGINT NOT NULL,
    PRIMARY KEY (requirement_id, test_case_id),
    CONSTRAINT fk_rtm_requirement FOREIGN KEY (requirement_id) REFERENCES requirements(id) ON DELETE CASCADE,
    CONSTRAINT fk_rtm_test_case FOREIGN KEY (test_case_id) REFERENCES test_cases(id) ON DELETE CASCADE,
    INDEX idx_rtm_test_case (test_case_id)
);

CREATE TABLE IF NOT EXISTS bugs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    bug_code VARCHAR(20) NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    severity VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    requirement_id BIGINT NOT NULL,
    test_case_id BIGINT,
    reported_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_bug_code UNIQUE (bug_code),
    CONSTRAINT fk_bug_requirement FOREIGN KEY (requirement_id) REFERENCES requirements(id) ON DELETE CASCADE,
    CONSTRAINT fk_bug_test_case FOREIGN KEY (test_case_id) REFERENCES test_cases(id) ON DELETE SET NULL,
    CONSTRAINT fk_bug_reported_by FOREIGN KEY (reported_by) REFERENCES users(id),
    CONSTRAINT chk_bug_severity CHECK (severity IN ('CRITICAL', 'HIGH', 'MEDIUM', 'LOW')),
    CONSTRAINT chk_bug_status CHECK (status IN ('OPEN', 'FIXED', 'CLOSED')),
    INDEX idx_bug_requirement (requirement_id),
    INDEX idx_bug_test_case (test_case_id),
    INDEX idx_bug_status (status)
);

CREATE TABLE IF NOT EXISTS audit_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    entity_type VARCHAR(50) NOT NULL,
    entity_id BIGINT NOT NULL,
    entity_code VARCHAR(50),
    action VARCHAR(50) NOT NULL,
    details TEXT NOT NULL,
    performed_by VARCHAR(50) NOT NULL,
    performed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_audit_entity (entity_type, entity_id),
    INDEX idx_audit_performed_at (performed_at)
);
