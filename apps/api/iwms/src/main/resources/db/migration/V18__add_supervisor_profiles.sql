CREATE TABLE supervisor_profiles (
    id             BIGSERIAL    NOT NULL,
    user_id        BIGINT       NOT NULL,
    department     VARCHAR(100),
    profile_status VARCHAR(30)  NOT NULL DEFAULT 'ACTIVE',
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_supervisor_profiles PRIMARY KEY (id),
    CONSTRAINT uq_supervisor_profiles_user_id UNIQUE (user_id),
    CONSTRAINT fk_supervisor_profiles_user
        FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT chk_supervisor_profiles_status
        CHECK (profile_status IN ('ACTIVE', 'LIMITED', 'ON_LEAVE', 'DISABLED'))
);

CREATE INDEX idx_supervisor_profiles_department ON supervisor_profiles (department);
