-- Create supervisor evaluation table for evaluating internship applications
CREATE TABLE supervisor_evaluations (
    id BIGSERIAL NOT NULL,
    internship_id BIGINT NOT NULL,
    supervisor_id BIGINT NOT NULL,
    
    -- Evaluation status
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    
    -- Survey answers stored as JSONB for flexibility
    survey_answers JSONB,
    
    -- Overall evaluation fields
    attendance_rating INTEGER,
    technical_competence_rating INTEGER,
    professional_behavior_rating INTEGER,
    communication_rating INTEGER,
    report_quality_rating INTEGER,
    overall_performance_rating INTEGER,
    
    -- Comments and final decision
    supervisor_comments TEXT,
    final_decision VARCHAR(30),
    
    -- Signature/approval fields
    is_signed BOOLEAN NOT NULL DEFAULT FALSE,
    signed_by VARCHAR(255),
    signed_at TIMESTAMPTZ,
    
    -- Audit fields
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    submitted_at TIMESTAMPTZ,
    
    CONSTRAINT pk_supervisor_evaluations PRIMARY KEY (id),
    
    CONSTRAINT fk_supervisor_evaluations_internship
        FOREIGN KEY (internship_id) REFERENCES internships (id) ON DELETE CASCADE,
    
    CONSTRAINT fk_supervisor_evaluations_supervisor
        FOREIGN KEY (supervisor_id) REFERENCES users (id) ON DELETE CASCADE,
    
    CONSTRAINT chk_supervisor_evaluations_status
        CHECK (status IN ('PENDING', 'IN_REVIEW', 'APPROVED', 'NEEDS_REVISION', 'REJECTED')),
    
    CONSTRAINT chk_supervisor_evaluations_final_decision
        CHECK (final_decision IN ('APPROVE', 'NEEDS_REVISION', 'REJECT') OR final_decision IS NULL),
    
    CONSTRAINT chk_supervisor_evaluations_ratings
        CHECK (
            (attendance_rating IS NULL OR attendance_rating BETWEEN 1 AND 5) AND
            (technical_competence_rating IS NULL OR technical_competence_rating BETWEEN 1 AND 5) AND
            (professional_behavior_rating IS NULL OR professional_behavior_rating BETWEEN 1 AND 5) AND
            (communication_rating IS NULL OR communication_rating BETWEEN 1 AND 5) AND
            (report_quality_rating IS NULL OR report_quality_rating BETWEEN 1 AND 5) AND
            (overall_performance_rating IS NULL OR overall_performance_rating BETWEEN 1 AND 5)
        ),
    
    CONSTRAINT chk_supervisor_evaluations_signature
        CHECK (
            (is_signed = FALSE AND signed_by IS NULL AND signed_at IS NULL) OR
            (is_signed = TRUE AND signed_by IS NOT NULL AND signed_at IS NOT NULL)
        ),
    
    -- Unique constraint to prevent duplicate evaluations
    CONSTRAINT uq_supervisor_evaluations_internship_supervisor
        UNIQUE (internship_id, supervisor_id)
);

-- Create indexes for performance
CREATE INDEX idx_supervisor_evaluations_internship_id ON supervisor_evaluations (internship_id);
CREATE INDEX idx_supervisor_evaluations_supervisor_id ON supervisor_evaluations (supervisor_id);
CREATE INDEX idx_supervisor_evaluations_status ON supervisor_evaluations (status);
CREATE INDEX idx_supervisor_evaluations_created_at ON supervisor_evaluations (created_at);

-- Add supervisor assignment to internships table
ALTER TABLE internships 
ADD COLUMN assigned_supervisor_id BIGINT,
ADD CONSTRAINT fk_internships_supervisor 
    FOREIGN KEY (assigned_supervisor_id) REFERENCES users (id) ON DELETE SET NULL;

CREATE INDEX idx_internships_supervisor_id ON internships (assigned_supervisor_id);

-- Update internship status enum to include evaluation phases
ALTER TABLE internships DROP CONSTRAINT chk_internships_status;
ALTER TABLE internships ADD CONSTRAINT chk_internships_status
    CHECK (current_status IN (
        'DRAFT',
        'SUBMITTED',
        'RULE_CHECK_FAILED',
        'WAITING_COMPANY_CONFIRMATION',
        'WAITING_DOCUMENTS',
        'UNDER_REVIEW',
        'PENDING_EVALUATION',
        'EVALUATION_IN_PROGRESS',
        'EVALUATION_COMPLETED',
        'REVISION_REQUIRED',
        'APPROVED',
        'REJECTED',
        'INVALIDATED',
        'COMPLETED'
    ));