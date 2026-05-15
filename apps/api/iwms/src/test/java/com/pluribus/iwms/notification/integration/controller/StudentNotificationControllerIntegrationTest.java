package com.pluribus.iwms.notification.integration.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pluribus.iwms.auth.domain.AccountStatus;
import com.pluribus.iwms.auth.domain.Role;
import com.pluribus.iwms.auth.domain.RoleName;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.domain.UserRole;
import com.pluribus.iwms.auth.repository.BlacklistedTokenRepository;
import com.pluribus.iwms.auth.repository.RoleRepository;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.auth.repository.UserRoleRepository;
import com.pluribus.iwms.auth.security.JwtTokenProvider;
import com.pluribus.iwms.notification.domain.StudentNotification;
import com.pluribus.iwms.notification.repository.StudentNotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import static org.hamcrest.Matchers.hasItem;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("StudentNotificationController Integration Tests")
class StudentNotificationControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private UserRoleRepository userRoleRepository;
    @Autowired private StudentNotificationRepository notificationRepository;
    @Autowired private BlacklistedTokenRepository blacklistedTokenRepository;
    @Autowired private JwtTokenProvider jwtTokenProvider;

    @MockitoBean
    private com.pluribus.iwms.auth.service.EmailService emailService;

    private User coordinator;
    private User student1;
    private User student2;
    private String coordinatorToken;
    private String student1Token;
    private String student2Token;

    @BeforeEach
    void setUp() {
        notificationRepository.deleteAll();
        userRoleRepository.deleteAll();
        blacklistedTokenRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        Role coordinatorRole = roleRepository.save(Role.builder().name(RoleName.COORDINATOR).build());
        Role studentRole = roleRepository.save(Role.builder().name(RoleName.STUDENT).build());

        coordinator = userRepository.save(User.builder()
                .email("coordinator@hacettepe.edu.tr").firstName("Koordinator").lastName("Hoca")
                .accountStatus(AccountStatus.ACTIVE).enabled(true).build());

        student1 = userRepository.save(User.builder()
                .email("student1@hacettepe.edu.tr").firstName("Ali").lastName("Veli")
                .accountStatus(AccountStatus.ACTIVE).enabled(true).build());

        student2 = userRepository.save(User.builder()
                .email("student2@hacettepe.edu.tr").firstName("Ayse").lastName("Kaya")
                .accountStatus(AccountStatus.ACTIVE).enabled(true).build());

        userRoleRepository.save(UserRole.builder().user(coordinator).role(coordinatorRole).build());
        userRoleRepository.save(UserRole.builder().user(student1).role(studentRole).build());
        userRoleRepository.save(UserRole.builder().user(student2).role(studentRole).build());

        coordinatorToken = jwtTokenProvider.generateToken(coordinator.getId(), coordinator.getEmail(), "COORDINATOR");
        student1Token = jwtTokenProvider.generateToken(student1.getId(), student1.getEmail(), "STUDENT");
        student2Token = jwtTokenProvider.generateToken(student2.getId(), student2.getEmail(), "STUDENT");
    }

    // ================================================================
    //  POST /api/notifications
    // ================================================================

    @Test
    @DisplayName("POST /api/notifications - koordinatör tek öğrenciye bildirim oluşturabilmeli")
    void createNotification_shouldReturn200_whenCoordinatorCreatesForSingleStudent() throws Exception {
        mockMvc.perform(post("/api/notifications")
                        .header("Authorization", "Bearer " + coordinatorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of(
                                "recipientUserIds", List.of(student1.getId()),
                                "sendToAll", false,
                                "title", "Staj Başvurusu",
                                "message", "Staj başvuru sürecinizi tamamlayınız."
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Staj Başvurusu")))
                .andExpect(jsonPath("$[0].read", is(false)))
                .andExpect(jsonPath("$[0].dispatchGroupId", notNullValue()));
    }

    @Test
    @DisplayName("POST /api/notifications - koordinatör tüm öğrencilere toplu bildirim gönderebilmeli")
    void createNotification_shouldReturn200_withBroadcastDispatch_whenSendToAllTrue() throws Exception {
        mockMvc.perform(post("/api/notifications")
                        .header("Authorization", "Bearer " + coordinatorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of(
                                "sendToAll", true,
                                "title", "Genel Duyuru",
                                "message", "Tüm öğrencilere önemli duyuru."
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title", is("Genel Duyuru")))
                .andExpect(jsonPath("$[1].title", is("Genel Duyuru")))
                .andExpect(jsonPath("$[0].dispatchGroupId", notNullValue()))
                .andExpect(jsonPath("$[1].dispatchGroupId", notNullValue()));
    }

    @Test
    @DisplayName("POST /api/notifications - token olmadan 403 dönmeli")
    void createNotification_shouldReturn403_whenNoToken() throws Exception {
        mockMvc.perform(post("/api/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("sendToAll", true, "title", "Test", "message", "Test"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /api/notifications - öğrenci bildirim oluşturamaz, 403 dönmeli")
    void createNotification_shouldReturn403_whenStudentTriesToCreate() throws Exception {
        mockMvc.perform(post("/api/notifications")
                        .header("Authorization", "Bearer " + student1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of(
                                "recipientUserIds", List.of(student2.getId()),
                                "sendToAll", false,
                                "title", "Test",
                                "message", "Test mesajı"
                        ))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /api/notifications - başlık boş ise 400 dönmeli")
    void createNotification_shouldReturn400_whenTitleBlank() throws Exception {
        mockMvc.perform(post("/api/notifications")
                        .header("Authorization", "Bearer " + coordinatorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of(
                                "recipientUserIds", List.of(student1.getId()),
                                "sendToAll", false,
                                "title", "",
                                "message", "Mesaj içeriği"
                        ))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/notifications - mesaj boş ise 400 dönmeli")
    void createNotification_shouldReturn400_whenMessageBlank() throws Exception {
        mockMvc.perform(post("/api/notifications")
                        .header("Authorization", "Bearer " + coordinatorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of(
                                "recipientUserIds", List.of(student1.getId()),
                                "sendToAll", false,
                                "title", "Başlık",
                                "message", ""
                        ))))
                .andExpect(status().isBadRequest());
    }

    // ================================================================
    //  GET /api/notifications/recipients/students
    // ================================================================

    @Test
    @DisplayName("GET /api/notifications/recipients/students - koordinatör öğrenci listesini alabilmeli")
    void getStudentRecipients_shouldReturn200_withStudentList_whenCoordinator() throws Exception {
        mockMvc.perform(get("/api/notifications/recipients/students")
                        .header("Authorization", "Bearer " + coordinatorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    @DisplayName("GET /api/notifications/recipients/students - token olmadan 403 dönmeli")
    void getStudentRecipients_shouldReturn403_whenNoToken() throws Exception {
        mockMvc.perform(get("/api/notifications/recipients/students"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/notifications/recipients/students - öğrenci erişemez, 403 dönmeli")
    void getStudentRecipients_shouldReturn403_whenStudent() throws Exception {
        mockMvc.perform(get("/api/notifications/recipients/students")
                        .header("Authorization", "Bearer " + student1Token))
                .andExpect(status().isForbidden());
    }

    // ================================================================
    //  GET /api/notifications/created
    // ================================================================

    @Test
    @DisplayName("GET /api/notifications/created - koordinatör kendi oluşturduğu bildirimleri alabilmeli")
    void getCreatedNotifications_shouldReturn200_withOwnNotifications() throws Exception {
        notificationRepository.save(buildNotification(student1, coordinator, "dispatch-1", "Duyuru", "Mesaj"));

        mockMvc.perform(get("/api/notifications/created")
                        .header("Authorization", "Bearer " + coordinatorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Duyuru")));
    }

    @Test
    @DisplayName("GET /api/notifications/created - hiç bildirim yoksa boş liste döndürmeli")
    void getCreatedNotifications_shouldReturn200_withEmptyList_whenNoneCreated() throws Exception {
        mockMvc.perform(get("/api/notifications/created")
                        .header("Authorization", "Bearer " + coordinatorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("GET /api/notifications/created - token olmadan 403 dönmeli")
    void getCreatedNotifications_shouldReturn403_whenNoToken() throws Exception {
        mockMvc.perform(get("/api/notifications/created"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/notifications/created - öğrenci erişemez, 403 dönmeli")
    void getCreatedNotifications_shouldReturn403_whenStudent() throws Exception {
        mockMvc.perform(get("/api/notifications/created")
                        .header("Authorization", "Bearer " + student1Token))
                .andExpect(status().isForbidden());
    }

    // ================================================================
    //  GET /api/notifications/me
    // ================================================================

    @Test
    @DisplayName("GET /api/notifications/me - öğrenci kendi bildirimlerini alabilmeli")
    void getMyNotifications_shouldReturn200_withStudentNotifications() throws Exception {
        notificationRepository.save(buildNotification(student1, coordinator, "dispatch-1", "Bana Özel", "Mesaj"));

        mockMvc.perform(get("/api/notifications/me")
                        .header("Authorization", "Bearer " + student1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Bana Özel")));
    }

    @Test
    @DisplayName("GET /api/notifications/me - başka öğrencinin bildirimleri gelmemeli")
    void getMyNotifications_shouldReturn200_withOnlyOwnNotifications() throws Exception {
        notificationRepository.save(buildNotification(student1, coordinator, "dispatch-1", "S1 Bildirimi", "Mesaj"));
        notificationRepository.save(buildNotification(student2, coordinator, "dispatch-2", "S2 Bildirimi", "Mesaj"));

        mockMvc.perform(get("/api/notifications/me")
                        .header("Authorization", "Bearer " + student1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("S1 Bildirimi")));
    }

    @Test
    @DisplayName("GET /api/notifications/me - token olmadan 403 dönmeli")
    void getMyNotifications_shouldReturn403_whenNoToken() throws Exception {
        mockMvc.perform(get("/api/notifications/me"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/notifications/me - koordinatör erişemez, 403 dönmeli")
    void getMyNotifications_shouldReturn403_whenCoordinator() throws Exception {
        mockMvc.perform(get("/api/notifications/me")
                        .header("Authorization", "Bearer " + coordinatorToken))
                .andExpect(status().isForbidden());
    }

    // ================================================================
    //  PATCH /api/notifications/{id}/read
    // ================================================================

    @Test
    @DisplayName("PATCH /api/notifications/{id}/read - öğrenci kendi bildirimini okundu yapabilmeli")
    void markAsRead_shouldReturn200_whenStudentMarksOwnNotification() throws Exception {
        StudentNotification saved = notificationRepository.save(
                buildNotification(student1, coordinator, "dispatch-1", "Okunacak Bildirim", "Mesaj"));

        mockMvc.perform(patch("/api/notifications/{id}/read", saved.getId())
                        .header("Authorization", "Bearer " + student1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.read", is(true)))
                .andExpect(jsonPath("$.readAt", notNullValue()));
    }

    @Test
    @DisplayName("PATCH /api/notifications/{id}/read - başka öğrencinin bildirimi için 404 dönmeli")
    void markAsRead_shouldReturn404_whenNotificationBelongsToOtherStudent() throws Exception {
        StudentNotification saved = notificationRepository.save(
                buildNotification(student1, coordinator, "dispatch-1", "S1 Bildirimi", "Mesaj"));

        mockMvc.perform(patch("/api/notifications/{id}/read", saved.getId())
                        .header("Authorization", "Bearer " + student2Token))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PATCH /api/notifications/{id}/read - var olmayan bildirim için 404 dönmeli")
    void markAsRead_shouldReturn404_whenNotificationNotFound() throws Exception {
        mockMvc.perform(patch("/api/notifications/{id}/read", 9999L)
                        .header("Authorization", "Bearer " + student1Token))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PATCH /api/notifications/{id}/read - token olmadan 403 dönmeli")
    void markAsRead_shouldReturn403_whenNoToken() throws Exception {
        mockMvc.perform(patch("/api/notifications/1/read"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("PATCH /api/notifications/{id}/read - koordinatör erişemez, 403 dönmeli")
    void markAsRead_shouldReturn403_whenCoordinator() throws Exception {
        StudentNotification saved = notificationRepository.save(
                buildNotification(student1, coordinator, "dispatch-1", "Başlık", "Mesaj"));

        mockMvc.perform(patch("/api/notifications/{id}/read", saved.getId())
                        .header("Authorization", "Bearer " + coordinatorToken))
                .andExpect(status().isForbidden());
    }

    // ================================================================
    //  PUT /api/notifications/dispatch/{dispatchGroupId}
    // ================================================================

    @Test
    @DisplayName("PUT /api/notifications/dispatch/{id} - koordinatör kendi dispatch grubunu güncelleyebilmeli")
    void updateDispatchGroup_shouldReturn200_whenCoordinatorUpdatesOwnGroup() throws Exception {
        notificationRepository.save(buildNotification(student1, coordinator, "dispatch-abc", "Eski Başlık", "Eski Mesaj"));
        notificationRepository.save(buildNotification(student2, coordinator, "dispatch-abc", "Eski Başlık", "Eski Mesaj"));

        mockMvc.perform(put("/api/notifications/dispatch/{id}", "dispatch-abc")
                        .header("Authorization", "Bearer " + coordinatorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of(
                                "title", "Güncel Başlık",
                                "message", "Güncel mesaj içeriği."
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title", is("Güncel Başlık")))
                .andExpect(jsonPath("$[0].read", is(false)));
    }

    @Test
    @DisplayName("PUT /api/notifications/dispatch/{id} - var olmayan dispatch grubu için 404 dönmeli")
    void updateDispatchGroup_shouldReturn404_whenDispatchNotFound() throws Exception {
        mockMvc.perform(put("/api/notifications/dispatch/{id}", "non-existent")
                        .header("Authorization", "Bearer " + coordinatorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("title", "Başlık", "message", "Mesaj"))))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /api/notifications/dispatch/{id} - token olmadan 403 dönmeli")
    void updateDispatchGroup_shouldReturn403_whenNoToken() throws Exception {
        mockMvc.perform(put("/api/notifications/dispatch/dispatch-abc")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("title", "Başlık", "message", "Mesaj"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("PUT /api/notifications/dispatch/{id} - öğrenci erişemez, 403 dönmeli")
    void updateDispatchGroup_shouldReturn403_whenStudent() throws Exception {
        mockMvc.perform(put("/api/notifications/dispatch/dispatch-abc")
                        .header("Authorization", "Bearer " + student1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("title", "Başlık", "message", "Mesaj"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("PUT /api/notifications/dispatch/{id} - güncelleme başka koordinatörün grubunu etkilememeli, 404 dönmeli")
    void updateDispatchGroup_shouldReturn404_whenDispatchBelongsToOtherCoordinator() throws Exception {
        Role coordinatorRole = roleRepository.findByName(RoleName.COORDINATOR).orElseThrow();
        User otherCoordinator = userRepository.save(User.builder()
                .email("other@hacettepe.edu.tr").firstName("Diger").lastName("Hoca")
                .accountStatus(AccountStatus.ACTIVE).enabled(true).build());
        userRoleRepository.save(UserRole.builder().user(otherCoordinator).role(coordinatorRole).build());
        String otherToken = jwtTokenProvider.generateToken(
                otherCoordinator.getId(), otherCoordinator.getEmail(), "COORDINATOR");

        notificationRepository.save(buildNotification(student1, coordinator, "dispatch-abc", "Başlık", "Mesaj"));

        mockMvc.perform(put("/api/notifications/dispatch/{id}", "dispatch-abc")
                        .header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("title", "Yeni Başlık", "message", "Yeni Mesaj"))))
                .andExpect(status().isNotFound());
    }

    // ================================================================
    //  DELETE /api/notifications/dispatch/{dispatchGroupId}
    // ================================================================

    @Test
    @DisplayName("DELETE /api/notifications/dispatch/{id} - koordinatör kendi dispatch grubunu silebilmeli")
    void deleteDispatchGroup_shouldReturn204_whenCoordinatorDeletesOwnGroup() throws Exception {
        notificationRepository.save(buildNotification(student1, coordinator, "dispatch-del", "Silinecek", "Mesaj"));

        mockMvc.perform(delete("/api/notifications/dispatch/{id}", "dispatch-del")
                        .header("Authorization", "Bearer " + coordinatorToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/notifications/created")
                        .header("Authorization", "Bearer " + coordinatorToken))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("DELETE /api/notifications/dispatch/{id} - var olmayan dispatch grubu için 404 dönmeli")
    void deleteDispatchGroup_shouldReturn404_whenDispatchNotFound() throws Exception {
        mockMvc.perform(delete("/api/notifications/dispatch/{id}", "non-existent")
                        .header("Authorization", "Bearer " + coordinatorToken))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /api/notifications/dispatch/{id} - token olmadan 403 dönmeli")
    void deleteDispatchGroup_shouldReturn403_whenNoToken() throws Exception {
        mockMvc.perform(delete("/api/notifications/dispatch/dispatch-abc"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("DELETE /api/notifications/dispatch/{id} - öğrenci erişemez, 403 dönmeli")
    void deleteDispatchGroup_shouldReturn403_whenStudent() throws Exception {
        mockMvc.perform(delete("/api/notifications/dispatch/dispatch-abc")
                        .header("Authorization", "Bearer " + student1Token))
                .andExpect(status().isForbidden());
    }

    // ================================================================
    //  Helpers
    // ================================================================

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

    private String toJson(Object obj) throws Exception {
        return objectMapper.writeValueAsString(obj);
    }
}
