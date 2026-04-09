package com.pluribus.iwms.coordinator.service;

import com.pluribus.iwms.auth.domain.AccountStatus;
import com.pluribus.iwms.auth.domain.Role;
import com.pluribus.iwms.auth.domain.RoleName;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.domain.UserRole;
import com.pluribus.iwms.auth.repository.RoleRepository;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.auth.repository.UserRoleRepository;
import com.pluribus.iwms.internship.domain.enums.MandatoryInternshipEligibilityStatus;
import org.mockito.quality.Strictness;
import com.pluribus.iwms.coordinator.dto.StudentImportResultResponse;
import com.pluribus.iwms.coordinator.dto.StudentImportRow;
import com.pluribus.iwms.student.domain.StudentProfile;
import com.pluribus.iwms.student.repository.StudentProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.HashSet;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for StudentImportService.
 * The ExcelStudentParser is mocked out — we exercise the orchestration logic only.
 */
@ExtendWith(MockitoExtension.class)
@org.mockito.junit.jupiter.MockitoSettings(strictness = Strictness.LENIENT)
class StudentImportServiceTest {

    @Mock private ExcelStudentParser parser;
    @Mock private StudentImportValidationService validationService;
    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private UserRoleRepository userRoleRepository;
    @Mock private StudentProfileRepository studentProfileRepository;

    @InjectMocks
    private StudentImportService service;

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
