-- Coordinator tarafından belirlenen dönem ve son başvuru tarihleri
CREATE TABLE internship_periods (
    id                    BIGSERIAL    NOT NULL,
    academic_year         VARCHAR(9)   NOT NULL,
    semester              VARCHAR(10)  NOT NULL,
    submission_start_date DATE         NOT NULL,
    submission_deadline   DATE         NOT NULL,
    description           TEXT,
    is_active             BOOLEAN      NOT NULL DEFAULT TRUE,
    created_by            BIGINT       NOT NULL,
    created_at            TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at            TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_internship_periods PRIMARY KEY (id),
    CONSTRAINT fk_internship_periods_user
        FOREIGN KEY (created_by) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT chk_internship_periods_semester
        CHECK (semester IN ('FALL', 'SPRING', 'SUMMER')),
    CONSTRAINT chk_internship_periods_dates
        CHECK (submission_start_date < submission_deadline),
    CONSTRAINT uq_internship_periods_year_semester
        UNIQUE (academic_year, semester)
);

CREATE INDEX idx_internship_periods_is_active  ON internship_periods (is_active);
CREATE INDEX idx_internship_periods_deadline   ON internship_periods (submission_deadline);
CREATE INDEX idx_internship_periods_created_by ON internship_periods (created_by);


-- Demo: Koordinatör için Spring 2025 dönemi
INSERT INTO internship_periods (
    academic_year, semester, submission_start_date, submission_deadline,
    description, is_active, created_by
)
SELECT
    '2024-2025',
    'SPRING',
    '2025-02-01',
    '2025-05-30',
    'Spring 2025 Mandatory Internship Application Period',
    TRUE,
    u.id
FROM users u
         JOIN user_roles ur ON u.id = ur.user_id
         JOIN roles r       ON ur.role_id = r.id
WHERE r.name = 'COORDINATOR'
    LIMIT 1;

-- Demo: Öğrenciler için student_profiles seed (eğer yoksa)
INSERT INTO student_profiles (
    user_id, student_number, department, class_year,
    program_type, mandatory_internship_eligibility_status
)
SELECT
    u.id,
    'S' || LPAD(ROW_NUMBER() OVER (ORDER BY u.id)::text, 6, '0'),
    'Computer Engineering',
    3,
    'FULL_TIME',
    'ELIGIBLE'
FROM users u
         JOIN user_roles ur ON u.id = ur.user_id
         JOIN roles r       ON ur.role_id = r.id
WHERE r.name = 'STUDENT'
    ON CONFLICT (user_id) DO NOTHING;

-- Demo: İlk öğrenci için SUBMITTED başvurusu
INSERT INTO internships (
    student_id, internship_type, course_code, internship_period,
    title, start_date, end_date, working_days, current_status
)
SELECT
    sp.id,
    'MANDATORY',
    'BBM325',
    ip.id,
    'Software Developer Intern',
    '2025-06-02',
    '2025-08-29',
    60,
    'SUBMITTED'
FROM student_profiles sp
         JOIN users u           ON sp.user_id = u.id
         JOIN user_roles ur     ON u.id = ur.user_id
         JOIN roles r           ON ur.role_id = r.id
         CROSS JOIN (SELECT id FROM internship_periods ORDER BY id LIMIT 1) ip
WHERE r.name = 'STUDENT'
ORDER BY sp.id
    LIMIT 1;

-- Demo: İkinci öğrenci için UNDER_REVIEW başvurusu
INSERT INTO internships (
    student_id, internship_type, course_code, internship_period,
    title, start_date, end_date, working_days, current_status
)
SELECT
    sp.id,
    'MANDATORY',
    'BBM425',
    ip.id,
    'Data Analyst Intern',
    '2025-06-09',
    '2025-09-05',
    65,
    'UNDER_REVIEW'
FROM student_profiles sp
         JOIN users u           ON sp.user_id = u.id
         JOIN user_roles ur     ON u.id = ur.user_id
         JOIN roles r           ON ur.role_id = r.id
         CROSS JOIN (SELECT id FROM internship_periods ORDER BY id LIMIT 1) ip
WHERE r.name = 'STUDENT'
ORDER BY sp.id
OFFSET 1
    LIMIT 1;

-- internships.internship_period sütununu internship_periods tablosuna bağla
ALTER TABLE internships
    ADD CONSTRAINT fk_internships_period
        FOREIGN KEY (internship_period) REFERENCES internship_periods (id) ON DELETE SET NULL;
