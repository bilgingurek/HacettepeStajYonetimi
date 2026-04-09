ALTER TABLE notifications
    ADD COLUMN dispatch_group_id VARCHAR(64);

UPDATE notifications
SET dispatch_group_id = CONCAT('legacy-', id)
WHERE dispatch_group_id IS NULL;

ALTER TABLE notifications
    ALTER COLUMN dispatch_group_id SET NOT NULL;

CREATE INDEX idx_notifications_dispatch_group_id
    ON notifications (dispatch_group_id);
