CREATE TABLE surveys (
    id                 BIGSERIAL    NOT NULL,
    academic_period_id BIGINT       NOT NULL,
    title              VARCHAR(200) NOT NULL,
    description        TEXT,
    is_active          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at         TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at         TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_surveys PRIMARY KEY (id),
    CONSTRAINT chk_surveys_title_not_blank
        CHECK (LENGTH(BTRIM(title)) > 0),
    CONSTRAINT uq_surveys_academic_period
        UNIQUE (academic_period_id)
);

CREATE INDEX idx_surveys_academic_period_id ON surveys (academic_period_id);

-- ----------------------------------------------------------------

CREATE TABLE survey_questions (
    id            BIGSERIAL    NOT NULL,
    survey_id     BIGINT       NOT NULL,
    question_text TEXT         NOT NULL,
    question_type VARCHAR(30)  NOT NULL,
    order_index   INTEGER      NOT NULL DEFAULT 0,
    is_archived   BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_survey_questions PRIMARY KEY (id),
    CONSTRAINT fk_survey_questions_survey
        FOREIGN KEY (survey_id) REFERENCES surveys (id) ON DELETE CASCADE,
    CONSTRAINT chk_survey_questions_type
        CHECK (question_type IN ('RATING', 'MULTIPLE_CHOICE', 'TEXT')),
    CONSTRAINT chk_survey_questions_text_not_blank
        CHECK (LENGTH(BTRIM(question_text)) > 0),
    CONSTRAINT chk_survey_questions_order_non_negative
        CHECK (order_index >= 0)
);

CREATE INDEX idx_survey_questions_survey_id ON survey_questions (survey_id);

-- ----------------------------------------------------------------

CREATE TABLE survey_question_options (
    id          BIGSERIAL    NOT NULL,
    question_id BIGINT       NOT NULL,
    option_text VARCHAR(300) NOT NULL,
    order_index INTEGER      NOT NULL DEFAULT 0,

    CONSTRAINT pk_survey_question_options PRIMARY KEY (id),
    CONSTRAINT fk_survey_question_options_question
        FOREIGN KEY (question_id) REFERENCES survey_questions (id) ON DELETE CASCADE,
    CONSTRAINT chk_survey_question_options_text_not_blank
        CHECK (LENGTH(BTRIM(option_text)) > 0),
    CONSTRAINT chk_survey_question_options_order_non_negative
        CHECK (order_index >= 0)
);

CREATE INDEX idx_survey_question_options_question_id ON survey_question_options (question_id);

-- ----------------------------------------------------------------

-- Anonymous: no student_id; internship_id ensures one response per internship
CREATE TABLE survey_submissions (
    id             BIGSERIAL   NOT NULL,
    survey_id      BIGINT      NOT NULL,
    internship_id  BIGINT      NOT NULL,
    submitted_at   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at     TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_survey_submissions PRIMARY KEY (id),
    CONSTRAINT fk_survey_submissions_survey
        FOREIGN KEY (survey_id) REFERENCES surveys (id) ON DELETE CASCADE,
    CONSTRAINT fk_survey_submissions_internship
        FOREIGN KEY (internship_id) REFERENCES internships (id) ON DELETE CASCADE,
    CONSTRAINT uq_survey_submissions_internship
        UNIQUE (survey_id, internship_id)
);

CREATE INDEX idx_survey_submissions_survey_id     ON survey_submissions (survey_id);
CREATE INDEX idx_survey_submissions_internship_id ON survey_submissions (internship_id);

-- ----------------------------------------------------------------

CREATE TABLE survey_answers (
    id           BIGSERIAL NOT NULL,
    submission_id BIGINT   NOT NULL,
    question_id  BIGINT    NOT NULL,
    rating_value INTEGER,
    option_id    BIGINT,
    text_value   TEXT,

    CONSTRAINT pk_survey_answers PRIMARY KEY (id),
    CONSTRAINT fk_survey_answers_submission
        FOREIGN KEY (submission_id) REFERENCES survey_submissions (id) ON DELETE CASCADE,
    CONSTRAINT fk_survey_answers_question
        FOREIGN KEY (question_id) REFERENCES survey_questions (id),
    CONSTRAINT fk_survey_answers_option
        FOREIGN KEY (option_id) REFERENCES survey_question_options (id),
    CONSTRAINT chk_survey_answers_rating_range
        CHECK (rating_value IS NULL OR (rating_value >= 1 AND rating_value <= 5)),
    CONSTRAINT uq_survey_answers_submission_question
        UNIQUE (submission_id, question_id)
);

CREATE INDEX idx_survey_answers_submission_id ON survey_answers (submission_id);
CREATE INDEX idx_survey_answers_question_id   ON survey_answers (question_id);
