-- Demo credentials for local development:
-- admin@cs.edu        / Pluribus123!
-- student1@cs.edu     / Pluribus123!
-- coordinator@cs.edu  / Pluribus123!
-- ta@cs.edu           / Pluribus123!
-- supervisor@cs.edu   / Pluribus123!

UPDATE users
SET password_hash = '$2y$10$jNOSsZJNplVk6NTyajsuxOtGiw5w/dJ7XaA7kZY124gl8FEXJkuXK',
    account_status = 'ACTIVE',
    enabled = TRUE
WHERE email IN (
    'admin@cs.edu',
    'student1@cs.edu',
    'coordinator@cs.edu',
    'ta@cs.edu',
    'supervisor@cs.edu'
);
