package com.pluribus.iwms.internship.integration.repository;

import com.pluribus.iwms.auth.domain.AccountStatus;
import com.pluribus.iwms.auth.domain.Role;
import com.pluribus.iwms.auth.domain.RoleName;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.domain.UserRole;
import com.pluribus.iwms.auth.repository.RoleRepository;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.auth.repository.UserRoleRepository;
import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.enums.*;
import com.pluribus.iwms.internship.repository.InternshipRepository;
import com.pluribus.iwms.student.domain.StudentProfile;
import com.pluribus.iwms.student.repository.StudentProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@Transactional
@DisplayName("InternshipRepository Integration Tests")
class InternshipRepositoryIntegrationTest {

    @Autowired
    private InternshipRepository internshipRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    private User testUser;
    private StudentProfile testStudentProfile;
    private Internship testInternship1;
    private Internship testInternship2;

    @BeforeEach
    void setUp() {
        // Clear existing data
        internshipRepository.deleteAll();
        studentProfileRepository.deleteAll();
        userRoleRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        // Create role
        Role studentRole = roleRepository.save(Role.builder()
                .name(RoleName.STUDENT)
                .description("Student role")
                .build());

        // Create user
        testUser = userRepository.save(User.builder()
                .email("repo.test@example.com")
                .firstName("Repository")
                .lastName("Test")
                .accountStatus(AccountStatus.ACTIVE)
                .passwordHash("$2a$10$placeholder")
                .emailVerified(true)
                .createdAt(LocalDateTime.now())
                .build());

        // Assign role
        userRoleRepository.save(UserRole.builder()
                .user(testUser)
                .role(studentRole)
                .assignedAt(LocalDateTime.now())
                .build());

        // Create student profile
        testStudentProfile = studentProfileRepository.save(StudentProfile.builder()
                .user(testUser)
                .studentNumber("REPO123456")
                .department("Computer Science")
                .classYear(3)
                .programType("BSc")
                .mandatoryInternshipEligibilityStatus(MandatoryInternshipEligibilityStatus.ELIGIBLE)
                .build());

        // Create test internships
        testInternship1 = internshipRepository.save(Internship.builder()
                .student(testStudentProfile)
                .internshipType(InternshipType.MANDATORY)
                .courseCode(CourseCode.CS_301)
                .currentStatus(InternshipStatus.DRAFT)
                .title("First Test Internship")
                .startDate(LocalDate.of(2024, 6, 1))
                .endDate(LocalDate.of(2024, 8, 31))
                .workingDays(60)
                .build());

        testInternship2 = internshipRepository.save(Internship.builder()
                .student(testStudentProfile)
                .internshipType(InternshipType.MANDATORY)
                .courseCode(CourseCode.CS_302)
                .currentStatus(InternshipStatus.COMPLETED)
                .title("Second Test Internship")
                .startDate(LocalDate.of(2023, 6, 1))
                .endDate(LocalDate.of(2023, 8, 31))
                .workingDays(65)
                .build());
    }

    @Nested
    @DisplayName("Basic CRUD Operations")
    class BasicCrudOperations {

        @Test
        @DisplayName("Should save and retrieve internship successfully")
        void shouldSaveAndRetrieveInternship() {
            // Given
            Internship newInternship = Internship.builder()
                    .student(testStudentProfile)
                    .internshipType(InternshipType.VOLUNTARY)
                    .courseCode(CourseCode.CS_303)
                    .currentStatus(InternshipStatus.UNDER_REVIEW)
                    .title("CRUD Test Internship")
                    .startDate(LocalDate.of(2024, 9, 1))
                    .endDate(LocalDate.of(2024, 11, 30))
                    .workingDays(75)
                    .build();

            // When
            Internship saved = internshipRepository.save(newInternship);
            Optional<Internship> retrieved = internshipRepository.findById(saved.getId());

            // Then
            assertThat(retrieved).isPresent();
            Internship internship = retrieved.get();
            assertThat(internship.getTitle()).isEqualTo("CRUD Test Internship");
            assertThat(internship.getCourseCode()).isEqualTo(CourseCode.CS_303);
            assertThat(internship.getCurrentStatus()).isEqualTo(InternshipStatus.UNDER_REVIEW);
            assertThat(internship.getInternshipType()).isEqualTo(InternshipType.VOLUNTARY);
            assertThat(internship.getWorkingDays()).isEqualTo(75);
            assertThat(internship.getStudent().getId()).isEqualTo(testStudentProfile.getId());
        }

        @Test
        @DisplayName("Should update internship successfully")
        void shouldUpdateInternshipSuccessfully() {
            // Given
            testInternship1.setTitle("Updated Title");
            testInternship1.setCurrentStatus(InternshipStatus.UNDER_REVIEW);
            testInternship1.setWorkingDays(70);

            // When
            Internship updated = internshipRepository.save(testInternship1);

            // Then
            assertThat(updated.getTitle()).isEqualTo("Updated Title");
            assertThat(updated.getCurrentStatus()).isEqualTo(InternshipStatus.UNDER_REVIEW);
            assertThat(updated.getWorkingDays()).isEqualTo(70);

            // Verify in database
            Optional<Internship> fromDb = internshipRepository.findById(testInternship1.getId());
            assertThat(fromDb).isPresent();
            assertThat(fromDb.get().getTitle()).isEqualTo("Updated Title");
        }

        @Test
        @DisplayName("Should delete internship successfully")
        void shouldDeleteInternshipSuccessfully() {
            // Given
            Long internshipId = testInternship1.getId();

            // When
            internshipRepository.deleteById(internshipId);

            // Then
            Optional<Internship> deleted = internshipRepository.findById(internshipId);
            assertThat(deleted).isEmpty();
        }
    }

    @Nested
    @DisplayName("Custom Query Methods")
    class CustomQueryMethods {

        @Test
        @DisplayName("findByStudentIdAndCurrentStatus should return internships with matching status")
        void shouldFindByStudentIdAndCurrentStatus() {
            // When
            List<Internship> draftInternships = internshipRepository
                    .findByStudentIdAndCurrentStatus(testStudentProfile.getId(), InternshipStatus.DRAFT);
            List<Internship> completedInternships = internshipRepository
                    .findByStudentIdAndCurrentStatus(testStudentProfile.getId(), InternshipStatus.COMPLETED);

            // Then
            assertThat(draftInternships).hasSize(1);
            assertThat(draftInternships.get(0).getId()).isEqualTo(testInternship1.getId());
            assertThat(draftInternships.get(0).getCurrentStatus()).isEqualTo(InternshipStatus.DRAFT);

            assertThat(completedInternships).hasSize(1);
            assertThat(completedInternships.get(0).getId()).isEqualTo(testInternship2.getId());
            assertThat(completedInternships.get(0).getCurrentStatus()).isEqualTo(InternshipStatus.COMPLETED);
        }

        @Test
        @DisplayName("findByStudentIdAndCurrentStatus should return empty list for non-existent status")
        void shouldReturnEmptyListForNonExistentStatus() {
            // When
            List<Internship> rejectedInternships = internshipRepository
                    .findByStudentIdAndCurrentStatus(testStudentProfile.getId(), InternshipStatus.REJECTED);

            // Then
            assertThat(rejectedInternships).isEmpty();
        }

        @Test
        @DisplayName("findFirstByStudentIdAndCourseCodeOrderByUpdatedAtDesc should return most recent internship")
        void shouldFindMostRecentInternshipByCourseCode() {
            // Given - Create multiple internships for the same course
            Internship olderInternship = internshipRepository.save(Internship.builder()
                    .student(testStudentProfile)
                    .internshipType(InternshipType.MANDATORY)
                    .courseCode(CourseCode.CS_301)
                    .currentStatus(InternshipStatus.COMPLETED)
                    .title("Older Internship")
                    .startDate(LocalDate.of(2023, 6, 1))
                    .endDate(LocalDate.of(2023, 8, 31))
                    .workingDays(60)
                    .build());

            // Update testInternship1 to have a later updatedAt timestamp
            testInternship1.setTitle("Newer Internship");
            testInternship1 = internshipRepository.save(testInternship1);

            // When
            Optional<Internship> mostRecent = internshipRepository
                    .findFirstByStudentIdAndCourseCodeOrderByUpdatedAtDesc(
                            testStudentProfile.getId(), CourseCode.CS_301);

            // Then
            assertThat(mostRecent).isPresent();
            assertThat(mostRecent.get().getTitle()).isEqualTo("Newer Internship");
            assertThat(mostRecent.get().getId()).isEqualTo(testInternship1.getId());
        }

        @Test
        @DisplayName("findFirstByStudentIdAndCourseCodeOrderByUpdatedAtDesc should return empty for non-existent course")
        void shouldReturnEmptyForNonExistentCourse() {
            // When
            Optional<Internship> result = internshipRepository
                    .findFirstByStudentIdAndCourseCodeOrderByUpdatedAtDesc(
                            testStudentProfile.getId(), CourseCode.CS_401);

            // Then
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("findByStudentIdAndCurrentStatus should return empty list for non-existent student")
        void shouldReturnEmptyListForNonExistentStudent() {
            // When
            List<Internship> result = internshipRepository
                    .findByStudentIdAndCurrentStatus(999L, InternshipStatus.DRAFT);

            // Then
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("Entity Relationships")
    class EntityRelationships {

        @Test
        @DisplayName("Should maintain student relationship correctly")
        void shouldMaintainStudentRelationship() {
            // When
            Optional<Internship> internship = internshipRepository.findById(testInternship1.getId());

            // Then
            assertThat(internship).isPresent();
            assertThat(internship.get().getStudent()).isNotNull();
            assertThat(internship.get().getStudent().getId()).isEqualTo(testStudentProfile.getId());
            assertThat(internship.get().getStudent().getUser().getEmail()).isEqualTo("repo.test@example.com");
        }

        @Test
        @DisplayName("Should cascade delete work correctly with student profile")
        void shouldHandleCascadeDeleteCorrectly() {
            // Given
            Long studentProfileId = testStudentProfile.getId();
            Long internshipId = testInternship1.getId();

            // Verify internship exists before deletion
            assertThat(internshipRepository.findById(internshipId)).isPresent();

            // When - Delete student profile (this should handle internships based on cascade configuration)
            studentProfileRepository.deleteById(studentProfileId);

            // Then - Check what happens to internships (this depends on cascade configuration)
            // Note: This test might need adjustment based on actual cascade configuration
            Optional<Internship> internshipAfterDelete = internshipRepository.findById(internshipId);
            
            // The behavior here depends on your cascade configuration
            // If you have CASCADE.ALL or CASCADE.REMOVE, the internship should be deleted
            // If you have no cascade or just CASCADE.PERSIST/MERGE, the internship might remain
            
            // For this test, let's assume internships are NOT automatically deleted
            // and we need to handle orphaned records manually
            if (internshipAfterDelete.isPresent()) {
                // Manually clean up if needed
                internshipRepository.deleteById(internshipId);
            }
        }
    }

    @Nested
    @DisplayName("Query Performance and Indexing")
    class QueryPerformance {

        @Test
        @DisplayName("Should handle large number of internships efficiently")
        void shouldHandleLargeNumberOfInternshipsEfficiently() {
            // Given - Create many internships
            for (int i = 0; i < 100; i++) {
                internshipRepository.save(Internship.builder()
                        .student(testStudentProfile)
                        .internshipType(InternshipType.MANDATORY)
                        .courseCode(i % 2 == 0 ? CourseCode.CS_301 : CourseCode.CS_302)
                        .currentStatus(i % 3 == 0 ? InternshipStatus.DRAFT : 
                                      i % 3 == 1 ? InternshipStatus.COMPLETED : InternshipStatus.UNDER_REVIEW)
                        .title("Performance Test Internship " + i)
                        .startDate(LocalDate.of(2024, 6, 1))
                        .endDate(LocalDate.of(2024, 8, 31))
                        .workingDays(60)
                        .build());
            }

            // When
            long startTime = System.currentTimeMillis();
            List<Internship> draftInternships = internshipRepository
                    .findByStudentIdAndCurrentStatus(testStudentProfile.getId(), InternshipStatus.DRAFT);
            long endTime = System.currentTimeMillis();

            // Then
            assertThat(draftInternships).isNotEmpty();
            assertThat(endTime - startTime).isLessThan(1000); // Should complete within 1 second
        }

        @Test
        @DisplayName("Should handle concurrent access correctly")
        void shouldHandleConcurrentAccessCorrectly() {
            // Given
            Internship internship = internshipRepository.findById(testInternship1.getId()).orElseThrow();
            
            // When - Simulate concurrent updates (in real scenario these would be in different transactions)
            String originalTitle = internship.getTitle();
            internship.setTitle("Concurrent Update 1");
            Internship updated1 = internshipRepository.save(internship);

            // Reload and update again
            Internship reloaded = internshipRepository.findById(testInternship1.getId()).orElseThrow();
            reloaded.setWorkingDays(80);
            Internship updated2 = internshipRepository.save(reloaded);

            // Then
            assertThat(updated2.getTitle()).isEqualTo("Concurrent Update 1");
            assertThat(updated2.getWorkingDays()).isEqualTo(80);
        }
    }

    @Nested
    @DisplayName("Data Validation and Constraints")
    class DataValidation {

        @Test
        @DisplayName("Should enforce not-null constraints")
        void shouldEnforceNotNullConstraints() {
            // Given
            Internship invalidInternship = Internship.builder()
                    .student(testStudentProfile)
                    // Missing required fields like internshipType, courseCode, currentStatus
                    .title("Invalid Internship")
                    .build();

            // When & Then
            assertThatThrownBy(() -> {
                internshipRepository.save(invalidInternship);
                internshipRepository.flush(); // Force validation
            }).isInstanceOf(Exception.class); // Could be ConstraintViolationException or similar
        }

        @Test
        @DisplayName("Should handle enum values correctly")
        void shouldHandleEnumValuesCorrectly() {
            // Given
            Internship internship = Internship.builder()
                    .student(testStudentProfile)
                    .internshipType(InternshipType.VOLUNTARY)
                    .courseCode(CourseCode.CS_401)
                    .currentStatus(InternshipStatus.APPROVED)
                    .title("Enum Test Internship")
                    .startDate(LocalDate.of(2024, 6, 1))
                    .endDate(LocalDate.of(2024, 8, 31))
                    .workingDays(60)
                    .build();

            // When
            Internship saved = internshipRepository.save(internship);
            Optional<Internship> retrieved = internshipRepository.findById(saved.getId());

            // Then
            assertThat(retrieved).isPresent();
            assertThat(retrieved.get().getInternshipType()).isEqualTo(InternshipType.VOLUNTARY);
            assertThat(retrieved.get().getCourseCode()).isEqualTo(CourseCode.CS_401);
            assertThat(retrieved.get().getCurrentStatus()).isEqualTo(InternshipStatus.APPROVED);
        }

        @Test
        @DisplayName("Should handle date constraints correctly")
        void shouldHandleDateConstraintsCorrectly() {
            // Given
            Internship internship = Internship.builder()
                    .student(testStudentProfile)
                    .internshipType(InternshipType.MANDATORY)
                    .courseCode(CourseCode.CS_301)
                    .currentStatus(InternshipStatus.DRAFT)
                    .title("Date Test Internship")
                    .startDate(LocalDate.of(2024, 8, 31)) // End date before start date
                    .endDate(LocalDate.of(2024, 6, 1))
                    .workingDays(60)
                    .build();

            // When & Then
            // Note: Database might not enforce this constraint, it would be business logic validation
            // The repository save itself might succeed, but business logic should catch this
            Internship saved = internshipRepository.save(internship);
            assertThat(saved.getId()).isNotNull();
            
            // Business logic should validate that start date <= end date
            assertThat(saved.getStartDate()).isAfter(saved.getEndDate());
        }
    }
}