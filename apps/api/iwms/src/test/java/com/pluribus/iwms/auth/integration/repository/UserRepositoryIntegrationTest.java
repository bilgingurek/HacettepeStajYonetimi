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

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("UserRepository Integration Tests")
class UserRepositoryIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private TestEntityManager em;

    private Role studentRole;
    private Role coordinatorRole;

    @BeforeEach
    void setUp() {
        userRoleRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        studentRole = roleRepository.save(Role.builder().name(RoleName.STUDENT).build());
        coordinatorRole = roleRepository.save(Role.builder().name(RoleName.COORDINATOR).build());
    }

    // ==================== findByEmail ====================

    @Test
    @DisplayName("findByEmail - kayıtlı email ile kullanıcı bulunmalı")
    void findByEmail_shouldReturnUser_whenEmailExists() {
        User user = buildPendingUser("alice@test.com", "Alice", "Smith");
        userRepository.save(user);

        Optional<User> result = userRepository.findByEmail("alice@test.com");

        assertThat(result).isPresent();
        assertThat(result.get().getEmail()).isEqualTo("alice@test.com");
        assertThat(result.get().getFirstName()).isEqualTo("Alice");
    }

    @Test
    @DisplayName("findByEmail - kayıtsız email ile boş Optional dönmeli")
    void findByEmail_shouldReturnEmpty_whenEmailNotFound() {
        Optional<User> result = userRepository.findByEmail("nonexistent@test.com");
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findByEmail - email case-sensitive çalışmalı")
    void findByEmail_shouldBeCaseSensitive() {
        User user = buildPendingUser("bob@test.com", "Bob", "Jones");
        userRepository.save(user);

        Optional<User> result = userRepository.findByEmail("BOB@TEST.COM");
        // PostgreSQL MODE'da H2 case-sensitive davranır
        assertThat(result).isEmpty();
    }

    // ==================== findByEmailWithRoles ====================

    @Test
    @DisplayName("findByEmailWithRoles - roller ile birlikte kullanıcı yüklenmeli")
    void findByEmailWithRoles_shouldFetchUserWithRolesEagerly() {
        User user = buildPendingUser("carol@test.com", "Carol", "White");
        User savedUser = userRepository.save(user);

        UserRole userRole = UserRole.builder()
                .user(savedUser)
                .role(studentRole)
                .build();
        userRoleRepository.save(userRole);
        em.flush();
        em.clear();

        Optional<User> result = userRepository.findByEmailWithRoles("carol@test.com");

        assertThat(result).isPresent();
        assertThat(result.get().getUserRoles()).hasSize(1);
        assertThat(result.get().getUserRoles().iterator().next().getRole().getName())
                .isEqualTo(RoleName.STUDENT);
    }

    @Test
    @DisplayName("findByEmailWithRoles - birden fazla rolle kullanıcı yüklenmeli")
    void findByEmailWithRoles_shouldFetchAllRoles_whenUserHasMultipleRoles() {
        User user = buildPendingUser("dave@test.com", "Dave", "Brown");
        User savedUser = userRepository.save(user);

        userRoleRepository.save(UserRole.builder().user(savedUser).role(studentRole).build());
        userRoleRepository.save(UserRole.builder().user(savedUser).role(coordinatorRole).build());
        em.flush();
        em.clear();

        Optional<User> result = userRepository.findByEmailWithRoles("dave@test.com");

        assertThat(result).isPresent();
        assertThat(result.get().getUserRoles()).hasSize(2);
    }

    @Test
    @DisplayName("findByEmailWithRoles - kayıtsız email ile boş Optional dönmeli")
    void findByEmailWithRoles_shouldReturnEmpty_whenEmailNotFound() {
        Optional<User> result = userRepository.findByEmailWithRoles("ghost@test.com");
        assertThat(result).isEmpty();
    }

    // ==================== findByIdWithRoles ====================

    @Test
    @DisplayName("findByIdWithRoles - ID ile kullanıcı ve rolleri yüklenmeli")
    void findByIdWithRoles_shouldReturnUserWithRoles() {
        User user = buildPendingUser("eve@test.com", "Eve", "Green");
        User savedUser = userRepository.save(user);

        userRoleRepository.save(UserRole.builder().user(savedUser).role(coordinatorRole).build());
        em.flush();
        em.clear();

        Optional<User> result = userRepository.findByIdWithRoles(savedUser.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(savedUser.getId());
        assertThat(result.get().getUserRoles()).hasSize(1);
        assertThat(result.get().getUserRoles().iterator().next().getRole().getName())
                .isEqualTo(RoleName.COORDINATOR);
    }

    @Test
    @DisplayName("findByIdWithRoles - geçersiz ID ile boş Optional dönmeli")
    void findByIdWithRoles_shouldReturnEmpty_whenIdNotFound() {
        Optional<User> result = userRepository.findByIdWithRoles(9999L);
        assertThat(result).isEmpty();
    }

    // ==================== findAllByRoleName ====================

    @Test
    @DisplayName("findAllByRoleName - belirtilen role sahip kullanıcıları döndürmeli")
    void findAllByRoleName_shouldReturnUsersWithGivenRole() {
        User user1 = buildPendingUser("frank@test.com", "Frank", "Adams");
        User user2 = buildPendingUser("grace@test.com", "Grace", "Allen");
        User user3 = buildPendingUser("helen@test.com", "Helen", "Baker");
        User savedUser1 = userRepository.save(user1);
        User savedUser2 = userRepository.save(user2);
        User savedUser3 = userRepository.save(user3);

        // user1 ve user2 STUDENT, user3 COORDINATOR
        userRoleRepository.save(UserRole.builder().user(savedUser1).role(studentRole).build());
        userRoleRepository.save(UserRole.builder().user(savedUser2).role(studentRole).build());
        userRoleRepository.save(UserRole.builder().user(savedUser3).role(coordinatorRole).build());

        List<User> students = userRepository.findAllByRoleName(RoleName.STUDENT);

        assertThat(students).hasSize(2);
        assertThat(students).extracting(User::getEmail)
                .containsExactlyInAnyOrder("frank@test.com", "grace@test.com");
    }

    @Test
    @DisplayName("findAllByRoleName - o rolde hiç kullanıcı yoksa boş liste dönmeli")
    void findAllByRoleName_shouldReturnEmptyList_whenNoUsersHaveRole() {
        User user = buildPendingUser("ivan@test.com", "Ivan", "Clark");
        User savedUser = userRepository.save(user);
        userRoleRepository.save(UserRole.builder().user(savedUser).role(studentRole).build());

        List<User> coordinators = userRepository.findAllByRoleName(RoleName.COORDINATOR);
        assertThat(coordinators).isEmpty();
    }

    @Test
    @DisplayName("findAllByRoleName - sonuçlar firstName, lastName, email sırasıyla sıralı gelmeli")
    void findAllByRoleName_shouldReturnResultsInAlphabeticalOrder() {
        User charlie = buildPendingUser("charlie@test.com", "Charlie", "Doe");
        User alice = buildPendingUser("alice@test.com", "Alice", "Doe");
        User bob = buildPendingUser("bob@test.com", "Bob", "Doe");
        User savedCharlie = userRepository.save(charlie);
        User savedAlice = userRepository.save(alice);
        User savedBob = userRepository.save(bob);

        userRoleRepository.save(UserRole.builder().user(savedCharlie).role(studentRole).build());
        userRoleRepository.save(UserRole.builder().user(savedAlice).role(studentRole).build());
        userRoleRepository.save(UserRole.builder().user(savedBob).role(studentRole).build());

        List<User> students = userRepository.findAllByRoleName(RoleName.STUDENT);

        assertThat(students).hasSize(3);
        assertThat(students.get(0).getFirstName()).isEqualTo("Alice");
        assertThat(students.get(1).getFirstName()).isEqualTo("Bob");
        assertThat(students.get(2).getFirstName()).isEqualTo("Charlie");
    }

    // ==================== JpaRepository default methods ====================

    @Test
    @DisplayName("save ve findById - temel CRUD çalışmalı")
    void save_and_findById_shouldWork() {
        User user = buildPendingUser("judy@test.com", "Judy", "Evans");
        User savedUser = userRepository.save(user);

        assertThat(savedUser.getId()).isNotNull();

        Optional<User> found = userRepository.findById(savedUser.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("judy@test.com");
    }

    @Test
    @DisplayName("email unique constraint - aynı email ile iki kayıt olmamalı")
    void save_shouldThrowException_whenDuplicateEmail() {
        User user1 = buildPendingUser("duplicate@test.com", "First", "User");
        userRepository.save(user1);
        userRepository.flush();

        User user2 = buildPendingUser("duplicate@test.com", "Second", "User");
        org.junit.jupiter.api.Assertions.assertThrows(Exception.class, () -> {
            userRepository.saveAndFlush(user2);
        });
    }

    // ==================== Helper ====================

    private User buildPendingUser(String email, String firstName, String lastName) {
        return User.builder()
                .email(email)
                .firstName(firstName)
                .lastName(lastName)
                .accountStatus(AccountStatus.PENDING)
                .enabled(true)
                .build();
    }
}
