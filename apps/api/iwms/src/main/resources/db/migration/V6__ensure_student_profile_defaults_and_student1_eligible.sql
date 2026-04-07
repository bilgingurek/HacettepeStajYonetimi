-- Ensure student1 is explicitly eligible and student2 is explicitly not eligible.
-- Also backfill nullable profile fields with safe defaults.

-- student1@cs.edu -> ELIGIBLE
INSERT INTO student_profiles (user_id, student_number, department, class_year, program_type, mandatory_internship_eligibility_status)
SELECT u.id, '2024-8812', 'Computer Science', 3, 'BSc', 'ELIGIBLE'
FROM users u
WHERE u.email = 'student1@cs.edu'
ON CONFLICT (user_id) DO UPDATE
SET mandatory_internship_eligibility_status = 'ELIGIBLE',
    department = COALESCE(student_profiles.department, 'Computer Science'),
    class_year = COALESCE(student_profiles.class_year, 3),
    program_type = COALESCE(student_profiles.program_type, 'BSc'),
    updated_at = NOW();

-- student2@cs.edu -> NOT_ELIGIBLE
INSERT INTO student_profiles (user_id, student_number, department, class_year, program_type, mandatory_internship_eligibility_status)
SELECT u.id, '2024-8820', 'Computer Science', 2, 'BSc', 'NOT_ELIGIBLE'
FROM users u
WHERE u.email = 'student2@cs.edu'
ON CONFLICT (user_id) DO UPDATE
SET mandatory_internship_eligibility_status = 'NOT_ELIGIBLE',
    department = COALESCE(student_profiles.department, 'Computer Science'),
    class_year = COALESCE(student_profiles.class_year, 2),
    program_type = COALESCE(student_profiles.program_type, 'BSc'),
    updated_at = NOW();

-- Defensive defaults for any existing rows that may have nullable fields.
UPDATE student_profiles
SET department = COALESCE(department, 'Computer Science'),
    class_year = COALESCE(class_year, 1),
    program_type = COALESCE(program_type, 'BSc'),
    updated_at = NOW()
WHERE department IS NULL OR class_year IS NULL OR program_type IS NULL;

