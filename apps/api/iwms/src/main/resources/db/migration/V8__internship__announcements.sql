CREATE TABLE IF NOT EXISTS internship_announcements (
    id BIGSERIAL NOT NULL,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    company_name VARCHAR(150),
    application_deadline DATE,
    created_by BIGINT NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_internship_announcements PRIMARY KEY (id),

    CONSTRAINT fk_internship_announcements_created_by
        FOREIGN KEY (created_by) REFERENCES users (id) ON DELETE RESTRICT,

    CONSTRAINT chk_internship_announcements_title_not_blank
        CHECK (char_length(trim(title)) > 0),

    CONSTRAINT chk_internship_announcements_content_not_blank
        CHECK (char_length(trim(content)) > 0),

    CONSTRAINT chk_internship_announcements_company_name_not_blank
        CHECK (company_name IS NULL OR char_length(trim(company_name)) > 0)
);

CREATE INDEX IF NOT EXISTS idx_internship_announcements_created_by
    ON internship_announcements (created_by);

CREATE INDEX IF NOT EXISTS idx_internship_announcements_is_active
    ON internship_announcements (is_active);

CREATE INDEX IF NOT EXISTS idx_internship_announcements_application_deadline
    ON internship_announcements (application_deadline);

CREATE INDEX IF NOT EXISTS idx_internship_announcements_created_at
    ON internship_announcements (created_at DESC);