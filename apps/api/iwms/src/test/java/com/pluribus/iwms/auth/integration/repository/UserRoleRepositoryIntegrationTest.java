package com.pluribus.iwms.auth.integration.repository;

import com.pluribus.iwms.auth.domain.AccountStatus;
import com.pluribus.iwms.auth.domain.Role;
import com.pluribus.iwms.auth.domain.RoleName;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.domain.UserRole;
import com.pluribus.iwms.auth.repository.RoleRepository;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.auth.repository.UserRoleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("UserRoleRepository Integration Tests")
class UserRoleRepositoryIntegrationTest {

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private TestEntityManager em;

    private User testUser;
    private Role studentRole;
    private Role coordinatorRole;

    @BeforeEach
    void setUp() {
        userRoleRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        testUser = userRepository.save(User.builder()
                .email("testrole@example.com")
                .firstName("Test")
                .lastName("User")
                .accountStatus(AccountStatus.PENDING)
                .enabled(true)
                .build());

        studentRole = roleRepository.save(Role.builder().name(RoleName.STUDENT).build());
        coordinatorRole = roleRepository.save(Role.builder().name(RoleName.COORDINATOR).build());
    }

    // ==================== existsByUserAndRole ====================

    @Test
    @DisplayName("existsByUserAndRole - kullanıcıya atanmış rol için true dönmeli")
    void existsByUserAndRole_shouldReturnTrue_whenAssigned() {
        userRoleRepository.save(UserRole.builder()
                .user(testUser)
                .role(studentRole)
                .build());

        assertThat(userRoleRepository.existsByUserAndRole(testUser, studentRole)).isTrue();
    }

    @Test
    @DisplayName("existsByUserAndRole - atanmamış rol için false dönmeli")
    void existsByUserAndRole_shouldReturnFalse_whenNotAssigned() {
        // Coordinator hiç atanmadı
        assertThat(userRoleRepository.existsByUserAndRole(testUser, coordinatorRole)).isFalse();
    }

    @Test
    @DisplayName("existsByUserAndRole - farklı kullanıcı-rol çifti false dönmeli")
    void existsByUserAndRole_shouldReturnFalse_whenDifferentUserRoleCombination() {
        User anotherUser = userRepository.save(User.builder()
                .email("another@example.com")
                .firstName("Another")
                .lastName("User")
                .accountStatus(AccountStatus.PENDING)
                .enabled(true)
                .build());

        // anotherUser'a student rolü ver; testUser'ın rol durumu sorgulanacak
        userRoleRepository.save(UserRole.builder()
                .user(anotherUser)
                .role(studentRole)
                .build());

        assertThat(userRoleRepository.existsByUserAndRole(testUser, studentRole)).isFalse();
    }

    // ==================== existsByUserIdAndRoleId ====================

    @Test
    @DisplayName("existsByUserIdAndRoleId - ID'lerle rol ataması sorgulanmalı")
    void existsByUserIdAndRoleId_shouldReturnTrue_whenAssigned() {
        userRoleRepository.save(UserRole.builder()
                .user(testUser)
                .role(coordinatorRole)
                .build());

        assertThat(userRoleRepository.existsByUserIdAndRoleId(
                testUser.getId(), coordinatorRole.getId())).isTrue();
    }

    @Test
    @DisplayName("existsByUserIdAndRoleId - atanmamış rol ID'si için false dönmeli")
    void existsByUserIdAndRoleId_shouldReturnFalse_whenNotAssigned() {
        assertThat(userRoleRepository.existsByUserIdAndRoleId(
                testUser.getId(), coordinatorRole.getId())).isFalse();
    }

    @Test
    @DisplayName("existsByUserIdAndRoleId - geçersiz kullanıcı ID'si için false dönmeli")
    void existsByUserIdAndRoleId_shouldReturnFalse_whenUserIdNotFound() {
        assertThat(userRoleRepository.existsByUserIdAndRoleId(9999L, studentRole.getId())).isFalse();
    }

    // ==================== save / composite PK ====================

    @Test
    @DisplayName("save - bileşik PK ile UserRole başarıyla kaydedilmeli")
    void save_shouldPersistUserRole_withCompositePK() {
        UserRole userRole = userRoleRepository.save(UserRole.builder()
                .user(testUser)
                .role(studentRole)
                .build());

        assertThat(userRole.getUser().getId()).isEqualTo(testUser.getId());
        assertThat(userRole.getRole().getName()).isEqualTo(RoleName.STUDENT);
        assertThat(userRoleRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("save - aynı kullanıcı-rol ikilisini iki kez kaydetmek idempotent olmalı")
    void save_shouldBeIdempotent_whenDuplicateUserRole() {
        UserRole userRole1 = UserRole.builder()
                .user(testUser)
                .role(studentRole)
                .build();
        userRoleRepository.save(userRole1);
        userRoleRepository.flush();

        UserRole userRole2 = UserRole.builder()
                .user(testUser)
                .role(studentRole)
                .build();
        userRoleRepository.save(userRole2);
        userRoleRepository.flush();

        assertThat(userRoleRepository.count()).isEqualTo(1);
    }

    // ==================== delete ====================

    @Test
    @DisplayName("deleteAll - tüm user-role atamaları silinmeli")
    void deleteAll_shouldRemoveAllUserRoles() {
        userRoleRepository.save(UserRole.builder().user(testUser).role(studentRole).build());
        userRoleRepository.save(UserRole.builder().user(testUser).role(coordinatorRole).build());

        userRoleRepository.deleteAll();

        assertThat(userRoleRepository.count()).isZero();
        assertThat(userRoleRepository.existsByUserAndRole(testUser, studentRole)).isFalse();
    }
}
