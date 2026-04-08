package com.pluribus.iwms.notification.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class NotificationRecipientResponse {

    private Long userId;
    private String email;
    private String displayName;
}
