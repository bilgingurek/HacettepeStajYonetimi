-- Seed users (all start as ACTIVE since these are pre-loaded department accounts)
INSERT INTO users (email, password_hash, first_name, last_name, account_status, enabled) VALUES
    ('admin@cs.edu',        NULL, 'System',   'Admin',       'PENDING', TRUE),
    ('coordinator@cs.edu',  NULL, 'Ayse',     'Yilmaz',      'PENDING', TRUE),
    ('ta@cs.edu',           NULL, 'Mehmet',   'Kaya',        'PENDING', TRUE),
    ('student1@cs.edu',     NULL, 'Ali',      'Demir',       'PENDING', TRUE),
    ('student2@cs.edu',     NULL, 'Zeynep',   'Celik',       'PENDING', TRUE),
    ('supervisor@cs.edu',   NULL, 'Hasan',    'Ozturk',      'PENDING', TRUE);

-- Assign roles
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email = 'admin@cs.edu'       AND r.name = 'ADMIN';

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email = 'coordinator@cs.edu' AND r.name = 'COORDINATOR';

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email = 'ta@cs.edu'          AND r.name = 'TEACHING_ASSISTANT';

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email = 'student1@cs.edu'    AND r.name = 'STUDENT';

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email = 'student2@cs.edu'    AND r.name = 'STUDENT';

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email = 'supervisor@cs.edu'  AND r.name = 'SUPERVISOR';