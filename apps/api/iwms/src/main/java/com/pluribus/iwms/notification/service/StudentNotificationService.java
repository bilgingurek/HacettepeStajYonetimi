package com.pluribus.iwms.notification.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pluribus.iwms.auth.domain.RoleName;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.exception.UserNotFoundException;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.notification.domain.StudentNotification;
import com.pluribus.iwms.notification.dto.request.CreateStudentNotificationRequest;
import com.pluribus.iwms.notification.dto.request.UpdateStudentNotificationRequest;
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
    public List<StudentNotificationResponse> createNotification(
            CreateStudentNotificationRequest request,
            String creatorEmail) {
        User creator = userRepository.findByEmailWithRoles(creatorEmail)
                .orElseThrow(() -> new UserNotFoundException(creatorEmail));

        List<User> recipients = resolveRecipients(request, creator);
        String dispatchGroupId = UUID.randomUUID().toString();

        List<StudentNotification> notifications = recipients.stream()
                .map(recipientUser -> notificationMapper.toEntity(request, creator, recipientUser, dispatchGroupId))
                .toList();

        return notificationRepository.saveAll(notifications).stream()
                .map(notificationMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<StudentNotificationResponse> getNotificationsCreatedBy(String creatorEmail) {
        User creator = userRepository.findByEmailWithRoles(creatorEmail)
                .orElseThrow(() -> new UserNotFoundException(creatorEmail));

        return notificationRepository.findAllCreatedBy(creator.getId()).stream()
                .map(notificationMapper::toResponse)
                .toList();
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

    @Transactional
    public List<StudentNotificationResponse> updateDispatchGroup(
            String dispatchGroupId,
            UpdateStudentNotificationRequest request,
            String creatorEmail) {
        User creator = userRepository.findByEmailWithRoles(creatorEmail)
                .orElseThrow(() -> new UserNotFoundException(creatorEmail));

        List<StudentNotification> notifications = notificationRepository
                .findAllForDispatchGroupAndCreator(dispatchGroupId, creator.getId());

        if (notifications.isEmpty()) {
            throw new NotificationNotFoundException(dispatchGroupId);
        }

        for (StudentNotification notification : notifications) {
            notification.setTitle(request.getTitle().trim());
            notification.setMessage(request.getMessage().trim());
            notification.markAsUnread();
        }

        return notificationRepository.saveAll(notifications).stream()
                .map(notificationMapper::toResponse)
                .toList();
    }

    @Transactional
    public void deleteMyNotification(Long notificationId, String studentEmail) {
        User student = userRepository.findByEmailWithRoles(studentEmail)
                .orElseThrow(() -> new UserNotFoundException(studentEmail));

        StudentNotification notification = notificationRepository
                .findForRecipientById(notificationId, student.getId())
                .orElseThrow(() -> new NotificationNotFoundException(notificationId));

        notificationRepository.delete(notification);
    }

    @Transactional
    public void deleteDispatchGroup(String dispatchGroupId, String creatorEmail) {
        User creator = userRepository.findByEmailWithRoles(creatorEmail)
                .orElseThrow(() -> new UserNotFoundException(creatorEmail));

        List<StudentNotification> notifications = notificationRepository
                .findAllForDispatchGroupAndCreator(dispatchGroupId, creator.getId());

        if (notifications.isEmpty()) {
            throw new NotificationNotFoundException(dispatchGroupId);
        }

        notificationRepository.deleteAll(notifications);
    }

    private List<User> resolveRecipients(CreateStudentNotificationRequest request, User creator) {
        if (request.isSendToAll()) {
            if (!canSendToAllStudents(creator)) {
                throw new IllegalArgumentException("Only admins and coordinators can send notifications to all students");
            }
            List<User> students = userRepository.findAllByRoleName(RoleName.STUDENT);
            if (students.isEmpty()) {
                throw new IllegalArgumentException("No student recipients found");
            }
            return students;
        }

        List<Long> ids = request.getRecipientUserIds();
        if (ids == null || ids.isEmpty()) {
            throw new IllegalArgumentException("At least one recipient is required");
        }

        List<User> recipients = ids.stream()
                .map(id -> userRepository.findByIdWithRoles(id)
                        .orElseThrow(() -> new UserNotFoundException(id.toString())))
                .toList();

        recipients.forEach(this::validateRecipientUser);
        return recipients;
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

    private boolean canSendToAllStudents(User user) {
        return hasRole(user, RoleName.ADMIN) || hasRole(user, RoleName.COORDINATOR);
    }
}
