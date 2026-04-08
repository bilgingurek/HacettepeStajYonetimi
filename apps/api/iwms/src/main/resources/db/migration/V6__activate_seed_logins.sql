-- Demo credentials for local development:
-- admin@cs.edu / Pluribus123!
-- student1@cs.edu / Pluribus123!

UPDATE users
SET password_hash = '$2y$10$jNOSsZJNplVk6NTyajsuxOtGiw5w/dJ7XaA7kZY124gl8FEXJkuXK',
    account_status = 'ACTIVE',
    enabled = TRUE
WHERE email = 'admin@cs.edu';

UPDATE users
SET password_hash = '$2y$10$jNOSsZJNplVk6NTyajsuxOtGiw5w/dJ7XaA7kZY124gl8FEXJkuXK',
    account_status = 'ACTIVE',
    enabled = TRUE
WHERE email = 'student1@cs.edu';
