CREATE TABLE internship_evaluations (
    id                   BIGSERIAL PRIMARY KEY,
    internship_id        BIGINT NOT NULL REFERENCES internships(id),
    supervisor_user_id   BIGINT NOT NULL REFERENCES users(id),
    supervisor_email     VARCHAR(255) NOT NULL,
    technical_skills     SMALLINT NOT NULL,
    communication        SMALLINT NOT NULL,
    punctuality          SMALLINT NOT NULL,
    overall_performance  SMALLINT NOT NULL,
    comments             TEXT,
    signed_at            TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT chk_internship_evaluations_technical_skills_range
        CHECK (technical_skills BETWEEN 1 AND 5),
    CONSTRAINT chk_internship_evaluations_communication_range
        CHECK (communication BETWEEN 1 AND 5),
    CONSTRAINT chk_internship_evaluations_punctuality_range
        CHECK (punctuality BETWEEN 1 AND 5),
    CONSTRAINT chk_internship_evaluations_overall_performance_range
        CHECK (overall_performance BETWEEN 1 AND 5)
);

CREATE INDEX idx_internship_evaluations_internship_id ON internship_evaluations(internship_id);
