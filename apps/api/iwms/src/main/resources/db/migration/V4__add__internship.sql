CREATE TABLE internships (
                             id BIGSERIAL NOT NULL,
                             student_id BIGINT NOT NULL,
                             internship_type VARCHAR(30) NOT NULL,
                             course_code VARCHAR(20),
                             academic_period_id BIGINT,
                             company_id BIGINT,

                             title VARCHAR(150),
                             start_date DATE,
                             end_date DATE,
                             working_days INTEGER,

                             current_status VARCHAR(50) NOT NULL DEFAULT 'DRAFT',
                             created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                             updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

                             CONSTRAINT pk_internships PRIMARY KEY (id),

                             CONSTRAINT fk_internships_student
                                 FOREIGN KEY (student_id) REFERENCES student_profiles (id) ON DELETE CASCADE,

                             CONSTRAINT chk_internships_type
                                 CHECK (internship_type IN ('MANDATORY', 'VOLUNTARY')),

                             CONSTRAINT chk_internships_course_code
                                 CHECK (course_code IN ('BBM325', 'BBM425') OR course_code IS NULL),

                             CONSTRAINT chk_internships_type_course_consistency
                                 CHECK (
                                     (internship_type = 'MANDATORY' AND course_code IS NOT NULL)
                                         OR
                                     (internship_type = 'VOLUNTARY' AND course_code IS NULL)
                                     ),

                             CONSTRAINT chk_internships_status
                                 CHECK (current_status IN (
                                                           'DRAFT',
                                                           'SUBMITTED',
                                                           'RULE_CHECK_FAILED',
                                                           'WAITING_COMPANY_CONFIRMATION',
                                                           'WAITING_DOCUMENTS',
                                                           'UNDER_REVIEW',
                                                           'REVISION_REQUIRED',
                                                           'APPROVED',
                                                           'REJECTED',
                                                           'INVALIDATED',
                                                           'COMPLETED'
                                     )),

                             CONSTRAINT chk_internships_working_days
                                 CHECK (working_days IS NULL OR working_days > 0),

                             CONSTRAINT chk_internships_date_order
                                 CHECK (
                                     start_date IS NULL
                                         OR end_date IS NULL
                                         OR start_date <= end_date
                                     )
);

CREATE INDEX idx_internships_student_id ON internships (student_id);
CREATE INDEX idx_internships_type ON internships (internship_type);
CREATE INDEX idx_internships_course_code ON internships (course_code);
CREATE INDEX idx_internships_status ON internships (current_status);
CREATE INDEX idx_internships_start_date ON internships (start_date);