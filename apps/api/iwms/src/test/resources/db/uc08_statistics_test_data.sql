SET REFERENTIAL_INTEGRITY FALSE;

DELETE FROM rule_violations;
DELETE FROM internships;
DELETE FROM student_profiles;
DELETE FROM companies;
DELETE FROM user_roles;
DELETE FROM blacklisted_tokens;
DELETE FROM users;
DELETE FROM roles;

SET REFERENTIAL_INTEGRITY TRUE;

INSERT INTO roles (name) VALUES ('COORDINATOR');
INSERT INTO roles (name) VALUES ('ADMIN');
INSERT INTO roles (name) VALUES ('STUDENT');

INSERT INTO users (email, first_name, last_name, account_status, enabled, created_at)
VALUES ('coordinator@hacettepe.edu.tr', 'Coordinator', 'User', 'ACTIVE', TRUE, CURRENT_TIMESTAMP);

INSERT INTO users (email, first_name, last_name, account_status, enabled, created_at)
VALUES ('admin@hacettepe.edu.tr', 'Admin', 'User', 'ACTIVE', TRUE, CURRENT_TIMESTAMP);

INSERT INTO users (email, first_name, last_name, account_status, enabled, created_at)
VALUES ('student.cs@hacettepe.edu.tr', 'Can', 'Bilge', 'ACTIVE', TRUE, CURRENT_TIMESTAMP);

INSERT INTO users (email, first_name, last_name, account_status, enabled, created_at)
VALUES ('student.ai@hacettepe.edu.tr', 'Ada', 'Zeka', 'ACTIVE', TRUE, CURRENT_TIMESTAMP);

INSERT INTO users (email, first_name, last_name, account_status, enabled, created_at)
VALUES ('student.invalid@hacettepe.edu.tr', 'Invalid', 'Dept', 'ACTIVE', TRUE, CURRENT_TIMESTAMP);

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email = 'coordinator@hacettepe.edu.tr' AND r.name = 'COORDINATOR';

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email = 'admin@hacettepe.edu.tr' AND r.name = 'ADMIN';

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email IN ('student.cs@hacettepe.edu.tr', 'student.ai@hacettepe.edu.tr', 'student.invalid@hacettepe.edu.tr')
  AND r.name = 'STUDENT';

INSERT INTO student_profiles (
    user_id, student_number, department, class_year,
    mandatory_internship_eligibility_status, created_at, updated_at
)
SELECT id, '22000001', 'Computer Engineering', 4, 'ELIGIBLE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM users WHERE email = 'student.cs@hacettepe.edu.tr';

INSERT INTO student_profiles (
    user_id, student_number, department, class_year,
    mandatory_internship_eligibility_status, created_at, updated_at
)
SELECT id, '22000002', 'Artificial Intelligence Engineering', 3, 'ELIGIBLE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM users WHERE email = 'student.ai@hacettepe.edu.tr';

INSERT INTO student_profiles (
    user_id, student_number, department, class_year,
    mandatory_internship_eligibility_status, created_at, updated_at
)
SELECT id, '22000003', 'History', 4, 'ELIGIBLE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM users WHERE email = 'student.invalid@hacettepe.edu.tr';

INSERT INTO companies (name, sector, description, website, address, status, created_at, updated_at)
VALUES
    ('ASELSAN Test', 'TECHNOLOGY', 'Approved electronics company', 'https://aselsan.example', 'Ankara', 'APPROVED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('BAYKAR Test', 'AEROSPACE', 'Approved aerospace company', 'https://baykar.example', 'Istanbul', 'APPROVED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Archived Test', 'DEFENSE', 'Archived company', 'https://archived.example', 'Ankara', 'ARCHIVED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO internships (
    student_id, internship_type, course_code, academic_period_id, company_id,
    title, start_date, end_date, working_days, current_status, created_at, updated_at
)
SELECT sp.id, 'MANDATORY', 'BBM325', 1, c.id,
       'Backend Intern', DATE '2025-06-02', DATE '2025-08-01', 40, 'COMPLETED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM student_profiles sp
JOIN users u ON sp.user_id = u.id
JOIN companies c ON c.name = 'ASELSAN Test'
WHERE u.email = 'student.cs@hacettepe.edu.tr';

INSERT INTO internships (
    student_id, internship_type, course_code, academic_period_id, company_id,
    title, start_date, end_date, working_days, current_status, created_at, updated_at
)
SELECT sp.id, 'MANDATORY', 'BBM425', 1, c.id,
       'Full Stack Intern', DATE '2025-09-01', DATE '2025-11-14', 50, 'APPROVED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM student_profiles sp
JOIN users u ON sp.user_id = u.id
JOIN companies c ON c.name = 'BAYKAR Test'
WHERE u.email = 'student.cs@hacettepe.edu.tr';

INSERT INTO internships (
    student_id, internship_type, course_code, academic_period_id, company_id,
    title, start_date, end_date, working_days, current_status, created_at, updated_at
)
SELECT sp.id, 'VOLUNTARY', NULL, 1, NULL,
       NULL, NULL, NULL, NULL, 'DRAFT', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM student_profiles sp
JOIN users u ON sp.user_id = u.id
WHERE u.email = 'student.cs@hacettepe.edu.tr';

INSERT INTO internships (
    student_id, internship_type, course_code, academic_period_id, company_id,
    title, start_date, end_date, working_days, current_status, created_at, updated_at
)
SELECT sp.id, 'MANDATORY', 'BBM325', 1, c.id,
       'AI Research Intern', DATE '2025-06-10', DATE '2025-08-10', 42, 'UNDER_REVIEW', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM student_profiles sp
JOIN users u ON sp.user_id = u.id
JOIN companies c ON c.name = 'ASELSAN Test'
WHERE u.email = 'student.ai@hacettepe.edu.tr';

INSERT INTO internships (
    student_id, internship_type, course_code, academic_period_id, company_id,
    title, start_date, end_date, working_days, current_status, created_at, updated_at
)
SELECT sp.id, 'MANDATORY', 'BBM425', 1, c.id,
       'ML Platform Intern', DATE '2025-05-01', DATE '2025-06-01', 20, 'REJECTED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM student_profiles sp
JOIN users u ON sp.user_id = u.id
JOIN companies c ON c.name = 'BAYKAR Test'
WHERE u.email = 'student.ai@hacettepe.edu.tr';

INSERT INTO internships (
    student_id, internship_type, course_code, academic_period_id, company_id,
    title, start_date, end_date, working_days, current_status, created_at, updated_at
)
SELECT sp.id, 'MANDATORY', 'BBM325', 1, c.id,
       'Invalid Department Intern', DATE '2025-06-02', DATE '2025-08-01', 40, 'APPROVED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM student_profiles sp
JOIN users u ON sp.user_id = u.id
JOIN companies c ON c.name = 'ASELSAN Test'
WHERE u.email = 'student.invalid@hacettepe.edu.tr';

INSERT INTO internships (
    student_id, internship_type, course_code, academic_period_id, company_id,
    title, start_date, end_date, working_days, current_status, created_at, updated_at
)
SELECT sp.id, 'MANDATORY', 'BBM325', 2, c.id,
       'Next Period Intern', DATE '2026-06-01', DATE '2026-08-01', 40, 'SUBMITTED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM student_profiles sp
JOIN users u ON sp.user_id = u.id
JOIN companies c ON c.name = 'BAYKAR Test'
WHERE u.email = 'student.ai@hacettepe.edu.tr';

INSERT INTO rule_violations (
    internship_id, rule_code, rule_name, phase, status, severity,
    message, detected_at, created_at
)
SELECT i.id, 'DEADLINE_SUBMISSION_WINDOW', 'Deadline Submission Window', 'APPLICATION',
       'FAILED', 'WARNING', 'Submitted after the allowed window.', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM internships i
JOIN student_profiles sp ON i.student_id = sp.id
JOIN users u ON sp.user_id = u.id
WHERE u.email = 'student.cs@hacettepe.edu.tr' AND i.course_code = 'BBM325' AND i.academic_period_id = 1;

INSERT INTO rule_violations (
    internship_id, rule_code, rule_name, phase, status, severity,
    message, detected_at, created_at
)
SELECT i.id, 'DEADLINE_SUBMISSION_WINDOW', 'Deadline Submission Window', 'APPLICATION',
       'FAILED', 'WARNING', 'Submitted after the allowed window.', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM internships i
JOIN student_profiles sp ON i.student_id = sp.id
JOIN users u ON sp.user_id = u.id
WHERE u.email = 'student.ai@hacettepe.edu.tr' AND i.course_code = 'BBM425' AND i.academic_period_id = 1;

INSERT INTO rule_violations (
    internship_id, rule_code, rule_name, phase, status, severity,
    message, detected_at, created_at
)
SELECT i.id, 'MINIMUM_DURATION', 'Minimum Duration', 'APPLICATION',
       'FAILED', 'BLOCKING', 'Internship duration is below minimum.', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM internships i
JOIN student_profiles sp ON i.student_id = sp.id
JOIN users u ON sp.user_id = u.id
WHERE u.email = 'student.ai@hacettepe.edu.tr' AND i.course_code = 'BBM425' AND i.academic_period_id = 1;

INSERT INTO rule_violations (
    internship_id, rule_code, rule_name, phase, status, severity,
    message, detected_at, created_at
)
SELECT i.id, 'DUPLICATE_ORGANIZATION', 'Duplicate Organization', 'APPLICATION',
       'FAILED', 'BLOCKING', 'Student already used this organization.', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM internships i
JOIN student_profiles sp ON i.student_id = sp.id
JOIN users u ON sp.user_id = u.id
WHERE u.email = 'student.invalid@hacettepe.edu.tr' AND i.course_code = 'BBM325' AND i.academic_period_id = 1;

INSERT INTO rule_violations (
    internship_id, rule_code, rule_name, phase, status, severity,
    message, detected_at, created_at
)
SELECT i.id, 'REQUIRED_DOCUMENTS', 'Required Documents', 'APPLICATION',
       'PASSED', 'INFO', 'All documents are present.', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM internships i
JOIN student_profiles sp ON i.student_id = sp.id
JOIN users u ON sp.user_id = u.id
WHERE u.email = 'student.ai@hacettepe.edu.tr' AND i.course_code = 'BBM325' AND i.academic_period_id = 1;
