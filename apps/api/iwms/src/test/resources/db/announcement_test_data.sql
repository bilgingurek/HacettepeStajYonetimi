-- ============================================================
-- Test fixture: internship_announcements
-- Kullanım: @Sql(scripts = "classpath:db/announcement_test_data.sql",
--               executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
-- ============================================================

-- Her testten önce temizlik yapılır (Testcontainers / @Transactional rollback ile birlikte çalışır)
DELETE FROM internship_announcements;

-- ---------------------------------------------------------------
-- Admin kullanıcısı (V2__seed_users.sql'den türetilmiştir;
-- gerçek DB'de zaten mevcut olduğundan sadece referans olarak bırakılmıştır)
-- ---------------------------------------------------------------
-- created_by FK için admin kullanıcısının id'si (V2 seed'e göre ilk kullanıcı)
-- Testcontainers ortamında aşağıdaki INSERT'i aktif edin:
-- INSERT INTO users (id, email, first_name, last_name, account_status, enabled)
-- VALUES (1, 'admin@cs.edu', 'System', 'Admin', 'ACTIVE', TRUE)
-- ON CONFLICT (email) DO NOTHING;

-- ---------------------------------------------------------------
-- Aktif ilanlar
-- ---------------------------------------------------------------
INSERT INTO internship_announcements (title, content, company_name, application_deadline, created_by, is_active)
SELECT
    'Summer Internship 2025',
    'Apply now for our summer internship program. Work with top engineers and gain hands-on experience.',
    'Pluribus Tech',
    '2025-05-01',
    u.id,
    TRUE
FROM users u
WHERE u.email = 'admin@cs.edu';

INSERT INTO internship_announcements (title, content, company_name, application_deadline, created_by, is_active)
SELECT
    'Winter Internship 2025',
    'Join our winter cohort. Remote-friendly position with mentorship opportunities.',
    'TechCorp A.Ş.',
    '2025-11-30',
    u.id,
    TRUE
FROM users u
WHERE u.email = 'admin@cs.edu';

INSERT INTO internship_announcements (title, content, company_name, application_deadline, created_by, is_active)
SELECT
    'Research Internship — No Deadline',
    'Open-ended research internship with no application deadline. Suitable for graduate students.',
    NULL,
    NULL,
    u.id,
    TRUE
FROM users u
WHERE u.email = 'admin@cs.edu';

-- ---------------------------------------------------------------
-- Pasif (deactivated) ilan
-- ---------------------------------------------------------------
INSERT INTO internship_announcements (title, content, company_name, application_deadline, created_by, is_active)
SELECT
    'Closed Internship 2024',
    'This internship program has ended.',
    'OldCo Ltd.',
    '2024-01-31',
    u.id,
    FALSE
FROM users u
WHERE u.email = 'admin@cs.edu';
