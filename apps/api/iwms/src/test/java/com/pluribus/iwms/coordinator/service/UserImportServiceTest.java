package com.pluribus.iwms.coordinator.service;

import java.util.HashSet;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;
import org.springframework.mock.web.MockMultipartFile;

import com.pluribus.iwms.auth.domain.AccountStatus;
import com.pluribus.iwms.auth.domain.Role;
import com.pluribus.iwms.auth.domain.RoleName;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.domain.UserRole;
import com.pluribus.iwms.auth.repository.RoleRepository;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.auth.repository.UserRoleRepository;
import com.pluribus.iwms.coordinator.dto.StudentImportResultResponse;
import com.pluribus.iwms.coordinator.dto.StudentImportRow;
import com.pluribus.iwms.internship.domain.enums.MandatoryInternshipEligibilityStatus;
import com.pluribus.iwms.student.domain.StudentProfile;
import com.pluribus.iwms.student.repository.StudentProfileRepository;

/**
 * Unit tests for UserImportService (CSV import path).
 * The ExcelStudentParser is mocked out — we exercise the orchestration logic only.
 */
@ExtendWith(MockitoExtension.class)
@org.mockito.junit.jupiter.MockitoSettings(strictness = Strictness.LENIENT)
class UserImportServiceTest {

    @Mock private ExcelStudentParser parser;
    @Mock private StudentImportValidationService validationService;
    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private UserRoleRepository userRoleRepository;
    @Mock private StudentProfileRepository studentProfileRepository;

    @InjectMocks
    private UserImportService service;

    private Role studentRole;
    private MockMultipartFile dummyFile;

    @BeforeEach
    void setUp() {
        studentRole = Role.builder().id(1L).name(RoleName.STUDENT).build();
        dummyFile = new MockMultipartFile("file", "students.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                new byte[]{1, 2, 3});
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private StudentImportRow validRow(int rowNumber, String studentNumber, String email) {
        return StudentImportRow.builder()
                .rowNumber(rowNumber)
                .studentNumber(studentNumber)
                .firstName("Ali")
                .lastName("Demir")
                .email(email)
                .department("CS")
                .classYear("3")
                .programType("BACHELOR")
                .mandatoryInternshipEligibilityStatus("ELIGIBLE")
                .build();
    }

    private User userWithId(Long id, String email) {
        return User.builder()
                .id(id)
                .email(email)
                .firstName("Ali")
                .lastName("Demir")
                .accountStatus(AccountStatus.PENDING)
                .enabled(true)
                .userRoles(new HashSet<>())
                .build();
    }

    // -----------------------------------------------------------------------
    // New student — create path
    // -----------------------------------------------------------------------

    @Test
    void new_student_creates_user_role_and_profile() {
        var row = validRow(2, "STU001", "ali@cs.edu");

        when(parser.parse(dummyFile)).thenReturn(java.util.List.of(row));
        when(validationService.validate(any())).thenReturn(java.util.List.of());
        when(roleRepository.findByName(RoleName.STUDENT)).thenReturn(Optional.of(studentRole));
        when(userRepository.findByEmail("ali@cs.edu")).thenReturn(Optional.empty());
        when(studentProfileRepository.findByStudentNumber("STU001")).thenReturn(Optional.empty());

        User savedUser = userWithId(10L, "ali@cs.edu");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(userRoleRepository.save(any(UserRole.class))).thenReturn(null);
        when(studentProfileRepository.save(any(StudentProfile.class))).thenReturn(null);

        StudentImportResultResponse result = service.importStudents(dummyFile);

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getInsertedCount()).isEqualTo(1);
        assertThat(result.getUpdatedCount()).isEqualTo(0);
        assertThat(result.getErrors()).isEmpty();

        verify(userRepository).save(any(User.class));
        verify(userRoleRepository).save(any(UserRole.class));
        verify(studentProfileRepository).save(any(StudentProfile.class));
    }

    // -----------------------------------------------------------------------
    // Existing student — update path
    // -----------------------------------------------------------------------

    @Test
    void existing_student_is_updated_not_duplicated() {
        var row = validRow(2, "STU001", "ali@cs.edu");

        User existingUser = userWithId(10L, "ali@cs.edu");
        existingUser.getUserRoles().add(UserRole.builder().user(existingUser).role(studentRole).build());

        StudentProfile existingProfile = StudentProfile.builder()
                .id(5L)
                .user(existingUser)
                .studentNumber("STU001")
                .department("OldDept")
                .classYear(2)
                .mandatoryInternshipEligibilityStatus(MandatoryInternshipEligibilityStatus.NOT_ELIGIBLE)
                .build();

        when(parser.parse(dummyFile)).thenReturn(java.util.List.of(row));
        when(validationService.validate(any())).thenReturn(java.util.List.of());
        when(roleRepository.findByName(RoleName.STUDENT)).thenReturn(Optional.of(studentRole));
        when(userRepository.findByEmail("ali@cs.edu")).thenReturn(Optional.of(existingUser));
        when(studentProfileRepository.findByUser(existingUser)).thenReturn(Optional.of(existingProfile));
        when(studentProfileRepository.findByStudentNumber("STU001")).thenReturn(Optional.of(existingProfile));
        when(userRepository.save(any(User.class))).thenReturn(existingUser);
        when(studentProfileRepository.save(any(StudentProfile.class))).thenReturn(existingProfile);

        StudentImportResultResponse result = service.importStudents(dummyFile);

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getUpdatedCount()).isEqualTo(1);
        assertThat(result.getInsertedCount()).isEqualTo(0);
        assertThat(existingProfile.getDepartment()).isEqualTo("CS");

        // UserRoleRepository.save should NOT be called — role already assigned
        verify(userRoleRepository, never()).save(any());
    }

    // -----------------------------------------------------------------------
    // Email conflict — belongs to non-student user
    // -----------------------------------------------------------------------

    @Test
    void email_belonging_to_non_student_user_rejects_import() {
        var row = validRow(2, "STU001", "coordinator@cs.edu");

        // A coordinator-user exists with that email
        User coordinatorUser = userWithId(99L, "coordinator@cs.edu");

        when(parser.parse(dummyFile)).thenReturn(java.util.List.of(row));
        when(validationService.validate(any())).thenReturn(java.util.List.of());
        when(roleRepository.findByName(RoleName.STUDENT)).thenReturn(Optional.of(studentRole));
        when(userRepository.findByEmail("coordinator@cs.edu")).thenReturn(Optional.of(coordinatorUser));
        // No student profile for this user
        when(studentProfileRepository.findByUser(coordinatorUser)).thenReturn(Optional.empty());
        when(studentProfileRepository.findByStudentNumber(anyString())).thenReturn(Optional.empty());

        StudentImportResultResponse result = service.importStudents(dummyFile);

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getErrors()).anyMatch(e -> e.getField().equals("email"));

        // No DB writes should have happened
        verify(userRepository, never()).save(any());
        verify(studentProfileRepository, never()).save(any());
    }

    // -----------------------------------------------------------------------
    // Email conflict — belongs to a different student
    // -----------------------------------------------------------------------

    @Test
    void email_belonging_to_different_student_rejects_import() {
        var row = validRow(2, "STU001", "other@cs.edu");

        User otherUser = userWithId(50L, "other@cs.edu");
        StudentProfile otherProfile = StudentProfile.builder()
                .id(9L)
                .user(otherUser)
                .studentNumber("STU999") // different student!
                .department("Physics")
                .classYear(4)
                .mandatoryInternshipEligibilityStatus(MandatoryInternshipEligibilityStatus.ELIGIBLE)
                .build();

        when(parser.parse(dummyFile)).thenReturn(java.util.List.of(row));
        when(validationService.validate(any())).thenReturn(java.util.List.of());
        when(roleRepository.findByName(RoleName.STUDENT)).thenReturn(Optional.of(studentRole));
        when(userRepository.findByEmail("other@cs.edu")).thenReturn(Optional.of(otherUser));
        when(studentProfileRepository.findByUser(otherUser)).thenReturn(Optional.of(otherProfile));
        when(studentProfileRepository.findByStudentNumber("STU001")).thenReturn(Optional.empty());

        StudentImportResultResponse result = service.importStudents(dummyFile);

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getErrors()).anyMatch(e ->
                e.getField().equals("email") && e.getMessage().contains("STU999"));

        verify(userRepository, never()).save(any());
    }

    // -----------------------------------------------------------------------
    // Regression: repeated import is idempotent for role assignment
    // -----------------------------------------------------------------------

    @Test
    void repeated_import_of_same_student_does_not_create_duplicate_role() {
        // Arrange: existing student whose userRoles set already contains the STUDENT role
        var row = validRow(2, "STU001", "ali@cs.edu");
        User existingUser = userWithId(10L, "ali@cs.edu");
        existingUser.getUserRoles().add(UserRole.builder().user(existingUser).role(studentRole).build());

        StudentProfile existingProfile = StudentProfile.builder()
                .id(5L)
                .user(existingUser)
                .studentNumber("STU001")
                .department("CS")
                .classYear(3)
                .mandatoryInternshipEligibilityStatus(MandatoryInternshipEligibilityStatus.ELIGIBLE)
                .build();

        when(parser.parse(dummyFile)).thenReturn(java.util.List.of(row));
        when(validationService.validate(any())).thenReturn(java.util.List.of());
        when(roleRepository.findByName(RoleName.STUDENT)).thenReturn(Optional.of(studentRole));
        when(userRepository.findByEmail("ali@cs.edu")).thenReturn(Optional.of(existingUser));
        when(studentProfileRepository.findByUser(existingUser)).thenReturn(Optional.of(existingProfile));
        when(studentProfileRepository.findByStudentNumber("STU001")).thenReturn(Optional.of(existingProfile));
        when(userRepository.save(any(User.class))).thenReturn(existingUser);
        when(studentProfileRepository.save(any(StudentProfile.class))).thenReturn(existingProfile);

        // Act: import the same student a second time
        StudentImportResultResponse result = service.importStudents(dummyFile);

        // Assert: update counted, role NOT re-inserted
        assertThat(result.getUpdatedCount()).isEqualTo(1);
        assertThat(result.getInsertedCount()).isEqualTo(0);
        verify(userRoleRepository, never()).save(any());
    }

    // -----------------------------------------------------------------------
    // Regression: changed fields are propagated on update
    // -----------------------------------------------------------------------

    @Test
    void changed_fields_are_updated_correctly() {
        // Arrange: existing profile with old data
        var row = validRow(2, "STU001", "ali@cs.edu");
        // row has department="CS", classYear="3", eligibility="ELIGIBLE"

        User existingUser = userWithId(10L, "ali@cs.edu");
        existingUser.getUserRoles().add(UserRole.builder().user(existingUser).role(studentRole).build());

        StudentProfile existingProfile = StudentProfile.builder()
                .id(5L)
                .user(existingUser)
                .studentNumber("STU001")
                .department("OldDept")
                .classYear(1)
                .mandatoryInternshipEligibilityStatus(MandatoryInternshipEligibilityStatus.NOT_ELIGIBLE)
                .build();

        when(parser.parse(dummyFile)).thenReturn(java.util.List.of(row));
        when(validationService.validate(any())).thenReturn(java.util.List.of());
        when(roleRepository.findByName(RoleName.STUDENT)).thenReturn(Optional.of(studentRole));
        when(userRepository.findByEmail("ali@cs.edu")).thenReturn(Optional.of(existingUser));
        when(studentProfileRepository.findByUser(existingUser)).thenReturn(Optional.of(existingProfile));
        when(studentProfileRepository.findByStudentNumber("STU001")).thenReturn(Optional.of(existingProfile));
        when(userRepository.save(any(User.class))).thenReturn(existingUser);
        when(studentProfileRepository.save(any(StudentProfile.class))).thenReturn(existingProfile);

        // Act
        service.importStudents(dummyFile);

        // Assert: profile mutated in place with new values
        assertThat(existingProfile.getDepartment()).isEqualTo("CS");
        assertThat(existingProfile.getClassYear()).isEqualTo(3);
        assertThat(existingProfile.getMandatoryInternshipEligibilityStatus())
                .isEqualTo(MandatoryInternshipEligibilityStatus.ELIGIBLE);
        // User name fields updated too
        assertThat(existingUser.getFirstName()).isEqualTo("Ali");
        // Profile save must have been called
        verify(studentProfileRepository).save(existingProfile);
    }

    // -----------------------------------------------------------------------
    // Regression: mixed batch inserts new + updates existing
    // -----------------------------------------------------------------------

    @Test
    void batch_with_existing_and_new_students_counts_correctly() {
        var newRow = validRow(2, "STU_NEW", "new@cs.edu");
        var existingRow = validRow(3, "STU001", "ali@cs.edu");

        User existingUser = userWithId(10L, "ali@cs.edu");
        existingUser.getUserRoles().add(UserRole.builder().user(existingUser).role(studentRole).build());
        StudentProfile existingProfile = StudentProfile.builder()
                .id(5L)
                .user(existingUser)
                .studentNumber("STU001")
                .department("CS")
                .classYear(3)
                .mandatoryInternshipEligibilityStatus(MandatoryInternshipEligibilityStatus.ELIGIBLE)
                .build();

        User savedNewUser = userWithId(99L, "new@cs.edu");

        when(parser.parse(dummyFile)).thenReturn(java.util.List.of(newRow, existingRow));
        when(validationService.validate(any())).thenReturn(java.util.List.of());
        when(roleRepository.findByName(RoleName.STUDENT)).thenReturn(Optional.of(studentRole));

        // Email checks (conflict detection)
        when(userRepository.findByEmail("new@cs.edu")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("ali@cs.edu")).thenReturn(Optional.of(existingUser));
        when(studentProfileRepository.findByUser(existingUser)).thenReturn(Optional.of(existingProfile));

        // Student-number lookups (routing new vs update)
        when(studentProfileRepository.findByStudentNumber("STU_NEW")).thenReturn(Optional.empty());
        when(studentProfileRepository.findByStudentNumber("STU001")).thenReturn(Optional.of(existingProfile));

        when(userRepository.save(any(User.class))).thenReturn(savedNewUser);
        when(studentProfileRepository.save(any(StudentProfile.class))).thenReturn(null);
        when(userRoleRepository.save(any(UserRole.class))).thenReturn(null);

        StudentImportResultResponse result = service.importStudents(dummyFile);

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getInsertedCount()).isEqualTo(1);
        assertThat(result.getUpdatedCount()).isEqualTo(1);
        // New student gets a role; existing student must NOT trigger another save
        verify(userRoleRepository).save(any(UserRole.class));
    }

    // -----------------------------------------------------------------------
    // Missing STUDENT role seed
    // -----------------------------------------------------------------------

    @Test
    void missing_student_role_seed_throws_illegal_state() {
        var row = validRow(2, "STU001", "ali@cs.edu");

        when(parser.parse(dummyFile)).thenReturn(java.util.List.of(row));
        when(validationService.validate(any())).thenReturn(java.util.List.of());
        when(roleRepository.findByName(RoleName.STUDENT)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.importStudents(dummyFile))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("STUDENT role is not seeded");
    }

    // -----------------------------------------------------------------------
    // Validation errors short-circuit DB
    // -----------------------------------------------------------------------

    @Test
    void validation_errors_prevent_db_writes() {
        var row = validRow(2, "STU001", "bad-email");

        when(parser.parse(dummyFile)).thenReturn(java.util.List.of(row));
        when(validationService.validate(any())).thenReturn(
                java.util.List.of(new com.pluribus.iwms.coordinator.dto.StudentImportErrorItem(
                        2, "email", "Invalid email format")));

        StudentImportResultResponse result = service.importStudents(dummyFile);

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getFailedCount()).isEqualTo(1);

        verify(roleRepository, never()).findByName(any());
        verify(userRepository, never()).save(any());
    }
}
