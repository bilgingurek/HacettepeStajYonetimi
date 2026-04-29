-- ============================================================
-- V14: Seed internship data for statistics page testing
--      period_id=1, mix of statuses/course codes/violations
-- ============================================================

-- student_best (CS y4 ELIGIBLE): COMPLETED BBM325 + APPROVED BBM425
INSERT INTO internships (student_id, internship_type, course_code, academic_period_id, company_id,
                         title, start_date, end_date, working_days, current_status)
SELECT sp.id, 'MANDATORY', 'BBM325', 1, 10,
       'Backend Developer Intern', '2025-06-02', '2025-08-01', 40, 'COMPLETED'
FROM student_profiles sp JOIN users u ON sp.user_id = u.id
WHERE u.email = 'student_best@pluribus.com';

INSERT INTO internships (student_id, internship_type, course_code, academic_period_id, company_id,
                         title, start_date, end_date, working_days, current_status)
SELECT sp.id, 'MANDATORY', 'BBM425', 1, 20,
       'Full Stack Developer Intern', '2025-09-01', '2025-11-14', 50, 'APPROVED'
FROM student_profiles sp JOIN users u ON sp.user_id = u.id
WHERE u.email = 'student_best@pluribus.com';

-- student_new (EE y1 NOT_ELIGIBLE): RULE_CHECK_FAILED BBM325 + DRAFT VOLUNTARY
INSERT INTO internships (student_id, internship_type, course_code, academic_period_id, company_id,
                         title, start_date, end_date, working_days, current_status)
SELECT sp.id, 'MANDATORY', 'BBM325', 1, 10,
       'Electrical Systems Intern', '2026-06-01', '2026-08-01', 40, 'RULE_CHECK_FAILED'
FROM student_profiles sp JOIN users u ON sp.user_id = u.id
WHERE u.email = 'student_new@pluribus.com';

INSERT INTO internships (student_id, internship_type, course_code, academic_period_id, company_id,
                         title, start_date, end_date, working_days, current_status)
SELECT sp.id, 'VOLUNTARY', NULL, 1, NULL,
       NULL, NULL, NULL, NULL, 'DRAFT'
FROM student_profiles sp JOIN users u ON sp.user_id = u.id
WHERE u.email = 'student_new@pluribus.com';

-- student_me_4 (ME y4 ELIGIBLE): APPROVED BBM325 + UNDER_REVIEW BBM425
INSERT INTO internships (student_id, internship_type, course_code, academic_period_id, company_id,
                         title, start_date, end_date, working_days, current_status)
SELECT sp.id, 'MANDATORY', 'BBM325', 1, 30,
       'Mechanical Systems Intern', '2025-06-02', '2025-08-01', 40, 'APPROVED'
FROM student_profiles sp JOIN users u ON sp.user_id = u.id
WHERE u.email = 'student_me_4@pluribus.com';

INSERT INTO internships (student_id, internship_type, course_code, academic_period_id, company_id,
                         title, start_date, end_date, working_days, current_status)
SELECT sp.id, 'MANDATORY', 'BBM425', 1, 10,
       'Product Design Intern', '2025-09-01', '2025-11-14', 50, 'UNDER_REVIEW'
FROM student_profiles sp JOIN users u ON sp.user_id = u.id
WHERE u.email = 'student_me_4@pluribus.com';

-- student_ie_3 (IE y3 ELIGIBLE): REJECTED BBM325 + REVISION_REQUIRED BBM425 (15 days < min 20)
INSERT INTO internships (student_id, internship_type, course_code, academic_period_id, company_id,
                         title, start_date, end_date, working_days, current_status)
SELECT sp.id, 'MANDATORY', 'BBM325', 1, 20,
       'Operations Intern', '2025-06-02', '2025-08-01', 40, 'REJECTED'
FROM student_profiles sp JOIN users u ON sp.user_id = u.id
WHERE u.email = 'student_ie_3@pluribus.com';

INSERT INTO internships (student_id, internship_type, course_code, academic_period_id, company_id,
                         title, start_date, end_date, working_days, current_status)
SELECT sp.id, 'MANDATORY', 'BBM425', 1, 30,
       'Process Improvement Intern', '2025-09-01', '2025-10-03', 15, 'REVISION_REQUIRED'
FROM student_profiles sp JOIN users u ON sp.user_id = u.id
WHERE u.email = 'student_ie_3@pluribus.com';

-- student_cs_2 (CS y2 NOT_ELIGIBLE): UNDER_REVIEW BBM325
INSERT INTO internships (student_id, internship_type, course_code, academic_period_id, company_id,
                         title, start_date, end_date, working_days, current_status)
SELECT sp.id, 'MANDATORY', 'BBM325', 1, 10,
       'Software Development Intern', '2026-06-01', '2026-08-01', 40, 'UNDER_REVIEW'
FROM student_profiles sp JOIN users u ON sp.user_id = u.id
WHERE u.email = 'student_cs_2@pluribus.com';

-- student_suspended (CS y3 BLOCKED): APPROVED VOLUNTARY
INSERT INTO internships (student_id, internship_type, course_code, academic_period_id, company_id,
                         title, start_date, end_date, working_days, current_status)
SELECT sp.id, 'VOLUNTARY', NULL, 1, 20,
       'Data Analysis Intern', '2025-06-02', '2025-08-01', 40, 'APPROVED'
FROM student_profiles sp JOIN users u ON sp.user_id = u.id
WHERE u.email = 'student_suspended@pluribus.com';

-- ============================================================
-- Rule violations
-- ============================================================

-- student_new BBM325 RULE_CHECK_FAILED: first-year rule
INSERT INTO rule_violations (internship_id, rule_code, rule_name, phase, status, severity, message)
SELECT i.id,
       'NO_FIRST_YEAR_INTERNSHIP',
       'No Internship in First Year',
       'APPLICATION',
       'FAILED',
       'BLOCKING',
       'Students in their first year are not eligible to apply for internships.'
FROM internships i
JOIN student_profiles sp ON i.student_id = sp.id
JOIN users u ON sp.user_id = u.id
WHERE u.email = 'student_new@pluribus.com'
  AND i.current_status = 'RULE_CHECK_FAILED';

-- student_ie_3 BBM325 REJECTED: duplicate organization
INSERT INTO rule_violations (internship_id, rule_code, rule_name, phase, status, severity, message)
SELECT i.id,
       'DUPLICATE_ORGANIZATION',
       'No Duplicate Organization',
       'APPLICATION',
       'FAILED',
       'BLOCKING',
       'Student has already completed an internship at this company.'
FROM internships i
JOIN student_profiles sp ON i.student_id = sp.id
JOIN users u ON sp.user_id = u.id
WHERE u.email = 'student_ie_3@pluribus.com'
  AND i.current_status = 'REJECTED';

-- student_ie_3 BBM425 REVISION_REQUIRED: minimum duration (15 < 20)
INSERT INTO rule_violations (internship_id, rule_code, rule_name, phase, status, severity, message)
SELECT i.id,
       'MINIMUM_DURATION',
       'Minimum Internship Duration',
       'APPLICATION',
       'FAILED',
       'BLOCKING',
       'Internship duration (15 working days) is below the required minimum of 20 working days.'
FROM internships i
JOIN student_profiles sp ON i.student_id = sp.id
JOIN users u ON sp.user_id = u.id
WHERE u.email = 'student_ie_3@pluribus.com'
  AND i.current_status = 'REVISION_REQUIRED';
