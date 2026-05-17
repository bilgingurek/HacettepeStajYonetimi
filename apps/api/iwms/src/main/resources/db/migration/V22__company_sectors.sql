CREATE TABLE company_sectors (
    id          BIGSERIAL    NOT NULL,
    code        VARCHAR(100) NOT NULL,
    name        VARCHAR(100) NOT NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_company_sectors PRIMARY KEY (id),
    CONSTRAINT uq_company_sectors_code UNIQUE (code),
    CONSTRAINT uq_company_sectors_name UNIQUE (name)
);

CREATE INDEX idx_company_sectors_active ON company_sectors (active);

INSERT INTO company_sectors (code, name, active) VALUES
    ('TECHNOLOGY', 'Teknoloji', TRUE),
    ('SOFTWARE', 'Yazılım', TRUE),
    ('AEROSPACE', 'Havacılık', TRUE),
    ('DEFENSE', 'Savunma', TRUE),
    ('FINANCE', 'Finans', TRUE),
    ('HEALTHCARE', 'Sağlık', TRUE),
    ('ENERGY', 'Enerji', TRUE),
    ('MANUFACTURING', 'Üretim', TRUE)
ON CONFLICT (code) DO NOTHING;
