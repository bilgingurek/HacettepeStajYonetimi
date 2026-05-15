package com.pluribus.iwms.coordinator.service;

import com.pluribus.iwms.auth.domain.AccountStatus;
import com.pluribus.iwms.auth.domain.Role;
import com.pluribus.iwms.auth.domain.RoleName;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.domain.UserRole;
import com.pluribus.iwms.auth.repository.RoleRepository;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.auth.repository.UserRoleRepository;
import com.pluribus.iwms.coordinator.domain.CoordinatorProfile;
import com.pluribus.iwms.coordinator.dto.CreateUserRequest;
import com.pluribus.iwms.coordinator.dto.CreateUserResponse;
import com.pluribus.iwms.coordinator.exception.DuplicateStudentException;
import com.pluribus.iwms.coordinator.repository.CoordinatorProfileRepository;
import com.pluribus.iwms.student.repository.StudentProfileRepository;
import com.pluribus.iwms.supervisor.domain.SupervisorProfile;
import com.pluribus.iwms.supervisor.repository.SupervisorProfileRepository;
import com.pluribus.iwms.user.domain.TeachingAssistantProfile;
import com.pluribus.iwms.user.repository.TeachingAssistantProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;

import java.util.HashSet;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link UserImportService#createUser(CreateUserRequest)}.
 *
 * The CSV-import and createStudent paths are tested separately in
 * {@link UserImportServiceTest} and are unchanged.
 */
@ExtendWith(MockitoExtension.class)
@org.mockito.junit.jupiter.MockitoSettings(strictness = Strictness.LENIENT)
class UserCreationServiceTest {

    // ── mocks ────────────────────────────────────────────────────────────────

    @Mock private ExcelStudentParser parser;
    @Mock private StudentImportValidationService validationService;
    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private UserRoleRepository userRoleRepository;
    @Mock private StudentProfileRepository studentProfileRepository;
    @Mock private CoordinatorProfileRepository coordinatorProfileRepository;
    @Mock private SupervisorProfileRepository supervisorProfileRepository;
    @Mock private TeachingAssistantProfileRepository teachingAssistantProfileRepository;

    @InjectMocks
    private UserImportService service;

    // ── fixtures ─────────────────────────────────────────────────────────────

    private Role coordinatorRole;
    private Role supervisorRole;
    private Role taRole;

    @BeforeEach
    void setUp() {
        coordinatorRole = Role.builder().id(3L).name(RoleName.COORDINATOR).build();
        supervisorRole  = Role.builder().id(2L).name(RoleName.SUPERVISOR).build();
        taRole          = Role.builder().id(5L).name(RoleName.TEACHING_ASSISTANT).build();
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private CreateUserRequest request(RoleName role) {
        return request(role, "test@example.com");
    }

    private CreateUserRequest request(RoleName role, String email) {
        // Use reflection-free builder-style spy via a small anon subclass
        return new CreateUserRequest() {
            @Override public String getFirstName()  { return "Test"; }
            @Override public String getLastName()   { return "User"; }
            @Override public String getEmail()      { return email; }
            @Override public String getDepartment() { return "CS"; }
            @Override public RoleName getRole()     { return role; }
        };
    }

    private User savedUser(Long id, String email) {
        return User.builder()
                .id(id)
                .email(email)
                .firstName("Test")
                .lastName("User")
                .accountStatus(AccountStatus.PENDING)
                .enabled(true)
                .userRoles(new HashSet<>())
                .build();
    }

    // ── COORDINATOR ───────────────────────────────────────────────────────────

    @Test
    void create_coordinator_saves_user_role_and_coordinator_profile() {
        User saved = savedUser(10L, "test@example.com");
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());
        when(roleRepository.findByName(RoleName.COORDINATOR)).thenReturn(Optional.of(coordinatorRole));
        when(userRepository.save(any(User.class))).thenReturn(saved);
        when(userRoleRepository.save(any(UserRole.class))).thenReturn(null);
        when(coordinatorProfileRepository.save(any(CoordinatorProfile.class))).thenReturn(null);

        CreateUserResponse res = service.createUser(request(RoleName.COORDINATOR));

        assertThat(res.getUserId()).isEqualTo(10L);
        assertThat(res.getRole()).isEqualTo("COORDINATOR");
        assertThat(res.getMessage()).contains("COORDINATOR");

        verify(userRepository).save(any(User.class));
        verify(userRoleRepository).save(any(UserRole.class));
        verify(coordinatorProfileRepository).save(any(CoordinatorProfile.class));
        verify(supervisorProfileRepository, never()).save(any());
        verify(teachingAssistantProfileRepository, never()).save(any());
    }

    // ── SUPERVISOR ────────────────────────────────────────────────────────────

    @Test
    void create_supervisor_saves_user_role_and_supervisor_profile() {
        User saved = savedUser(11L, "test@example.com");
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());
        when(roleRepository.findByName(RoleName.SUPERVISOR)).thenReturn(Optional.of(supervisorRole));
        when(userRepository.save(any(User.class))).thenReturn(saved);
        when(userRoleRepository.save(any(UserRole.class))).thenReturn(null);
        when(supervisorProfileRepository.save(any(SupervisorProfile.class))).thenReturn(null);

        CreateUserResponse res = service.createUser(request(RoleName.SUPERVISOR));

        assertThat(res.getRole()).isEqualTo("SUPERVISOR");

        verify(userRepository).save(any(User.class));
        verify(userRoleRepository).save(any(UserRole.class));
        verify(supervisorProfileRepository).save(any(SupervisorProfile.class));
        verify(coordinatorProfileRepository, never()).save(any());
        verify(teachingAssistantProfileRepository, never()).save(any());
    }

    // ── TEACHING_ASSISTANT ────────────────────────────────────────────────────

    @Test
    void create_teaching_assistant_saves_user_role_and_ta_profile() {
        User saved = savedUser(12L, "test@example.com");
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());
        when(roleRepository.findByName(RoleName.TEACHING_ASSISTANT)).thenReturn(Optional.of(taRole));
        when(userRepository.save(any(User.class))).thenReturn(saved);
        when(userRoleRepository.save(any(UserRole.class))).thenReturn(null);
        when(teachingAssistantProfileRepository.save(any(TeachingAssistantProfile.class))).thenReturn(null);

        CreateUserResponse res = service.createUser(request(RoleName.TEACHING_ASSISTANT));

        assertThat(res.getRole()).isEqualTo("TEACHING_ASSISTANT");

        verify(userRepository).save(any(User.class));
        verify(userRoleRepository).save(any(UserRole.class));
        verify(teachingAssistantProfileRepository).save(any(TeachingAssistantProfile.class));
        verify(coordinatorProfileRepository, never()).save(any());
        verify(supervisorProfileRepository, never()).save(any());
    }

    // ── ADMIN rejected ────────────────────────────────────────────────────────

    @Test
    void create_admin_is_rejected_with_illegal_argument() {
        assertThatThrownBy(() -> service.createUser(request(RoleName.ADMIN)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("ADMIN");

        verify(userRepository, never()).save(any());
        verify(userRoleRepository, never()).save(any());
    }

    // ── STUDENT redirected ────────────────────────────────────────────────────

    @Test
    void create_student_via_generic_endpoint_is_rejected() {
        assertThatThrownBy(() -> service.createUser(request(RoleName.STUDENT)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("/api/coordinator/students/create");

        verify(userRepository, never()).save(any());
    }

    // ── Duplicate email ───────────────────────────────────────────────────────

    @Test
    void duplicate_email_throws_duplicate_student_exception() {
        when(userRepository.findByEmail("dupe@example.com"))
                .thenReturn(Optional.of(savedUser(99L, "dupe@example.com")));

        assertThatThrownBy(() -> service.createUser(request(RoleName.COORDINATOR, "dupe@example.com")))
                .isInstanceOf(DuplicateStudentException.class)
                .hasMessageContaining("dupe@example.com");

        verify(userRepository, never()).save(any());
        verify(coordinatorProfileRepository, never()).save(any());
    }

    // ── Missing role seed ─────────────────────────────────────────────────────

    @Test
    void missing_role_seed_throws_illegal_state() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());
        when(roleRepository.findByName(RoleName.COORDINATOR)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.createUser(request(RoleName.COORDINATOR)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("COORDINATOR");
    }
}
