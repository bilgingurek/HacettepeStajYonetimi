package com.pluribus.iwms.notification.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pluribus.iwms.auth.domain.RoleName;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.exception.UserNotFoundException;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.notification.domain.StudentNotification;
import com.pluribus.iwms.notification.dto.request.CreateStudentNotificationRequest;
import com.pluribus.iwms.notification.dto.response.NotificationRecipientResponse;
import com.pluribus.iwms.notification.dto.response.StudentNotificationResponse;
import com.pluribus.iwms.notification.exception.NotificationNotFoundException;
import com.pluribus.iwms.notification.mapper.StudentNotificationMapper;
import com.pluribus.iwms.notification.repository.StudentNotificationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudentNotificationService {

    private final StudentNotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final StudentNotificationMapper notificationMapper;

    @Transactional
    public StudentNotificationResponse createNotification(
            CreateStudentNotificationRequest request,
            String creatorEmail) {
        User creator = userRepository.findByEmailWithRoles(creatorEmail)
                .orElseThrow(() -> new UserNotFoundException(creatorEmail));

        User recipientUser = userRepository.findByIdWithRoles(request.getRecipientUserId())
                .orElseThrow(() -> new UserNotFoundException(request.getRecipientUserId().toString()));

        validateRecipientUser(recipientUser);

        StudentNotification notification = notificationMapper.toEntity(request, creator, recipientUser);
        StudentNotification savedNotification = notificationRepository.save(notification);

        return notificationMapper.toResponse(savedNotification);
    }

    @Transactional(readOnly = true)
    public List<StudentNotificationResponse> getNotificationsForStudent(String studentEmail) {
        User student = userRepository.findByEmailWithRoles(studentEmail)
                .orElseThrow(() -> new UserNotFoundException(studentEmail));

        return notificationRepository.findAllForRecipient(student.getId()).stream()
                .map(notificationMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<NotificationRecipientResponse> getStudentRecipients() {
        return userRepository.findAllByRoleName(RoleName.STUDENT).stream()
                .map(notificationMapper::toRecipientResponse)
                .toList();
    }

    @Transactional
    public StudentNotificationResponse markAsRead(Long notificationId, String studentEmail) {
        User student = userRepository.findByEmailWithRoles(studentEmail)
                .orElseThrow(() -> new UserNotFoundException(studentEmail));

        StudentNotification notification = notificationRepository.findForRecipientById(notificationId, student.getId())
                .orElseThrow(() -> new NotificationNotFoundException(notificationId));

        notification.markAsRead();

        return notificationMapper.toResponse(notification);
    }

    private void validateRecipientUser(User recipientUser) {
        if (!hasRole(recipientUser, RoleName.STUDENT)) {
            throw new IllegalArgumentException("Recipient must be a student user");
        }
    }

    private boolean hasRole(User user, RoleName roleName) {
        return user.getUserRoles().stream()
                .anyMatch(userRole -> userRole.getRole().getName() == roleName);
    }
}
