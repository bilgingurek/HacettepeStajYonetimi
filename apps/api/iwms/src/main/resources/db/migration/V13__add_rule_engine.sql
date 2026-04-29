-- ============================================================
-- V13: Rule Engine — rule_configs + rule_violations
-- ============================================================

CREATE TABLE rule_configs (
    id              BIGSERIAL    NOT NULL,
    rule_code       VARCHAR(100) NOT NULL,
    parameter_key   VARCHAR(100) NOT NULL,
    parameter_value VARCHAR(500) NOT NULL,
    value_type      VARCHAR(20)  NOT NULL DEFAULT 'STRING',
    enabled         BOOLEAN      NOT NULL DEFAULT TRUE,
    scope_type      VARCHAR(20)  NOT NULL DEFAULT 'GLOBAL',
    academic_period_id BIGINT,
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_by      VARCHAR(255),

    CONSTRAINT pk_rule_configs           PRIMARY KEY (id),
    CONSTRAINT uq_rule_configs_code_key  UNIQUE (rule_code, parameter_key),

    CONSTRAINT chk_rule_configs_value_type
        CHECK (value_type IN ('STRING', 'INT', 'BOOL', 'DATE')),

    CONSTRAINT chk_rule_configs_scope_type
        CHECK (scope_type IN ('GLOBAL', 'PERIOD'))
);

CREATE INDEX idx_rule_configs_rule_code  ON rule_configs (rule_code);
CREATE INDEX idx_rule_configs_enabled    ON rule_configs (enabled);

-- ============================================================

CREATE TABLE rule_violations (
    id             BIGSERIAL    NOT NULL,
    internship_id  BIGINT       NOT NULL,
    rule_code      VARCHAR(100) NOT NULL,
    rule_name      VARCHAR(255) NOT NULL,
    phase          VARCHAR(50)  NOT NULL,
    status         VARCHAR(20)  NOT NULL,
    severity       VARCHAR(20)  NOT NULL,
    message        TEXT         NOT NULL,
    details_json   TEXT,
    detected_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    resolved_at    TIMESTAMPTZ,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_rule_violations        PRIMARY KEY (id),
    CONSTRAINT fk_rule_violations_internship
        FOREIGN KEY (internship_id) REFERENCES internships (id) ON DELETE CASCADE,

    CONSTRAINT chk_rule_violations_phase
        CHECK (phase IN ('APPLICATION', 'DOCUMENT_SUBMISSION', 'FINAL_EVALUATION')),

    CONSTRAINT chk_rule_violations_status
        CHECK (status IN ('PASSED', 'FAILED', 'SKIPPED', 'ERROR')),

    CONSTRAINT chk_rule_violations_severity
        CHECK (severity IN ('BLOCKING', 'WARNING', 'INFO'))
);

CREATE INDEX idx_rule_violations_internship_id ON rule_violations (internship_id);
CREATE INDEX idx_rule_violations_rule_code      ON rule_violations (rule_code);
CREATE INDEX idx_rule_violations_detected_at    ON rule_violations (detected_at);

-- ============================================================
-- Seed default rule configurations
-- ============================================================

INSERT INTO rule_configs (rule_code, parameter_key, parameter_value, value_type, enabled, scope_type) VALUES
    ('MINIMUM_DURATION',           'MIN_WORKING_DAYS',         '20',    'INT',  TRUE,  'GLOBAL'),
    ('NO_FIRST_YEAR_INTERNSHIP',   'ENABLED',                  'true',  'BOOL', TRUE,  'GLOBAL'),
    ('DUPLICATE_ORGANIZATION',     'PREVENT_DUPLICATE_COMPANY', 'false', 'BOOL', TRUE,  'GLOBAL'),
    ('DEADLINE_SUBMISSION_WINDOW', 'DEADLINE_ENFORCED',         'false', 'BOOL', TRUE,  'GLOBAL'),
    ('DEADLINE_SUBMISSION_WINDOW', 'DEADLINE_DAYS_AFTER_END',   '30',   'INT',  TRUE,  'GLOBAL'),
    ('REQUIRED_DOCUMENTS',         'ENABLED',                  'true',  'BOOL', TRUE,  'GLOBAL'),
    ('ENGLISH_REPORT',             'BLOCKING',                 'false', 'BOOL', TRUE,  'GLOBAL');
