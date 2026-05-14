package com.pluribus.iwms.notification.service;

import com.pluribus.iwms.auth.domain.Role;
import com.pluribus.iwms.auth.domain.RoleName;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.domain.UserRole;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("StudentNotificationService Unit Tests")
class StudentNotificationServiceTest {

    @Mock
    private StudentNotificationRepository notificationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private StudentNotificationMapper notificationMapper;

    @InjectMocks
    private StudentNotificationService notificationService;

    private User coordinator;
    private User admin;
    private User student1;
    private User student2;
    private StudentNotification notification1;
    private StudentNotificationResponse response1;

    @BeforeEach
    void setUp() {
        Role studentRole = Role.builder().id(1L).name(RoleName.STUDENT).build();
        Role coordinatorRole = Role.builder().id(2L).name(RoleName.COORDINATOR).build();
        Role adminRole = Role.builder().id(3L).name(RoleName.ADMIN).build();

        student1 = User.builder().id(10L).email("student1@hacettepe.edu.tr")
                .firstName("Ali").lastName("Veli").build();
        student1.getUserRoles().add(UserRole.builder().user(student1).role(studentRole).build());

        student2 = User.builder().id(11L).email("student2@hacettepe.edu.tr")
                .firstName("Ayse").lastName("Kaya").build();
        student2.getUserRoles().add(UserRole.builder().user(student2).role(studentRole).build());

        coordinator = User.builder().id(20L).email("coordinator@hacettepe.edu.tr")
                .firstName("Koordinator").lastName("Hoca").build();
        coordinator.getUserRoles().add(UserRole.builder().user(coordinator).role(coordinatorRole).build());

        admin = User.builder().id(30L).email("admin@hacettepe.edu.tr")
                .firstName("Admin").lastName("User").build();
        admin.getUserRoles().add(UserRole.builder().user(admin).role(adminRole).build());

        notification1 = StudentNotification.builder()
                .id(1L).recipientUser(student1).createdBy(coordinator)
                .dispatchGroupId("dispatch-abc").title("Başlık").message("Mesaj").build();

        response1 = StudentNotificationResponse.builder()
                .id(1L).dispatchGroupId("dispatch-abc")
                .recipientUserId(student1.getId()).title("Başlık").message("Mesaj").read(false).build();
    }

    // ==================== createNotification ====================

    @Test
    @DisplayName("createNotification - bilinmeyen creator için UserNotFoundException fırlatmalı")
    void createNotification_shouldThrow_whenCreatorNotFound() {
        when(userRepository.findByEmailWithRoles("ghost@test.com")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> notificationService.createNotification(buildCreateRequest(student1.getId(), false), "ghost@test.com"));

        verify(notificationRepository, never()).saveAll(any());
    }

    @Test
    @DisplayName("createNotification - sendToAll=false, tek öğrenciye bildirim oluşturmalı")
    void createNotification_shouldCreateSingleNotification_whenSendToAllFalse() {
        when(userRepository.findByEmailWithRoles(coordinator.getEmail())).thenReturn(Optional.of(coordinator));
        when(userRepository.findByIdWithRoles(student1.getId())).thenReturn(Optional.of(student1));
        when(notificationMapper.toEntity(any(), eq(coordinator), eq(student1), anyString())).thenReturn(notification1);
        when(notificationRepository.saveAll(anyList())).thenReturn(List.of(notification1));
        when(notificationMapper.toResponse(notification1)).thenReturn(response1);

        List<StudentNotificationResponse> result =
                notificationService.createNotification(buildCreateRequest(student1.getId(), false), coordinator.getEmail());

        assertEquals(1, result.size());
        verify(notificationRepository).saveAll(argThat(list -> ((List<?>) list).size() == 1));
    }

    @Test
    @DisplayName("createNotification - sendToAll=true, tüm öğrencilere bildirim gönderilmeli")
    void createNotification_shouldCreateNotificationsForAllStudents_whenSendToAllTrue() {
        StudentNotification notif2 = StudentNotification.builder()
                .id(2L).recipientUser(student2).createdBy(coordinator)
                .dispatchGroupId("dispatch-abc").title("Başlık").message("Mesaj").build();
        StudentNotificationResponse resp2 = StudentNotificationResponse.builder().id(2L).build();

        when(userRepository.findByEmailWithRoles(coordinator.getEmail())).thenReturn(Optional.of(coordinator));
        when(userRepository.findAllByRoleName(RoleName.STUDENT)).thenReturn(List.of(student1, student2));
        when(notificationMapper.toEntity(any(), eq(coordinator), eq(student1), anyString())).thenReturn(notification1);
        when(notificationMapper.toEntity(any(), eq(coordinator), eq(student2), anyString())).thenReturn(notif2);
        when(notificationRepository.saveAll(anyList())).thenReturn(List.of(notification1, notif2));
        when(notificationMapper.toResponse(notification1)).thenReturn(response1);
        when(notificationMapper.toResponse(notif2)).thenReturn(resp2);

        List<StudentNotificationResponse> result =
                notificationService.createNotification(buildCreateRequest(null, true), coordinator.getEmail());

        assertEquals(2, result.size());
        verify(notificationRepository).saveAll(argThat(list -> ((List<?>) list).size() == 2));
    }

    @Test
    @DisplayName("createNotification - sendToAll=true ama öğrenci yoksa IllegalArgumentException fırlatmalı")
    void createNotification_shouldThrow_whenSendToAllButNoStudentsExist() {
        when(userRepository.findByEmailWithRoles(coordinator.getEmail())).thenReturn(Optional.of(coordinator));
        when(userRepository.findAllByRoleName(RoleName.STUDENT)).thenReturn(List.of());

        assertThrows(IllegalArgumentException.class,
                () -> notificationService.createNotification(buildCreateRequest(null, true), coordinator.getEmail()));
    }

    @Test
    @DisplayName("createNotification - sendToAll=false ve recipientId null ise IllegalArgumentException fırlatmalı")
    void createNotification_shouldThrow_whenRecipientIdNullAndSendToAllFalse() {
        when(userRepository.findByEmailWithRoles(coordinator.getEmail())).thenReturn(Optional.of(coordinator));

        assertThrows(IllegalArgumentException.class,
                () -> notificationService.createNotification(buildCreateRequest(null, false), coordinator.getEmail()));
    }

    @Test
    @DisplayName("createNotification - alıcı STUDENT değilse IllegalArgumentException fırlatmalı")
    void createNotification_shouldThrow_whenRecipientIsNotStudent() {
        when(userRepository.findByEmailWithRoles(coordinator.getEmail())).thenReturn(Optional.of(coordinator));
        when(userRepository.findByIdWithRoles(coordinator.getId())).thenReturn(Optional.of(coordinator));

        assertThrows(IllegalArgumentException.class,
                () -> notificationService.createNotification(buildCreateRequest(coordinator.getId(), false), coordinator.getEmail()));
    }

    @Test
    @DisplayName("createNotification - alıcı kullanıcı bulunamazsa UserNotFoundException fırlatmalı")
    void createNotification_shouldThrow_whenRecipientNotFound() {
        when(userRepository.findByEmailWithRoles(coordinator.getEmail())).thenReturn(Optional.of(coordinator));
        when(userRepository.findByIdWithRoles(999L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> notificationService.createNotification(buildCreateRequest(999L, false), coordinator.getEmail()));
    }

    @Test
    @DisplayName("createNotification - STUDENT rolü sendToAll=true yapamaz, IllegalArgumentException fırlatmalı")
    void createNotification_shouldThrow_whenStudentTriesToSendToAll() {
        when(userRepository.findByEmailWithRoles(student1.getEmail())).thenReturn(Optional.of(student1));

        assertThrows(IllegalArgumentException.class,
                () -> notificationService.createNotification(buildCreateRequest(null, true), student1.getEmail()));
    }

    @Test
    @DisplayName("createNotification - ADMIN sendToAll=true yapabilmeli")
    void createNotification_shouldAllow_whenAdminSendsToAll() {
        StudentNotification adminNotif = StudentNotification.builder()
                .id(5L).recipientUser(student1).createdBy(admin)
                .dispatchGroupId("admin-dispatch").title("Admin Duyuru").message("Mesaj").build();
        StudentNotificationResponse adminResp = StudentNotificationResponse.builder().id(5L).build();

        when(userRepository.findByEmailWithRoles(admin.getEmail())).thenReturn(Optional.of(admin));
        when(userRepository.findAllByRoleName(RoleName.STUDENT)).thenReturn(List.of(student1));
        when(notificationMapper.toEntity(any(), eq(admin), eq(student1), anyString())).thenReturn(adminNotif);
        when(notificationRepository.saveAll(anyList())).thenReturn(List.of(adminNotif));
        when(notificationMapper.toResponse(adminNotif)).thenReturn(adminResp);

        List<StudentNotificationResponse> result =
                notificationService.createNotification(buildCreateRequest(null, true), admin.getEmail());

        assertEquals(1, result.size());
    }

    // ==================== getNotificationsCreatedBy ====================

    @Test
    @DisplayName("getNotificationsCreatedBy - bilinmeyen creator için UserNotFoundException fırlatmalı")
    void getNotificationsCreatedBy_shouldThrow_whenCreatorNotFound() {
        when(userRepository.findByEmailWithRoles("ghost@test.com")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> notificationService.getNotificationsCreatedBy("ghost@test.com"));
    }

    @Test
    @DisplayName("getNotificationsCreatedBy - koordinatörün oluşturduğu bildirimleri döndürmeli")
    void getNotificationsCreatedBy_shouldReturnCreatedNotifications() {
        when(userRepository.findByEmailWithRoles(coordinator.getEmail())).thenReturn(Optional.of(coordinator));
        when(notificationRepository.findAllCreatedBy(coordinator.getId())).thenReturn(List.of(notification1));
        when(notificationMapper.toResponse(notification1)).thenReturn(response1);

        List<StudentNotificationResponse> result =
                notificationService.getNotificationsCreatedBy(coordinator.getEmail());

        assertEquals(1, result.size());
        verify(notificationRepository).findAllCreatedBy(coordinator.getId());
    }

    @Test
    @DisplayName("getNotificationsCreatedBy - hiç bildirim yoksa boş liste döndürmeli")
    void getNotificationsCreatedBy_shouldReturnEmptyList_whenNoNotifications() {
        when(userRepository.findByEmailWithRoles(coordinator.getEmail())).thenReturn(Optional.of(coordinator));
        when(notificationRepository.findAllCreatedBy(coordinator.getId())).thenReturn(List.of());

        assertTrue(notificationService.getNotificationsCreatedBy(coordinator.getEmail()).isEmpty());
    }

    // ==================== getNotificationsForStudent ====================

    @Test
    @DisplayName("getNotificationsForStudent - bilinmeyen öğrenci için UserNotFoundException fırlatmalı")
    void getNotificationsForStudent_shouldThrow_whenStudentNotFound() {
        when(userRepository.findByEmailWithRoles("ghost@test.com")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> notificationService.getNotificationsForStudent("ghost@test.com"));
    }

    @Test
    @DisplayName("getNotificationsForStudent - öğrencinin bildirimlerini döndürmeli")
    void getNotificationsForStudent_shouldReturnStudentNotifications() {
        when(userRepository.findByEmailWithRoles(student1.getEmail())).thenReturn(Optional.of(student1));
        when(notificationRepository.findAllForRecipient(student1.getId())).thenReturn(List.of(notification1));
        when(notificationMapper.toResponse(notification1)).thenReturn(response1);

        List<StudentNotificationResponse> result =
                notificationService.getNotificationsForStudent(student1.getEmail());

        assertEquals(1, result.size());
        verify(notificationRepository).findAllForRecipient(student1.getId());
    }

    @Test
    @DisplayName("getNotificationsForStudent - hiç bildirim yoksa boş liste döndürmeli")
    void getNotificationsForStudent_shouldReturnEmptyList_whenNoNotifications() {
        when(userRepository.findByEmailWithRoles(student1.getEmail())).thenReturn(Optional.of(student1));
        when(notificationRepository.findAllForRecipient(student1.getId())).thenReturn(List.of());

        assertTrue(notificationService.getNotificationsForStudent(student1.getEmail()).isEmpty());
    }

    // ==================== getStudentRecipients ====================

    @Test
    @DisplayName("getStudentRecipients - tüm STUDENT rolündeki kullanıcıları döndürmeli")
    void getStudentRecipients_shouldReturnAllStudents() {
        NotificationRecipientResponse r1 = NotificationRecipientResponse.builder()
                .userId(student1.getId()).email(student1.getEmail()).displayName("Ali Veli").build();
        NotificationRecipientResponse r2 = NotificationRecipientResponse.builder()
                .userId(student2.getId()).email(student2.getEmail()).displayName("Ayse Kaya").build();

        when(userRepository.findAllByRoleName(RoleName.STUDENT)).thenReturn(List.of(student1, student2));
        when(notificationMapper.toRecipientResponse(student1)).thenReturn(r1);
        when(notificationMapper.toRecipientResponse(student2)).thenReturn(r2);

        List<NotificationRecipientResponse> result = notificationService.getStudentRecipients();

        assertEquals(2, result.size());
        verify(userRepository).findAllByRoleName(RoleName.STUDENT);
    }

    @Test
    @DisplayName("getStudentRecipients - hiç öğrenci yoksa boş liste döndürmeli")
    void getStudentRecipients_shouldReturnEmptyList_whenNoStudents() {
        when(userRepository.findAllByRoleName(RoleName.STUDENT)).thenReturn(List.of());

        assertTrue(notificationService.getStudentRecipients().isEmpty());
    }

    // ==================== markAsRead ====================

    @Test
    @DisplayName("markAsRead - bilinmeyen öğrenci için UserNotFoundException fırlatmalı")
    void markAsRead_shouldThrow_whenStudentNotFound() {
        when(userRepository.findByEmailWithRoles("ghost@test.com")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> notificationService.markAsRead(1L, "ghost@test.com"));
    }

    @Test
    @DisplayName("markAsRead - bildirim bulunamazsa NotificationNotFoundException fırlatmalı")
    void markAsRead_shouldThrow_whenNotificationNotFound() {
        when(userRepository.findByEmailWithRoles(student1.getEmail())).thenReturn(Optional.of(student1));
        when(notificationRepository.findForRecipientById(999L, student1.getId())).thenReturn(Optional.empty());

        assertThrows(NotificationNotFoundException.class,
                () -> notificationService.markAsRead(999L, student1.getEmail()));
    }

    @Test
    @DisplayName("markAsRead - başka öğrencinin bildirimi için NotificationNotFoundException fırlatmalı")
    void markAsRead_shouldThrow_whenNotificationBelongsToAnotherStudent() {
        when(userRepository.findByEmailWithRoles(student2.getEmail())).thenReturn(Optional.of(student2));
        when(notificationRepository.findForRecipientById(notification1.getId(), student2.getId()))
                .thenReturn(Optional.empty());

        assertThrows(NotificationNotFoundException.class,
                () -> notificationService.markAsRead(notification1.getId(), student2.getEmail()));
    }

    @Test
    @DisplayName("markAsRead - okunmamış bildiriyi okundu olarak işaretlemeli")
    void markAsRead_shouldMarkNotificationAsRead() {
        assertFalse(notification1.isRead());

        when(userRepository.findByEmailWithRoles(student1.getEmail())).thenReturn(Optional.of(student1));
        when(notificationRepository.findForRecipientById(notification1.getId(), student1.getId()))
                .thenReturn(Optional.of(notification1));
        when(notificationMapper.toResponse(notification1)).thenReturn(response1);

        notificationService.markAsRead(notification1.getId(), student1.getEmail());

        assertTrue(notification1.isRead());
        assertNotNull(notification1.getReadAt());
    }

    @Test
    @DisplayName("markAsRead - zaten okunmuş bildirimde readAt değişmemeli (no-op)")
    void markAsRead_shouldBeNoOp_whenAlreadyRead() {
        Instant firstReadAt = Instant.now().minusSeconds(300);
        notification1.setRead(true);
        notification1.setReadAt(firstReadAt);

        when(userRepository.findByEmailWithRoles(student1.getEmail())).thenReturn(Optional.of(student1));
        when(notificationRepository.findForRecipientById(notification1.getId(), student1.getId()))
                .thenReturn(Optional.of(notification1));
        when(notificationMapper.toResponse(notification1)).thenReturn(response1);

        notificationService.markAsRead(notification1.getId(), student1.getEmail());

        assertEquals(firstReadAt, notification1.getReadAt());
    }

    // ==================== updateDispatchGroup ====================

    @Test
    @DisplayName("updateDispatchGroup - bilinmeyen creator için UserNotFoundException fırlatmalı")
    void updateDispatchGroup_shouldThrow_whenCreatorNotFound() {
        when(userRepository.findByEmailWithRoles("ghost@test.com")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> notificationService.updateDispatchGroup("dispatch-abc", buildUpdateRequest("Başlık", "Mesaj"), "ghost@test.com"));
    }

    @Test
    @DisplayName("updateDispatchGroup - dispatch grubu bulunamazsa NotificationNotFoundException fırlatmalı")
    void updateDispatchGroup_shouldThrow_whenDispatchGroupNotFound() {
        when(userRepository.findByEmailWithRoles(coordinator.getEmail())).thenReturn(Optional.of(coordinator));
        when(notificationRepository.findAllForDispatchGroupAndCreator("non-existent", coordinator.getId()))
                .thenReturn(List.of());

        assertThrows(NotificationNotFoundException.class,
                () -> notificationService.updateDispatchGroup("non-existent", buildUpdateRequest("Başlık", "Mesaj"), coordinator.getEmail()));
    }

    @Test
    @DisplayName("updateDispatchGroup - başka yaratıcının dispatch grubunu güncelleyememeli")
    void updateDispatchGroup_shouldThrow_whenDispatchBelongsToAnotherCreator() {
        when(userRepository.findByEmailWithRoles(admin.getEmail())).thenReturn(Optional.of(admin));
        when(notificationRepository.findAllForDispatchGroupAndCreator("dispatch-abc", admin.getId()))
                .thenReturn(List.of());

        assertThrows(NotificationNotFoundException.class,
                () -> notificationService.updateDispatchGroup("dispatch-abc", buildUpdateRequest("Yeni", "Mesaj"), admin.getEmail()));
    }

    @Test
    @DisplayName("updateDispatchGroup - başlık ve mesajı güncellemeli ve bildirimleri unread yapmalı")
    void updateDispatchGroup_shouldUpdateAndMarkUnread() {
        notification1.setRead(true);
        notification1.setReadAt(Instant.now().minusSeconds(60));

        when(userRepository.findByEmailWithRoles(coordinator.getEmail())).thenReturn(Optional.of(coordinator));
        when(notificationRepository.findAllForDispatchGroupAndCreator("dispatch-abc", coordinator.getId()))
                .thenReturn(List.of(notification1));
        when(notificationRepository.saveAll(anyList())).thenReturn(List.of(notification1));
        when(notificationMapper.toResponse(notification1)).thenReturn(response1);

        notificationService.updateDispatchGroup("dispatch-abc", buildUpdateRequest("Güncel Başlık", "Güncel Mesaj"), coordinator.getEmail());

        assertEquals("Güncel Başlık", notification1.getTitle());
        assertEquals("Güncel Mesaj", notification1.getMessage());
        assertFalse(notification1.isRead());
        assertNull(notification1.getReadAt());
    }

    @Test
    @DisplayName("updateDispatchGroup - başlık ve mesajdaki baştaki/sondaki boşlukları trimlemeli")
    void updateDispatchGroup_shouldTrimTitleAndMessage() {
        when(userRepository.findByEmailWithRoles(coordinator.getEmail())).thenReturn(Optional.of(coordinator));
        when(notificationRepository.findAllForDispatchGroupAndCreator("dispatch-abc", coordinator.getId()))
                .thenReturn(List.of(notification1));
        when(notificationRepository.saveAll(anyList())).thenReturn(List.of(notification1));
        when(notificationMapper.toResponse(notification1)).thenReturn(response1);

        notificationService.updateDispatchGroup("dispatch-abc", buildUpdateRequest("  Başlık  ", "  Mesaj  "), coordinator.getEmail());

        assertEquals("Başlık", notification1.getTitle());
        assertEquals("Mesaj", notification1.getMessage());
    }

    // ==================== deleteDispatchGroup ====================

    @Test
    @DisplayName("deleteDispatchGroup - bilinmeyen creator için UserNotFoundException fırlatmalı")
    void deleteDispatchGroup_shouldThrow_whenCreatorNotFound() {
        when(userRepository.findByEmailWithRoles("ghost@test.com")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> notificationService.deleteDispatchGroup("dispatch-abc", "ghost@test.com"));
    }

    @Test
    @DisplayName("deleteDispatchGroup - dispatch grubu bulunamazsa NotificationNotFoundException fırlatmalı")
    void deleteDispatchGroup_shouldThrow_whenDispatchGroupNotFound() {
        when(userRepository.findByEmailWithRoles(coordinator.getEmail())).thenReturn(Optional.of(coordinator));
        when(notificationRepository.findAllForDispatchGroupAndCreator("non-existent", coordinator.getId()))
                .thenReturn(List.of());

        assertThrows(NotificationNotFoundException.class,
                () -> notificationService.deleteDispatchGroup("non-existent", coordinator.getEmail()));
    }

    @Test
    @DisplayName("deleteDispatchGroup - dispatch grubundaki tüm bildirimleri silmeli")
    void deleteDispatchGroup_shouldDeleteAllNotificationsInGroup() {
        when(userRepository.findByEmailWithRoles(coordinator.getEmail())).thenReturn(Optional.of(coordinator));
        when(notificationRepository.findAllForDispatchGroupAndCreator("dispatch-abc", coordinator.getId()))
                .thenReturn(List.of(notification1));

        notificationService.deleteDispatchGroup("dispatch-abc", coordinator.getEmail());

        verify(notificationRepository).deleteAll(List.of(notification1));
    }

    @Test
    @DisplayName("deleteDispatchGroup - başka yaratıcının dispatch grubunu silememeli")
    void deleteDispatchGroup_shouldThrow_whenDispatchBelongsToAnotherCreator() {
        when(userRepository.findByEmailWithRoles(admin.getEmail())).thenReturn(Optional.of(admin));
        when(notificationRepository.findAllForDispatchGroupAndCreator("dispatch-abc", admin.getId()))
                .thenReturn(List.of());

        assertThrows(NotificationNotFoundException.class,
                () -> notificationService.deleteDispatchGroup("dispatch-abc", admin.getEmail()));
    }

    // ==================== Helpers ====================

    private CreateStudentNotificationRequest buildCreateRequest(Long recipientId, boolean sendToAll) {
    CreateStudentNotificationRequest req = new CreateStudentNotificationRequest();
    if (recipientId != null) {
        ReflectionTestUtils.setField(req, "recipientUserIds", List.of(recipientId));
    }
    ReflectionTestUtils.setField(req, "sendToAll", sendToAll);
    ReflectionTestUtils.setField(req, "title", "Başlık");
    ReflectionTestUtils.setField(req, "message", "Mesaj içeriği");
    return req;
}

    private UpdateStudentNotificationRequest buildUpdateRequest(String title, String message) {
        UpdateStudentNotificationRequest req = new UpdateStudentNotificationRequest();
        ReflectionTestUtils.setField(req, "title", title);
        ReflectionTestUtils.setField(req, "message", message);
        return req;
    }
}
