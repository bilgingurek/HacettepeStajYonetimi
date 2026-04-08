package com.pluribus.iwms.notification.mapper;

import org.springframework.stereotype.Component;

import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.notification.domain.StudentNotification;
import com.pluribus.iwms.notification.dto.request.CreateStudentNotificationRequest;
import com.pluribus.iwms.notification.dto.response.NotificationRecipientResponse;
import com.pluribus.iwms.notification.dto.response.StudentNotificationResponse;

@Component
public class StudentNotificationMapper {

    public StudentNotification toEntity(
            CreateStudentNotificationRequest request,
            User creator,
            User recipientUser) {
        return StudentNotification.builder()
                .createdBy(creator)
                .recipientUser(recipientUser)
                .title(request.getTitle().trim())
                .message(request.getMessage().trim())
                .build();
    }

    public StudentNotificationResponse toResponse(StudentNotification notification) {
        return StudentNotificationResponse.builder()
                .id(notification.getId())
                .recipientUserId(notification.getRecipientUser().getId())
                .recipientUserEmail(notification.getRecipientUser().getEmail())
                .creatorUserId(notification.getCreatedBy().getId())
                .creatorUserEmail(notification.getCreatedBy().getEmail())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .read(notification.isRead())
                .readAt(notification.getReadAt())
                .createdAt(notification.getCreatedAt())
                .updatedAt(notification.getUpdatedAt())
                .build();
    }

    public NotificationRecipientResponse toRecipientResponse(User user) {
        return NotificationRecipientResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .displayName(user.getFirstName() + " " + user.getLastName())
                .build();
    }
}
