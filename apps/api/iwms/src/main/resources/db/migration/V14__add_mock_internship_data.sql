-- V14__add_mock_internship_data.sql
-- Add comprehensive mock data for internship application testing and development

-- Insert mock internships for existing student profiles
-- Assuming student profiles already exist from previous migrations

-- Mock internships for student1@cs.edu (first student)
INSERT INTO internships (
    student_id, internship_type, course_code, current_status,
    title, start_date, end_date, working_days,
    created_at, updated_at
) VALUES 
-- Completed BBM325 internship
(
    (SELECT id FROM student_profiles ORDER BY id LIMIT 1 OFFSET 0),
    'MANDATORY', 'BBM325', 'COMPLETED',
    'Full-Stack Web Development Internship',
    '2023-06-15', '2023-09-15', 65,
NOW() - INTERVAL '8 months', NOW() - INTERVAL '5 months'
),
-- Current BBM425 internship in progress
(
    (SELECT id FROM student_profiles ORDER BY id LIMIT 1 OFFSET 0),
    'MANDATORY', 'BBM425', 'UNDER_REVIEW',
    'Mobile Application Development Internship',
    '2024-06-01', '2024-08-30', 62,
NOW() - INTERVAL '2 months', NOW() - INTERVAL '1 week'
),
-- Draft for BBM425 (Advanced internship)
(
    (SELECT id FROM student_profiles ORDER BY id LIMIT 1 OFFSET 0),
    'VOLUNTARY', NULL, 'DRAFT',
    'Machine Learning Research Internship',
    '2024-09-01', '2024-12-01', 75,
NOW() - INTERVAL '1 week', NOW()
);

-- Mock internships for student2@cs.edu (second student)
INSERT INTO internships (
    student_id, internship_type, course_code, current_status,
    title, start_date, end_date, working_days,
    created_at, updated_at
) VALUES 
-- Failed rule check internship
(
    (SELECT id FROM student_profiles ORDER BY id LIMIT 1 OFFSET 1),
    'MANDATORY', 'BBM325', 'RULE_CHECK_FAILED',
    'Software Testing Internship',
    '2024-05-01', '2024-06-15', 18, -- Too few working days
NOW() - INTERVAL '3 months', NOW() - INTERVAL '2 months'
),
-- Currently approved internship
(
    (SELECT id FROM student_profiles ORDER BY id LIMIT 1 OFFSET 1),
    'MANDATORY', 'BBM325', 'APPROVED',
    'Backend Development Internship',
    '2024-07-01', '2024-09-30', 65,
NOW() - INTERVAL '1 month', NOW() - INTERVAL '3 days'
);

-- Mock internships for student3@cs.edu (third student)
INSERT INTO internships (
    student_id, internship_type, course_code, current_status,
    title, start_date, end_date, working_days,
    created_at, updated_at
) VALUES 
-- Rejected internship
(
    (SELECT id FROM student_profiles ORDER BY id LIMIT 1 OFFSET 2),
    'MANDATORY', 'BBM325', 'REJECTED',
    'Database Administration Internship',
    '2024-04-01', '2024-06-30', 60,
NOW() - INTERVAL '4 months', NOW() - INTERVAL '3 months'
),
-- Current draft
(
    (SELECT id FROM student_profiles ORDER BY id LIMIT 1 OFFSET 2),
    'MANDATORY', 'BBM325', 'DRAFT',
    'DevOps Engineering Internship',
    '2024-08-01', '2024-10-31', 68,
NOW() - INTERVAL '2 weeks', NOW() - INTERVAL '1 day'
);

-- Mock internships for additional variety (assuming more students exist)
INSERT INTO internships (
    student_id, internship_type, course_code, current_status,
    title, start_date, end_date, working_days,
    created_at, updated_at
) VALUES 
-- Voluntary internship examples
(
    (SELECT id FROM student_profiles ORDER BY id LIMIT 1 OFFSET 3),
    'VOLUNTARY', NULL, 'COMPLETED',
    'UI/UX Design Internship',
    '2023-07-01', '2023-09-30', 70,
NOW() - INTERVAL '6 months', NOW() - INTERVAL '3 months'
),
-- Summer internship
(
    (SELECT id FROM student_profiles ORDER BY id LIMIT 1 OFFSET 3),
    'MANDATORY', 'BBM425', 'UNDER_REVIEW',
    'Cybersecurity Internship',
    '2024-06-15', '2024-09-15', 72,
NOW() - INTERVAL '1 month', NOW() - INTERVAL '1 week'
);

-- Insert mock internship documents for some internships
INSERT INTO internship_documents (
    internship_id, document_type, original_filename, content_type, file_size_bytes, storage_path,
    created_at, updated_at
) VALUES 
-- Documents for completed internship
(
    (SELECT id FROM internships WHERE title = 'Full-Stack Web Development Internship' LIMIT 1),
    'REPORT', 'fullstack-internship-report.pdf', 'application/pdf', 2048000,
    '/uploads/internship-documents/1/report-completed-internship.pdf',
    NOW() - INTERVAL '5 months', NOW() - INTERVAL '5 months'
),
(
    (SELECT id FROM internships WHERE title = 'Full-Stack Web Development Internship' LIMIT 1),
    'RESULT', 'fullstack-internship-result.pdf', 'application/pdf', 1024000,
    '/uploads/internship-documents/1/result-completed-internship.pdf',
    NOW() - INTERVAL '5 months', NOW() - INTERVAL '5 months'
),
(
    (SELECT id FROM internships WHERE title = 'Full-Stack Web Development Internship' LIMIT 1),
    'RESULT', 'fullstack-evaluation.pdf', 'application/pdf', 512000,
    '/uploads/internship-documents/1/evaluation-completed-internship.pdf',
    NOW() - INTERVAL '5 months', NOW() - INTERVAL '5 months'
),
-- Documents for internship under review
(
    (SELECT id FROM internships WHERE title = 'Mobile Application Development Internship' LIMIT 1),
    'REPORT', 'mobile-app-report.pdf', 'application/pdf', 3072000,
    '/uploads/internship-documents/2/report-mobile-internship.pdf',
    NOW() - INTERVAL '1 week', NOW() - INTERVAL '1 week'
),
(
    (SELECT id FROM internships WHERE title = 'Mobile Application Development Internship' LIMIT 1),
    'RESULT', 'mobile-app-result.pdf', 'application/pdf', 1536000,
    '/uploads/internship-documents/2/result-mobile-internship.pdf',
    NOW() - INTERVAL '1 week', NOW() - INTERVAL '1 week'
),
-- Partial documents for approved internship
(
    (SELECT id FROM internships WHERE title = 'Backend Development Internship' LIMIT 1),
    'REPORT', 'backend-development-report.pdf', 'application/pdf', 2560000,
    '/uploads/internship-documents/3/report-backend-internship.pdf',
    NOW() - INTERVAL '3 days', NOW() - INTERVAL '3 days'
);

-- Insert mock data for various internship statuses to test edge cases
INSERT INTO internships (
    student_id, internship_type, course_code, current_status,
    title, start_date, end_date, working_days,
    created_at, updated_at
) VALUES 
-- Edge case: Very long internship
(
    (SELECT id FROM student_profiles ORDER BY id LIMIT 1 OFFSET 1),
    'VOLUNTARY', NULL, 'DRAFT',
    'Extended Research and Development Internship in Advanced Machine Learning Technologies',
    '2024-09-01', '2024-12-31', 120,
NOW() - INTERVAL '5 days', NOW() - INTERVAL '2 days'
),
-- Edge case: Minimum working days
(
    (SELECT id FROM student_profiles ORDER BY id LIMIT 1 OFFSET 2),
    'MANDATORY', 'BBM425', 'DRAFT',
    'Short-term Software Maintenance Internship',
    '2024-08-15', '2024-09-15', 20,
NOW() - INTERVAL '3 days', NOW()
),
-- Edge case: Weekend overlapping internship
(
    (SELECT id FROM student_profiles ORDER BY id LIMIT 1 OFFSET 3),
    'VOLUNTARY', NULL, 'DRAFT',
    'Part-time Weekend Development Internship',
    '2024-08-03', '2024-11-30', 45, -- Only weekends counted
NOW() - INTERVAL '1 day', NOW()
);

-- Add some test scenarios for rule engine testing
-- Insert internship with invalid working days (less than minimum)
INSERT INTO internships (
    student_id, internship_type, course_code, current_status,
    title, start_date, end_date, working_days,
    created_at, updated_at
) VALUES 
(
    (SELECT id FROM student_profiles ORDER BY id LIMIT 1 OFFSET 4),
    'MANDATORY', 'BBM325', 'RULE_CHECK_FAILED',
    'Failed Rule Check - Insufficient Working Days',
    '2024-07-01', '2024-07-15', 10, -- Too few working days
NOW() - INTERVAL '2 weeks', NOW() - INTERVAL '1 week'
);

-- Add internships with various company types for testing
INSERT INTO internships (
    student_id, internship_type, course_code, current_status,
    title, start_date, end_date, working_days,
    created_at, updated_at
) VALUES 
-- Startup company internship
(
    (SELECT id FROM student_profiles ORDER BY id LIMIT 1 OFFSET 5),
    'VOLUNTARY', NULL, 'APPROVED',
    'Startup Innovation Internship',
    '2024-08-01', '2024-10-30', 65,
NOW() - INTERVAL '1 week', NOW() - INTERVAL '1 day'
),
-- Government/Public sector internship
(
    (SELECT id FROM student_profiles ORDER BY id LIMIT 1 OFFSET 6),
    'MANDATORY', 'BBM425', 'UNDER_REVIEW',
    'Public Sector Digital Transformation Internship',
    '2024-07-15', '2024-10-15', 75,
NOW() - INTERVAL '2 weeks', NOW() - INTERVAL '3 days'
),
-- International company internship
(
    (SELECT id FROM student_profiles ORDER BY id LIMIT 1 OFFSET 7),
    'VOLUNTARY', NULL, 'APPROVED',
    'Global Software Development Internship',
    '2024-09-01', '2024-12-01', 80,
NOW() - INTERVAL '5 days', NOW() - INTERVAL '1 hour'
);

-- Add performance test data (multiple internships for load testing)
INSERT INTO internships (
    student_id, internship_type, course_code, current_status,
    title, start_date, end_date, working_days,
    created_at, updated_at
)
SELECT 
    (SELECT id FROM student_profiles ORDER BY id LIMIT 1 OFFSET (gs.i % 10)),
    CASE WHEN gs.i % 3 = 0 THEN 'MANDATORY' ELSE 'VOLUNTARY' END,
    CASE WHEN gs.i % 3 = 0 THEN (CASE WHEN gs.i % 2 = 0 THEN 'BBM325' ELSE 'BBM425' END) ELSE NULL END,
    CASE WHEN gs.i % 5 = 0 THEN 'DRAFT'
         WHEN gs.i % 5 = 1 THEN 'UNDER_REVIEW'
         WHEN gs.i % 5 = 2 THEN 'APPROVED'
         WHEN gs.i % 5 = 3 THEN 'COMPLETED'
         ELSE 'REJECTED' END,
    'Performance Test Internship ' || gs.i,
    DATE '2024-06-01' + (gs.i * INTERVAL '1 day'),
    DATE '2024-06-01' + ((gs.i + 60) * INTERVAL '1 day'),
    50 + (gs.i % 50), -- Working days between 50-100
    NOW() - (gs.i * INTERVAL '1 hour'),
    NOW() - (gs.i * INTERVAL '30 minute')
FROM generate_series(1, 100) AS gs(i)
WHERE EXISTS (SELECT 1 FROM student_profiles ORDER BY id LIMIT 1 OFFSET (gs.i % 10));

-- Add comments for better documentation
COMMENT ON TABLE internships IS 'Stores student internship applications and their details';
COMMENT ON COLUMN internships.current_status IS 'Current status of the internship application';
COMMENT ON COLUMN internships.working_days IS 'Total number of working days for the internship (minimum 20 required)';
COMMENT ON COLUMN internships.internship_type IS 'Type of internship: MANDATORY or VOLUNTARY';

COMMENT ON TABLE internship_documents IS 'Stores documents uploaded for internship applications';
COMMENT ON COLUMN internship_documents.document_type IS 'Type of document: REPORT, RESULT, RESULT, etc.';
COMMENT ON COLUMN internship_documents.file_size_bytes IS 'Size of the uploaded file in bytes';

-- Create indexes for better query performance if they don't exist
CREATE INDEX IF NOT EXISTS idx_internships_student_status ON internships(student_id, current_status);
CREATE INDEX IF NOT EXISTS idx_internships_student_course ON internships(student_id, course_code);
CREATE INDEX IF NOT EXISTS idx_internships_status_updated ON internships(current_status, updated_at);
CREATE INDEX IF NOT EXISTS idx_internship_documents_internship_type ON internship_documents(internship_id, document_type);

-- Update statistics for better query planning
ANALYZE internships;
ANALYZE internship_documents;