CREATE TABLE roles (
                       id BIGSERIAL NOT NULL,
                       name VARCHAR(50) NOT NULL,

                       CONSTRAINT pk_roles PRIMARY KEY (id),
                       CONSTRAINT uq_roles_name UNIQUE (name),
                       CONSTRAINT chk_roles_name CHECK (name IN ('ADMIN', 'STUDENT', 'COORDINATOR', 'SUPERVISOR', 'TEACHING_ASSISTANT'))
);

CREATE TABLE users (
                       id BIGSERIAL NOT NULL,
                       email VARCHAR(255) NOT NULL,
                       password_hash VARCHAR(255),
                       first_name VARCHAR(100) NOT NULL,
                       last_name VARCHAR(100) NOT NULL,
                       account_status  VARCHAR(50) NOT NULL DEFAULT 'PENDING',
                       enabled BOOLEAN NOT NULL DEFAULT TRUE,
                       created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

                       CONSTRAINT pk_users PRIMARY KEY (id),
                       CONSTRAINT uq_users_email UNIQUE (email),
                       CONSTRAINT chk_users_account_status CHECK (account_status IN ('PENDING', 'ACTIVE', 'SUSPENDED')));

CREATE TABLE user_roles (
                            user_id BIGINT NOT NULL,
                            role_id BIGINT NOT NULL,

                            CONSTRAINT pk_user_roles PRIMARY KEY (user_id, role_id),
                            CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
                            CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles (id) ON DELETE CASCADE
);

CREATE TABLE password_reset_tokens (
                            id          BIGSERIAL        NOT NULL,
                            token_hash  VARCHAR(64) NOT NULL,
                            user_id     BIGINT        NOT NULL,
                            expires_at  TIMESTAMPTZ NOT NULL,
                            used        BOOLEAN     NOT NULL DEFAULT FALSE,
                            created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),

                            CONSTRAINT pk_password_reset_tokens PRIMARY KEY (id),
                            CONSTRAINT uq_password_reset_tokens_hash UNIQUE (token_hash),
                            CONSTRAINT fk_password_reset_tokens_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX idx_users_email ON users (email);
CREATE INDEX idx_user_roles_user_id ON user_roles (user_id);
CREATE INDEX idx_password_reset_tokens_hash ON password_reset_tokens (token_hash);
CREATE INDEX idx_password_reset_tokens_user_id ON password_reset_tokens (user_id);

INSERT INTO roles (name) VALUES
                             ('STUDENT'),
                             ('SUPERVISOR'),
                             ('COORDINATOR'),
                             ('ADMIN'),
                             ('TEACHING_ASSISTANT');