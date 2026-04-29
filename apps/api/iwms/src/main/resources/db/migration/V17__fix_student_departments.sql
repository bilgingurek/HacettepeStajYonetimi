-- V16: Fix student department values to only use the two valid departments
-- System supports: Computer Engineering, Artificial Intelligence Engineering

UPDATE student_profiles
SET department = 'Artificial Intelligence Engineering'
WHERE department IN ('Electrical Engineering', 'Mechanical Engineering', 'Industrial Engineering');
