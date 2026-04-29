CREATE TABLE internship_reviews (
    id              BIGSERIAL PRIMARY KEY,
    internship_id   BIGINT NOT NULL REFERENCES internships(id),
    reviewer_user_id BIGINT NOT NULL REFERENCES users(id),
    reviewer_email  VARCHAR(255) NOT NULL,
    decision        VARCHAR(50) NOT NULL,
    message         TEXT,
    reviewed_at     TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_internship_reviews_internship_id ON internship_reviews(internship_id);
