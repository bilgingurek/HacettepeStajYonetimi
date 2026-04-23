package com.pluribus.iwms.notification.integration.repository;

import com.pluribus.iwms.auth.domain.AccountStatus;
import com.pluribus.iwms.auth.domain.Role;
import com.pluribus.iwms.auth.domain.RoleName;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.domain.UserRole;
import com.pluribus.iwms.auth.repository.RoleRepository;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.auth.repository.UserRoleRepository;
import com.pluribus.iwms.notification.domain.StudentNotification;
import com.pluribus.iwms.notification.repository.StudentNotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("StudentNotificationRepository Integration Tests")
class StudentNotificationRepositoryIntegrationTest {

    @Autowired
    private StudentNotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    private User coordinator;
    private User coordinator2;
    private User student1;
    private User student2;

    @BeforeEach
    void setUp() {
        notificationRepository.deleteAll();
        userRoleRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        Role coordinatorRole = roleRepository.save(Role.builder().name(RoleName.COORDINATOR).build());
        Role studentRole = roleRepository.save(Role.builder().name(RoleName.STUDENT).build());

        coordinator = userRepository.save(User.builder()
                .email("coordinator@hacettepe.edu.tr").firstName("Koordinator").lastName("Hoca")
                .accountStatus(AccountStatus.ACTIVE).enabled(true).build());

        coordinator2 = userRepository.save(User.builder()
                .email("coordinator2@hacettepe.edu.tr").firstName("Diger").lastName("Koordinator")
                .accountStatus(AccountStatus.ACTIVE).enabled(true).build());

        student1 = userRepository.save(User.builder()
                .email("student1@hacettepe.edu.tr").firstName("Ali").lastName("Veli")
                .accountStatus(AccountStatus.ACTIVE).enabled(true).build());

        student2 = userRepository.save(User.builder()
                .email("student2@hacettepe.edu.tr").firstName("Ayse").lastName("Kaya")
                .accountStatus(AccountStatus.ACTIVE).enabled(true).build());

        userRoleRepository.save(UserRole.builder().user(coordinator).role(coordinatorRole).build());
        userRoleRepository.save(UserRole.builder().user(coordinator2).role(coordinatorRole).build());
        userRoleRepository.save(UserRole.builder().user(student1).role(studentRole).build());
        userRoleRepository.save(UserRole.builder().user(student2).role(studentRole).build());
    }

    // ==================== findAllForRecipient ====================

    @Test
    @DisplayName("findAllForRecipient - alıcıya ait bildirimleri döndürmeli")
    void findAllForRecipient_shouldReturnNotificationsForRecipient() {
        notificationRepository.save(buildNotification(student1, coordinator, "dispatch-1", "Duyuru 1", "İçerik 1"));
        notificationRepository.save(buildNotification(student1, coordinator, "dispatch-1", "Duyuru 2", "İçerik 2"));

        List<StudentNotification> result = notificationRepository.findAllForRecipient(student1.getId());

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(n -> n.getRecipientUser().getId().equals(student1.getId()));
    }

    @Test
    @DisplayName("findAllForRecipient - bildirimi olmayan alıcı için boş liste döndürmeli")
    void findAllForRecipient_shouldReturnEmpty_whenNoNotificationsForRecipient() {
        notificationRepository.save(buildNotification(student1, coordinator, "dispatch-1", "Başlık", "Mesaj"));

        List<StudentNotification> result = notificationRepository.findAllForRecipient(student2.getId());

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findAllForRecipient - başka alıcının bildirimlerini döndürmemeli")
    void findAllForRecipient_shouldNotReturnOtherRecipientsNotifications() {
        notificationRepository.save(buildNotification(student1, coordinator, "dispatch-1", "S1 Bildirimi", "Mesaj"));
        notificationRepository.save(buildNotification(student2, coordinator, "dispatch-2", "S2 Bildirimi", "Mesaj"));

        List<StudentNotification> result = notificationRepository.findAllForRecipient(student1.getId());

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("S1 Bildirimi");
    }

    @Test
    @DisplayName("findAllForRecipient - createdAt DESC sıralı döndürmeli")
    void findAllForRecipient_shouldReturnOrderedByCreatedAtDesc() throws InterruptedException {
        notificationRepository.save(buildNotification(student1, coordinator, "dispatch-1", "Eski", "Mesaj"));
        Thread.sleep(10);
        notificationRepository.save(buildNotification(student1, coordinator, "dispatch-1", "Yeni", "Mesaj"));

        List<StudentNotification> result = notificationRepository.findAllForRecipient(student1.getId());

        assertThat(result.get(0).getTitle()).isEqualTo("Yeni");
        assertThat(result.get(1).getTitle()).isEqualTo("Eski");
    }

    // ==================== findForRecipientById ====================

    @Test
    @DisplayName("findForRecipientById - id ve alıcı eşleşince bildirimi döndürmeli")
    void findForRecipientById_shouldReturnNotification_whenIdAndRecipientMatch() {
        StudentNotification saved = notificationRepository.save(
                buildNotification(student1, coordinator, "dispatch-1", "Başlık", "Mesaj"));

        Optional<StudentNotification> result =
                notificationRepository.findForRecipientById(saved.getId(), student1.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(saved.getId());
    }

    @Test
    @DisplayName("findForRecipientById - bildirim başka alıcıya aitse boş döndürmeli")
    void findForRecipientById_shouldReturnEmpty_whenNotificationBelongsToOtherRecipient() {
        StudentNotification saved = notificationRepository.save(
                buildNotification(student1, coordinator, "dispatch-1", "Başlık", "Mesaj"));

        Optional<StudentNotification> result =
                notificationRepository.findForRecipientById(saved.getId(), student2.getId());

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findForRecipientById - id mevcut değilse boş döndürmeli")
    void findForRecipientById_shouldReturnEmpty_whenIdDoesNotExist() {
        Optional<StudentNotification> result =
                notificationRepository.findForRecipientById(9999L, student1.getId());

        assertThat(result).isEmpty();
    }

    // ==================== findAllCreatedBy ====================

    @Test
    @DisplayName("findAllCreatedBy - yaratıcının oluşturduğu tüm bildirimleri döndürmeli")
    void findAllCreatedBy_shouldReturnAllNotificationsForCreator() {
        notificationRepository.save(buildNotification(student1, coordinator, "dispatch-1", "Bildirim 1", "Mesaj"));
        notificationRepository.save(buildNotification(student2, coordinator, "dispatch-1", "Bildirim 2", "Mesaj"));

        List<StudentNotification> result = notificationRepository.findAllCreatedBy(coordinator.getId());

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(n -> n.getCreatedBy().getId().equals(coordinator.getId()));
    }

    @Test
    @DisplayName("findAllCreatedBy - hiç bildirimi olmayan yaratıcı için boş liste döndürmeli")
    void findAllCreatedBy_shouldReturnEmpty_whenCreatorHasNoNotifications() {
        notificationRepository.save(buildNotification(student1, coordinator, "dispatch-1", "Başlık", "Mesaj"));

        List<StudentNotification> result = notificationRepository.findAllCreatedBy(coordinator2.getId());

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findAllCreatedBy - başka yaratıcının bildirimlerini döndürmemeli")
    void findAllCreatedBy_shouldNotReturnOtherCreatorsNotifications() {
        notificationRepository.save(buildNotification(student1, coordinator, "dispatch-1", "Koord1 Bildirimi", "Mesaj"));
        notificationRepository.save(buildNotification(student1, coordinator2, "dispatch-2", "Koord2 Bildirimi", "Mesaj"));

        List<StudentNotification> result = notificationRepository.findAllCreatedBy(coordinator.getId());

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Koord1 Bildirimi");
    }

    // ==================== findAllForDispatchGroupAndCreator ====================

    @Test
    @DisplayName("findAllForDispatchGroupAndCreator - dispatch grubundaki tüm bildirimleri döndürmeli")
    void findAllForDispatchGroupAndCreator_shouldReturnAllInDispatchGroup() {
        notificationRepository.save(buildNotification(student1, coordinator, "dispatch-broadcast", "Toplu", "Mesaj"));
        notificationRepository.save(buildNotification(student2, coordinator, "dispatch-broadcast", "Toplu", "Mesaj"));
        notificationRepository.save(buildNotification(student1, coordinator, "dispatch-other", "Diger", "Mesaj"));

        List<StudentNotification> result =
                notificationRepository.findAllForDispatchGroupAndCreator("dispatch-broadcast", coordinator.getId());

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(n -> n.getDispatchGroupId().equals("dispatch-broadcast"));
    }

    @Test
    @DisplayName("findAllForDispatchGroupAndCreator - dispatch başka yaratıcıya aitse boş döndürmeli")
    void findAllForDispatchGroupAndCreator_shouldReturnEmpty_whenDispatchBelongsToOtherCreator() {
        notificationRepository.save(buildNotification(student1, coordinator, "dispatch-1", "Başlık", "Mesaj"));

        List<StudentNotification> result =
                notificationRepository.findAllForDispatchGroupAndCreator("dispatch-1", coordinator2.getId());

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findAllForDispatchGroupAndCreator - var olmayan dispatch grubu için boş döndürmeli")
    void findAllForDispatchGroupAndCreator_shouldReturnEmpty_whenDispatchGroupDoesNotExist() {
        List<StudentNotification> result =
                notificationRepository.findAllForDispatchGroupAndCreator("non-existent-dispatch", coordinator.getId());

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findAllForDispatchGroupAndCreator - birden fazla dispatch grubundan sadece doğrusunu döndürmeli")
    void findAllForDispatchGroupAndCreator_shouldReturnOnlyMatchingDispatchGroup() {
        notificationRepository.save(buildNotification(student1, coordinator, "dispatch-A", "A Başlık", "Mesaj"));
        notificationRepository.save(buildNotification(student2, coordinator, "dispatch-B", "B Başlık", "Mesaj"));

        List<StudentNotification> result =
                notificationRepository.findAllForDispatchGroupAndCreator("dispatch-A", coordinator.getId());

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("A Başlık");
    }

    // ==================== Helper ====================

    private StudentNotification buildNotification(User recipient, User creator, String dispatchGroupId,
                                                   String title, String message) {
        return StudentNotification.builder()
                .recipientUser(recipient)
                .createdBy(creator)
                .dispatchGroupId(dispatchGroupId)
                .title(title)
                .message(message)
                .build();
    }
}
