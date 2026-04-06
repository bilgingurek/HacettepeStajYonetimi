-- Add test student users for local development
INSERT INTO users (email, password_hash, first_name, last_name, account_status, enabled) VALUES
    ('demirayysf18@gmail.com',        NULL, 'Yusuf', 'Demiray', 'PENDING', TRUE),
    ('yusufdemiray@hacettepe.edu.tr', NULL, 'Yusuf', 'Demiray', 'PENDING', TRUE);

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email = 'demirayysf18@gmail.com' AND r.name = 'STUDENT';

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email = 'yusufdemiray@hacettepe.edu.tr' AND r.name = 'STUDENT';
