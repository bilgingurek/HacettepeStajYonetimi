package com.pluribus.iwms.coordinator.service;

import com.pluribus.iwms.auth.domain.AccountStatus;
import com.pluribus.iwms.auth.domain.Role;
import com.pluribus.iwms.auth.domain.RoleName;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.domain.UserRole;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.coordinator.dto.UserListResponse;
import com.pluribus.iwms.coordinator.dto.UserStatsDTO;
import com.pluribus.iwms.student.domain.StudentProfile;
import com.pluribus.iwms.student.repository.StudentProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserListingServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private StudentProfileRepository studentProfileRepository;
    @InjectMocks private UserListingService service;

    private Role studentRole;
    private Role coordinatorRole;

    @BeforeEach
    void setUp() {
        studentRole = Role.builder().id(1L).name(RoleName.STUDENT).build();
        coordinatorRole = Role.builder().id(2L).name(RoleName.COORDINATOR).build();
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    private User buildUser(Long id, String email, AccountStatus status, Role role) {
        User u = User.builder()
                .id(id)
                .firstName("First" + id)
                .lastName("Last" + id)
                .email(email)
                .accountStatus(status)
                .enabled(true)
                .build();
        u.setCreatedAt(Instant.now());
        UserRole ur = UserRole.builder().user(u).role(role).build();
        Set<UserRole> roles = new HashSet<>();
        roles.add(ur);
        u.setUserRoles(roles);
        return u;
    }

    private StudentProfile buildProfile(User user, String studentNumber) {
        return StudentProfile.builder()
                .id(user.getId() * 10)
                .user(user)
                .studentNumber(studentNumber)
                .department("Computer Science")
                .classYear(3)
                .build();
    }

    // ── listUsers ──────────────────────────────────────────────────────────────

    @Test
    void listUsers_returnsPagedContent() {
        User user = buildUser(1L, "student@cs.edu", AccountStatus.ACTIVE, studentRole);
        StudentProfile profile = buildProfile(user, "ST001");
        Page<User> page = new PageImpl<>(List.of(user));

        when(userRepository.findAllFiltered(isNull(), isNull(), isNull(), any(Pageable.class))).thenReturn(page);
        when(studentProfileRepository.findAllByUserIdIn(anySet())).thenReturn(List.of(profile));

        UserListResponse result = service.listUsers(0, 20, null, null, null);

        assertThat(result.content()).hasSize(1);
        assertThat(result.content().get(0).email()).isEqualTo("student@cs.edu");
        assertThat(result.content().get(0).studentNumber()).isEqualTo("ST001");
        assertThat(result.totalElements()).isEqualTo(1);
        assertThat(result.page()).isEqualTo(0);
    }

    @Test
    void listUsers_withRoleFilter_passesRoleToRepository() {
        Page<User> emptyPage = new PageImpl<>(List.of());
        when(userRepository.findAllFiltered(eq(RoleName.STUDENT), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(emptyPage);
        when(studentProfileRepository.findAllByUserIdIn(anySet())).thenReturn(List.of());

        UserListResponse result = service.listUsers(0, 20, null, RoleName.STUDENT, null);

        assertThat(result.content()).isEmpty();
        assertThat(result.totalElements()).isEqualTo(0);
    }

    @Test
    void listUsers_withSearchFilter_passesSearchToRepository() {
        Page<User> emptyPage = new PageImpl<>(List.of());
        when(userRepository.findAllFiltered(isNull(), isNull(), eq("%ali%"), any(Pageable.class)))
                .thenReturn(emptyPage);
        when(studentProfileRepository.findAllByUserIdIn(anySet())).thenReturn(List.of());

        service.listUsers(0, 20, "ali", null, null);
        // Verifies no exception; role-filter plumbing tested via mock args above
    }

    @Test
    void listUsers_blankSearchTreatedAsNull() {
        Page<User> emptyPage = new PageImpl<>(List.of());
        when(userRepository.findAllFiltered(isNull(), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(emptyPage);
        when(studentProfileRepository.findAllByUserIdIn(anySet())).thenReturn(List.of());

        service.listUsers(0, 20, "   ", null, null);
        // blank search → null passed to repository
    }

    @Test
    void listUsers_withStatusFilter_passesStatusToRepository() {
        Page<User> emptyPage = new PageImpl<>(List.of());
        when(userRepository.findAllFiltered(isNull(), eq(AccountStatus.PENDING), isNull(), any(Pageable.class)))
                .thenReturn(emptyPage);
        when(studentProfileRepository.findAllByUserIdIn(anySet())).thenReturn(List.of());

        service.listUsers(0, 20, null, null, AccountStatus.PENDING);
    }

    @Test
    void listUsers_nonStudentUser_hasNullStudentNumber() {
        User coord = buildUser(2L, "coord@cs.edu", AccountStatus.ACTIVE, coordinatorRole);
        Page<User> page = new PageImpl<>(List.of(coord));

        when(userRepository.findAllFiltered(isNull(), isNull(), isNull(), any(Pageable.class))).thenReturn(page);
        when(studentProfileRepository.findAllByUserIdIn(anySet())).thenReturn(List.of());

        UserListResponse result = service.listUsers(0, 20, null, null, null);

        assertThat(result.content().get(0).studentNumber()).isNull();
        assertThat(result.content().get(0).department()).isNull();
    }

    @Test
    void listUsers_paginationMetadataIsCorrect() {
        User u1 = buildUser(1L, "a@cs.edu", AccountStatus.ACTIVE, studentRole);
        User u2 = buildUser(2L, "b@cs.edu", AccountStatus.PENDING, studentRole);
        Page<User> page = new PageImpl<>(List.of(u1, u2),
                org.springframework.data.domain.PageRequest.of(1, 2), 6);

        when(userRepository.findAllFiltered(isNull(), isNull(), isNull(), any(Pageable.class))).thenReturn(page);
        when(studentProfileRepository.findAllByUserIdIn(anySet())).thenReturn(List.of());

        UserListResponse result = service.listUsers(1, 2, null, null, null);

        assertThat(result.page()).isEqualTo(1);
        assertThat(result.size()).isEqualTo(2);
        assertThat(result.totalElements()).isEqualTo(6);
        assertThat(result.totalPages()).isEqualTo(3);
    }

    // ── getStats ───────────────────────────────────────────────────────────────

    @Test
    void getStats_returnsRealCounts() {
        when(userRepository.count()).thenReturn(50L);
        when(userRepository.countByRoleNameAndAccountStatus(RoleName.STUDENT, AccountStatus.ACTIVE)).thenReturn(30L);
        when(userRepository.countByAccountStatus(AccountStatus.PENDING)).thenReturn(10L);

        UserStatsDTO stats = service.getStats();

        assertThat(stats.totalUsers()).isEqualTo(50);
        assertThat(stats.activeStudents()).isEqualTo(30);
        assertThat(stats.pendingSetup()).isEqualTo(10);
    }

    @Test
    void getStats_allZero_whenEmpty() {
        when(userRepository.count()).thenReturn(0L);
        when(userRepository.countByRoleNameAndAccountStatus(any(), any())).thenReturn(0L);
        when(userRepository.countByAccountStatus(any())).thenReturn(0L);

        UserStatsDTO stats = service.getStats();

        assertThat(stats.totalUsers()).isZero();
        assertThat(stats.activeStudents()).isZero();
        assertThat(stats.pendingSetup()).isZero();
    }
}
