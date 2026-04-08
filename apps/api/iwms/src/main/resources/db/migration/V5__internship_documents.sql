-- Internship document storage
CREATE TABLE IF NOT EXISTS internship_documents (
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
CREATE UNIQUE INDEX IF NOT EXISTS uq_internship_documents_internship_type
    ON internship_documents (internship_id, document_type);
