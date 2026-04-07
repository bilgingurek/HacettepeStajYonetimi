-- Seed minimal student profiles for existing seeded users
INSERT INTO student_profiles (user_id, student_number, department, class_year, program_type, mandatory_internship_eligibility_status)
SELECT u.id, '2024-8812', 'Computer Science', 3, 'BSc', 'ELIGIBLE'
FROM users u
WHERE u.email = 'student1@cs.edu'
ON CONFLICT (user_id) DO NOTHING;

INSERT INTO student_profiles (user_id, student_number, department, class_year, program_type, mandatory_internship_eligibility_status)
SELECT u.id, '2024-8820', 'Computer Science', 2, 'BSc', 'NOT_ELIGIBLE'
FROM users u
WHERE u.email = 'student2@cs.edu'
ON CONFLICT (user_id) DO NOTHING;

-- Internship document storage
CREATE TABLE internship_documents (
    id BIGSERIAL NOT NULL,
    internship_id BIGINT NOT NULL,
    document_type VARCHAR(30) NOT NULL,
    original_filename VARCHAR(255) NOT NULL,
    content_type VARCHAR(120) NOT NULL,
    file_size_bytes BIGINT NOT NULL,
    storage_path VARCHAR(500) NOT NULL,
    uploaded_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_internship_documents PRIMARY KEY (id),
    CONSTRAINT fk_internship_documents_internship
        FOREIGN KEY (internship_id) REFERENCES internships (id) ON DELETE CASCADE,
    CONSTRAINT chk_internship_documents_type
        CHECK (document_type IN ('REPORT', 'RESULT'))
);

-- One latest document per type (replace on re-upload)
CREATE UNIQUE INDEX uq_internship_documents_internship_type
    ON internship_documents (internship_id, document_type);

