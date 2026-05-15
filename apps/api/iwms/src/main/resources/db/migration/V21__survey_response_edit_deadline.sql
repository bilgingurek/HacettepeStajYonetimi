ALTER TABLE surveys
    ADD COLUMN response_edit_deadline DATE;

ALTER TABLE survey_submissions
    ADD COLUMN updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW();

UPDATE survey_submissions
SET updated_at = submitted_at
WHERE updated_at IS NULL;

CREATE INDEX idx_surveys_response_edit_deadline
    ON surveys (response_edit_deadline);
