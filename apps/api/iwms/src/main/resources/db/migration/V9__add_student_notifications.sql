CREATE TABLE notifications (
                               id BIGSERIAL NOT NULL,
                               recipient_user_id BIGINT NOT NULL,
                               creator_user_id BIGINT NOT NULL,
                               title VARCHAR(150) NOT NULL,
                               message TEXT NOT NULL,
                               is_read BOOLEAN NOT NULL DEFAULT FALSE,
                               read_at TIMESTAMPTZ,
                               created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                               updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

                               CONSTRAINT pk_notifications PRIMARY KEY (id),
                               CONSTRAINT fk_notifications_recipient_user
                                   FOREIGN KEY (recipient_user_id) REFERENCES users (id),
                               CONSTRAINT fk_notifications_creator_user
                                   FOREIGN KEY (creator_user_id) REFERENCES users (id),
                               CONSTRAINT chk_notifications_title_not_blank
                                   CHECK (LENGTH(BTRIM(title)) > 0),
                               CONSTRAINT chk_notifications_message_not_blank
                                   CHECK (LENGTH(BTRIM(message)) > 0),
                               CONSTRAINT chk_notifications_read_state
                                   CHECK (
                                       (is_read = FALSE AND read_at IS NULL)
                                           OR
                                       (is_read = TRUE)
                                   )
);

CREATE INDEX idx_notifications_recipient_user_id
    ON notifications (recipient_user_id);
CREATE INDEX idx_notifications_creator_user_id
    ON notifications (creator_user_id);
CREATE INDEX idx_notifications_is_read
    ON notifications (is_read);
CREATE INDEX idx_notifications_created_at
    ON notifications (created_at DESC);
