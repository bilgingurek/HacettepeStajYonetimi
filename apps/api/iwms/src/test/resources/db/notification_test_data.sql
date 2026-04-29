-- ============================================================
-- Test fixture: notifications
-- Kullanım: @Sql(scripts = "classpath:db/notification_test_data.sql",
--               executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
-- ============================================================

DELETE FROM notifications;
DELETE FROM user_roles;
DELETE FROM users;
DELETE FROM roles;

-- ---------------------------------------------------------------
-- Roller
-- ---------------------------------------------------------------
INSERT INTO roles (name) VALUES ('COORDINATOR');
INSERT INTO roles (name) VALUES ('STUDENT');

-- ---------------------------------------------------------------
-- Kullanıcılar
-- ---------------------------------------------------------------
INSERT INTO users (email, first_name, last_name, account_status, enabled)
VALUES ('coordinator@hacettepe.edu.tr', 'Koordinator', 'Hoca', 'ACTIVE', TRUE);

INSERT INTO users (email, first_name, last_name, account_status, enabled)
VALUES ('student1@hacettepe.edu.tr', 'Ali', 'Veli', 'ACTIVE', TRUE);

INSERT INTO users (email, first_name, last_name, account_status, enabled)
VALUES ('student2@hacettepe.edu.tr', 'Ayse', 'Kaya', 'ACTIVE', TRUE);

-- ---------------------------------------------------------------
-- Kullanıcı rolleri
-- ---------------------------------------------------------------
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email = 'coordinator@hacettepe.edu.tr' AND r.name = 'COORDINATOR';

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email = 'student1@hacettepe.edu.tr' AND r.name = 'STUDENT';

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.email = 'student2@hacettepe.edu.tr' AND r.name = 'STUDENT';

-- ---------------------------------------------------------------
-- Bildirimler
-- dispatch-group-001: her iki öğrenciye toplu gönderim
-- dispatch-group-002: sadece student1'e bireysel gönderim
-- ---------------------------------------------------------------
INSERT INTO notifications (recipient_user_id, creator_user_id, dispatch_group_id, title, message, is_read, read_at, created_at, updated_at)
SELECT s.id, c.id,
       'dispatch-group-001',
       'Staj Başvuru Hatırlatması',
       'Staj başvuru süreci başlamıştır. Lütfen belgeleri yükleyiniz.',
       FALSE, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM users s, users c
WHERE s.email = 'student1@hacettepe.edu.tr'
  AND c.email = 'coordinator@hacettepe.edu.tr';

INSERT INTO notifications (recipient_user_id, creator_user_id, dispatch_group_id, title, message, is_read, read_at, created_at, updated_at)
SELECT s.id, c.id,
       'dispatch-group-001',
       'Staj Başvuru Hatırlatması',
       'Staj başvuru süreci başlamıştır. Lütfen belgeleri yükleyiniz.',
       TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM users s, users c
WHERE s.email = 'student2@hacettepe.edu.tr'
  AND c.email = 'coordinator@hacettepe.edu.tr';

INSERT INTO notifications (recipient_user_id, creator_user_id, dispatch_group_id, title, message, is_read, read_at, created_at, updated_at)
SELECT s.id, c.id,
       'dispatch-group-002',
       'Bireysel Bildirim',
       'Bu bildirim yalnızca size yönlendirilmiştir.',
       FALSE, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM users s, users c
WHERE s.email = 'student1@hacettepe.edu.tr'
  AND c.email = 'coordinator@hacettepe.edu.tr';
