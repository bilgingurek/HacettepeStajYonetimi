-- Blacklisted Tokens Table
CREATE TABLE IF NOT EXISTS blacklisted_tokens (
    id          BIGSERIAL    NOT NULL,
    token       VARCHAR(512) NOT NULL,
    expiry_date TIMESTAMPTZ  NOT NULL,

    CONSTRAINT pk_blacklisted_tokens PRIMARY KEY (id),
    CONSTRAINT uq_blacklisted_tokens_token UNIQUE (token)
);

-- Supervisor Access Codes Table
CREATE TABLE IF NOT EXISTS supervisor_access_codes (
    id                     BIGSERIAL    NOT NULL,
    token_hash             VARCHAR(64)  NOT NULL,
    verification_code_hash VARCHAR(255) NOT NULL,
    supervisor_email       VARCHAR(255) NOT NULL,
    internship_id          BIGINT      NOT NULL,
    expires_at             TIMESTAMPTZ  NOT NULL,
    access_expires_at TIMESTAMP WITH TIME ZONE, -- Genel erişimin (3 aylık) bitişi
    used                   BOOLEAN      NOT NULL DEFAULT FALSE,

    CONSTRAINT pk_supervisor_access_codes PRIMARY KEY (id),
    CONSTRAINT uq_supervisor_access_codes_hash UNIQUE (token_hash)
);

-- Indexes for performance
CREATE INDEX IF NOT EXISTS idx_blacklisted_tokens_token ON blacklisted_tokens (token);
CREATE INDEX IF NOT EXISTS idx_supervisor_access_codes_hash ON supervisor_access_codes (token_hash);
CREATE INDEX IF NOT EXISTS idx_supervisor_access_codes_email ON supervisor_access_codes (supervisor_email);