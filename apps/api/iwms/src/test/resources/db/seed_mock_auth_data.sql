-- Mock Auth Data Seeding
-- Passwords for all: Pluribus123!
-- BCrypt: $2y$10$jNOSsZJNplVk6NTyajsuxOtGiw5w/dJ7XaA7kZY124gl8FEXJkuXK

-- 1. Insert Users
INSERT INTO users (email, password_hash, first_name, last_name, account_status, enabled) VALUES
    ('sysadmin@pluribus.com',      '$2y$10$jNOSsZJNplVk6NTyajsuxOtGiw5w/dJ7XaA7kZY124gl8FEXJkuXK', 'System',   'Manager',  'ACTIVE',    TRUE),
    ('backup_admin@pluribus.com',  '$2y$10$jNOSsZJNplVk6NTyajsuxOtGiw5w/dJ7XaA7kZY124gl8FEXJkuXK', 'Admin',    'Two',      'ACTIVE',    TRUE),
    ('cs_coordinator@pluribus.com', '$2y$10$jNOSsZJNplVk6NTyajsuxOtGiw5w/dJ7XaA7kZY124gl8FEXJkuXK', 'Bulent',   'Hoca',     'ACTIVE',    TRUE),
    ('ee_coordinator@pluribus.com', '$2y$10$jNOSsZJNplVk6NTyajsuxOtGiw5w/dJ7XaA7kZY124gl8FEXJkuXK', 'Elif',     'Demir',    'ACTIVE',    TRUE),
    ('me_coordinator@pluribus.com', '$2y$10$jNOSsZJNplVk6NTyajsuxOtGiw5w/dJ7XaA7kZY124gl8FEXJkuXK', 'Murat',    'Ozkan',    'ACTIVE',    TRUE),
    ('ie_coordinator@pluribus.com', '$2y$10$jNOSsZJNplVk6NTyajsuxOtGiw5w/dJ7XaA7kZY124gl8FEXJkuXK', 'Sibel',    'Canli',    'ACTIVE',    TRUE),
    ('student_best@pluribus.com',  '$2y$10$jNOSsZJNplVk6NTyajsuxOtGiw5w/dJ7XaA7kZY124gl8FEXJkuXK', 'Can',      'Yilmaz',   'ACTIVE',    TRUE),
    ('student_new@pluribus.com',   '$2y$10$jNOSsZJNplVk6NTyajsuxOtGiw5w/dJ7XaA7kZY124gl8FEXJkuXK', 'Deniz',    'Celik',    'PENDING',   TRUE),
    ('student_suspended@pluribus.com', '$2y$10$jNOSsZJNplVk6NTyajsuxOtGiw5w/dJ7XaA7kZY124gl8FEXJkuXK', 'Mert', 'Kaya', 'SUSPENDED', FALSE),
    ('student_me_4@pluribus.com',  '$2y$10$jNOSsZJNplVk6NTyajsuxOtGiw5w/dJ7XaA7kZY124gl8FEXJkuXK', 'Omer',     'Buyuk',    'ACTIVE',    TRUE),
    ('student_ie_3@pluribus.com',  '$2y$10$jNOSsZJNplVk6NTyajsuxOtGiw5w/dJ7XaA7kZY124gl8FEXJkuXK', 'Lale',     'Akca',     'ACTIVE',    TRUE),
    ('student_cs_2@pluribus.com',  '$2y$10$jNOSsZJNplVk6NTyajsuxOtGiw5w/dJ7XaA7kZY124gl8FEXJkuXK', 'Fatih',    'Sert',     'ACTIVE',    TRUE),
    ('ta01@pluribus.com',          '$2y$10$jNOSsZJNplVk6NTyajsuxOtGiw5w/dJ7XaA7kZY124gl8FEXJkuXK', 'Selin',    'Aras',     'ACTIVE',    TRUE),
    ('ta_me@pluribus.com',         '$2y$10$jNOSsZJNplVk6NTyajsuxOtGiw5w/dJ7XaA7kZY124gl8FEXJkuXK', 'Kaan',     'Yurt',     'ACTIVE',    TRUE),
    ('supervisor_external@mock.com', '$2y$10$jNOSsZJNplVk6NTyajsuxOtGiw5w/dJ7XaA7kZY124gl8FEXJkuXK', 'Ahmet',  'Bey',      'ACTIVE',    TRUE),
    ('supervisor_tech@mock.com',     '$2y$10$jNOSsZJNplVk6NTyajsuxOtGiw5w/dJ7XaA7kZY124gl8FEXJkuXK', 'Sarah',  'Connor',   'ACTIVE',    TRUE);

-- 2. Assign Roles
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email IN ('sysadmin@pluribus.com', 'backup_admin@pluribus.com') AND r.name = 'ADMIN';

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email IN ('cs_coordinator@pluribus.com', 'ee_coordinator@pluribus.com', 'me_coordinator@pluribus.com', 'ie_coordinator@pluribus.com') AND r.name = 'COORDINATOR';

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email LIKE 'student_%@pluribus.com' AND r.name = 'STUDENT';

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email IN ('ta01@pluribus.com', 'ta_me@pluribus.com') AND r.name = 'TEACHING_ASSISTANT';

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email IN ('supervisor_external@mock.com', 'supervisor_tech@mock.com') AND r.name = 'SUPERVISOR';

-- 3. Create Profiles
-- Admin Profiles
INSERT INTO admin_profiles (user_id, profile_status)
SELECT id, 'ACTIVE' FROM users WHERE email IN ('sysadmin@pluribus.com', 'backup_admin@pluribus.com');

-- Coordinator Profiles
INSERT INTO coordinator_profiles (user_id, department, profile_status)
SELECT id, 'Computer Engineering', 'ACTIVE' FROM users WHERE email = 'cs_coordinator@pluribus.com';

INSERT INTO coordinator_profiles (user_id, department, profile_status)
SELECT id, 'Electrical Engineering', 'ACTIVE' FROM users WHERE email = 'ee_coordinator@pluribus.com';

INSERT INTO coordinator_profiles (user_id, department, profile_status)
SELECT id, 'Mechanical Engineering', 'ACTIVE' FROM users WHERE email = 'me_coordinator@pluribus.com';

INSERT INTO coordinator_profiles (user_id, department, profile_status)
SELECT id, 'Industrial Engineering', 'ACTIVE' FROM users WHERE email = 'ie_coordinator@pluribus.com';

-- Student Profiles
INSERT INTO student_profiles (user_id, student_number, department, class_year, mandatory_internship_eligibility_status)
SELECT id, '22000001', 'Computer Engineering', 4, 'ELIGIBLE' 
FROM users WHERE email = 'student_best@pluribus.com';

INSERT INTO student_profiles (user_id, student_number, department, class_year, mandatory_internship_eligibility_status)
SELECT id, '22000002', 'Electrical Engineering', 1, 'NOT_ELIGIBLE' 
FROM users WHERE email = 'student_new@pluribus.com';

INSERT INTO student_profiles (user_id, student_number, department, class_year, mandatory_internship_eligibility_status)
SELECT id, '22000003', 'Computer Engineering', 3, 'BLOCKED' 
FROM users WHERE email = 'student_suspended@pluribus.com';

INSERT INTO student_profiles (user_id, student_number, department, class_year, mandatory_internship_eligibility_status)
SELECT id, '22000004', 'Mechanical Engineering', 4, 'ELIGIBLE' 
FROM users WHERE email = 'student_me_4@pluribus.com';

INSERT INTO student_profiles (user_id, student_number, department, class_year, mandatory_internship_eligibility_status)
SELECT id, '22000005', 'Industrial Engineering', 3, 'ELIGIBLE' 
FROM users WHERE email = 'student_ie_3@pluribus.com';

INSERT INTO student_profiles (user_id, student_number, department, class_year, mandatory_internship_eligibility_status)
SELECT id, '22000006', 'Computer Engineering', 2, 'NOT_ELIGIBLE' 
FROM users WHERE email = 'student_cs_2@pluribus.com';

-- TA Profiles
INSERT INTO teaching_assistant_profiles (user_id, department, profile_status)
SELECT id, 'Computer Engineering', 'ACTIVE' FROM users WHERE email = 'ta01@pluribus.com';

INSERT INTO teaching_assistant_profiles (user_id, department, profile_status)
SELECT id, 'Mechanical Engineering', 'ACTIVE' FROM users WHERE email = 'ta_me@pluribus.com';


-- 4. Sample Supervisor Access Codes
-- token_hash is SHA-256 for "mock-token-1" and "mock-token-2"
-- verification_code_hash is SHA-256 for "123456"
INSERT INTO supervisor_access_codes (token_hash, verification_code_hash, supervisor_email, internship_id, expires_at, used)
VALUES 
    ('14022a16d5162747bb7718e474534839849ef9d443f6087790b4d45869400033', -- SHA256(mock-token-1)
     '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', -- SHA256(123456)
     'supervisor_external@mock.com', 1, NOW() + INTERVAL '1 hour', FALSE),
     
    ('6841315842858b73a3889c2560875c742c0fe958a74e503378602b936d07d1fd', -- SHA256(mock-token-2)
     '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', -- SHA256(123456)
     'other_supervisor@company.com', 1, NOW() - INTERVAL '1 hour', FALSE); -- Expired one
