ALTER TABLE users
    ADD COLUMN updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW();

CREATE INDEX idx_user_roles_role_id ON user_roles (role_id);
CREATE INDEX idx_password_reset_tokens_expires_at ON password_reset_tokens (expires_at);

CREATE TABLE student_profiles (
                                  id BIGSERIAL NOT NULL,
                                  user_id BIGINT NOT NULL,
                                  student_number VARCHAR(20) NOT NULL,
                                  department VARCHAR(100) NOT NULL,
                                  class_year INTEGER NOT NULL,
                                  program_type VARCHAR(50),
                                  mandatory_internship_eligibility_status VARCHAR(30) NOT NULL DEFAULT 'NOT_ELIGIBLE',
                                  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                                  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

                                  CONSTRAINT pk_student_profiles PRIMARY KEY (id),
                                  CONSTRAINT uq_student_profiles_user_id UNIQUE (user_id),
                                  CONSTRAINT uq_student_profiles_student_number UNIQUE (student_number),
                                  CONSTRAINT fk_student_profiles_user
                                      FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
                                  CONSTRAINT chk_student_profiles_class_year
                                      CHECK (class_year >= 1 AND class_year <= 10),
                                  CONSTRAINT chk_student_profiles_mandatory_internship_eligibility_status
                                      CHECK (mandatory_internship_eligibility_status IN ('ELIGIBLE', 'NOT_ELIGIBLE', 'BLOCKED'))
);

CREATE INDEX idx_student_profiles_department ON student_profiles (department);
CREATE INDEX idx_student_profiles_class_year ON student_profiles (class_year);
CREATE INDEX idx_student_profiles_mandatory_eligibility_status
    ON student_profiles (mandatory_internship_eligibility_status);

CREATE TABLE coordinator_profiles (
                                      id BIGSERIAL NOT NULL,
                                      user_id BIGINT NOT NULL,
                                      department VARCHAR(100) NOT NULL,
                                      profile_status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
                                      created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                                      updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

                                      CONSTRAINT pk_coordinator_profiles PRIMARY KEY (id),
                                      CONSTRAINT uq_coordinator_profiles_user_id UNIQUE (user_id),
                                      CONSTRAINT fk_coordinator_profiles_user
                                          FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
                                      CONSTRAINT chk_coordinator_profiles_status
                                          CHECK (profile_status IN ('ACTIVE', 'LIMITED', 'ON_LEAVE', 'DISABLED'))
);

CREATE INDEX idx_coordinator_profiles_department ON coordinator_profiles (department);

CREATE TABLE admin_profiles (
                                id BIGSERIAL NOT NULL,
                                user_id BIGINT NOT NULL,
                                profile_status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
                                created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                                updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

                                CONSTRAINT pk_admin_profiles PRIMARY KEY (id),
                                CONSTRAINT uq_admin_profiles_user_id UNIQUE (user_id),
                                CONSTRAINT fk_admin_profiles_user
                                    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
                                CONSTRAINT chk_admin_profiles_status
                                    CHECK (profile_status IN ('ACTIVE', 'LIMITED', 'ON_LEAVE', 'DISABLED'))
);

CREATE TABLE teaching_assistant_profiles (
                                             id BIGSERIAL NOT NULL,
                                             user_id BIGINT NOT NULL,
                                             department VARCHAR(100),
                                             profile_status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
                                             created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                                             updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

                                             CONSTRAINT pk_teaching_assistant_profiles PRIMARY KEY (id),
                                             CONSTRAINT uq_teaching_assistant_profiles_user_id UNIQUE (user_id),
                                             CONSTRAINT fk_teaching_assistant_profiles_user
                                                 FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
                                             CONSTRAINT chk_teaching_assistant_profiles_status
                                                 CHECK (profile_status IN ('ACTIVE', 'LIMITED', 'ON_LEAVE', 'DISABLED'))
);

CREATE INDEX idx_teaching_assistant_profiles_department
    ON teaching_assistant_profiles (department);
