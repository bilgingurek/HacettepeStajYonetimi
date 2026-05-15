-- ============================================================
-- V15: Companies table + seed + link existing internships
-- ============================================================

CREATE TABLE companies (
    id          BIGSERIAL    NOT NULL,
    name        VARCHAR(150) NOT NULL,
    sector      VARCHAR(100),
    description TEXT,
    website     VARCHAR(255),
    address     TEXT,
    status      VARCHAR(30)  NOT NULL DEFAULT 'APPROVED',
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_companies        PRIMARY KEY (id),
    CONSTRAINT uq_companies_name   UNIQUE (name),
    CONSTRAINT chk_companies_status
        CHECK (status IN ('DRAFT', 'PENDING_APPROVAL', 'APPROVED', 'REJECTED', 'SUSPENDED', 'ARCHIVED'))
);

CREATE INDEX idx_companies_status ON companies (status);
CREATE INDEX idx_companies_sector ON companies (sector);

-- Seed
INSERT INTO companies (name, sector, status, description) VALUES
    ('ASELSAN',  'TECHNOLOGY', 'APPROVED', 'Leading defense electronics company in Turkey'),
    ('BAYKAR',   'AEROSPACE',  'APPROVED', 'Unmanned aerial vehicles manufacturer'),
    ('HAVELSAN', 'DEFENSE',    'APPROVED', 'Software-intensive defense and simulation systems'),
    ('ROKETSAN', 'DEFENSE',    'APPROVED', 'Rocket and missile systems company');

-- Link existing seed internships (V14) to the new company IDs
UPDATE internships SET company_id = (SELECT id FROM companies WHERE name = 'ASELSAN')  WHERE company_id = 10;
UPDATE internships SET company_id = (SELECT id FROM companies WHERE name = 'BAYKAR')   WHERE company_id = 20;
UPDATE internships SET company_id = (SELECT id FROM companies WHERE name = 'HAVELSAN') WHERE company_id = 30;
