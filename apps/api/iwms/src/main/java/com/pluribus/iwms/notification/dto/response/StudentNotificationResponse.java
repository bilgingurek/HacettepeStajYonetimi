package com.pluribus.iwms.notification.dto.response;

import java.time.Instant;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class StudentNotificationResponse {

    private Long id;
    private String dispatchGroupId;
    private Long recipientUserId;
    private String recipientUserEmail;
    private String recipientUserDisplayName;
    private Long creatorUserId;
    private String creatorUserEmail;
    private String creatorUserDisplayName;
    private String title;
    private String message;
    private boolean read;
    private Instant readAt;
    private Instant createdAt;
    private Instant updatedAt;
}
