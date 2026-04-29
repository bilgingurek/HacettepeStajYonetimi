package com.pluribus.iwms.internship.service;

import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.InternshipDocument;
import com.pluribus.iwms.internship.domain.enums.*;
import com.pluribus.iwms.internship.dto.*;
import com.pluribus.iwms.internship.repository.InternshipDocumentRepository;
import com.pluribus.iwms.internship.repository.InternshipRepository;
import com.pluribus.iwms.rules.engine.RuleContext;
import com.pluribus.iwms.rules.engine.RuleContextFactory;
import com.pluribus.iwms.rules.engine.RuleEvaluationSummary;
import com.pluribus.iwms.rules.engine.RuleEngineService;
import com.pluribus.iwms.rules.engine.RulePhase;
import com.pluribus.iwms.rules.engine.RuleResult;
import com.pluribus.iwms.rules.engine.RuleResultStatus;
import com.pluribus.iwms.rules.engine.RuleSeverity;
import com.pluribus.iwms.rules.repository.RuleViolationRepository;
import com.pluribus.iwms.student.domain.StudentProfile;
import com.pluribus.iwms.student.repository.StudentProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("StudentInternshipApplicationService Tests")
class StudentInternshipApplicationServiceTest {

    @Mock
    private UserRepository userRepository;
    
    @Mock
    private StudentProfileRepository studentProfileRepository;
    
    @Mock
    private InternshipRepository internshipRepository;
    
    @Mock
    private InternshipDocumentRepository internshipDocumentRepository;
    
    @Mock
    private RuleEngineService ruleEngineService;
    
    @Mock
    private RuleContextFactory ruleContextFactory;
    
    @Mock
    private RuleViolationRepository ruleViolationRepository;

    @InjectMocks
    private StudentInternshipApplicationService service;

    private User testUser;
    private StudentProfile testStudentProfile;
    private Internship testInternship;

    @BeforeEach
    void setUp() {
        // Set up test properties
        ReflectionTestUtils.setField(service, "uploadDir", "./test-uploads");
        ReflectionTestUtils.setField(service, "documentsDeadlineDaysAfterEnd", 30);
        ReflectionTestUtils.setField(service, "documentsDeadlineEnforced", false);

        // Create test entities
        testUser = User.builder()
                .id(1L)
                .email("student@test.com")
                .firstName("John")
                .lastName("Doe")
                .build();

        testStudentProfile = StudentProfile.builder()
                .id(1L)
                .user(testUser)
                .studentNumber("12345678")
                .department("Computer Science")
                .classYear(3)
                .programType("BSc")
                .mandatoryInternshipEligibilityStatus(MandatoryInternshipEligibilityStatus.ELIGIBLE)
                .build();

        testInternship = Internship.builder()
                .id(1L)
                .student(testStudentProfile)
                .internshipType(InternshipType.MANDATORY)
                .courseCode(CourseCode.CS_301)
                .currentStatus(InternshipStatus.DRAFT)
                .title("Software Development Internship")
                .startDate(LocalDate.of(2024, 6, 1))
                .endDate(LocalDate.of(2024, 8, 31))
                .workingDays(60)
                .build();
    }

    @Nested
    @DisplayName("Overview Tests")
    class OverviewTests {

        @Test
        @DisplayName("Should return student internship overview with completed courses")
        void shouldReturnStudentOverview() {
            // Given
            when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(testUser));
            when(studentProfileRepository.findByUserId(1L)).thenReturn(Optional.of(testStudentProfile));
            when(internshipRepository.findByStudentIdAndCurrentStatus(1L, InternshipStatus.COMPLETED))
                    .thenReturn(List.of(
                            Internship.builder()
                                    .courseCode(CourseCode.CS_301)
                                    .currentStatus(InternshipStatus.COMPLETED)
                                    .build()
                    ));

            // When
            StudentInternshipOverviewResponse result = service.overview("student@test.com");

            // Then
            assertThat(result).isNotNull();
            assertThat(result.mandatoryEligibilityStatus()).isEqualTo(MandatoryInternshipEligibilityStatus.ELIGIBLE);
            assertThat(result.completedCourses()).containsExactly(CourseCode.CS_301);
        }

        @Test
        @DisplayName("Should handle student with no completed courses")
        void shouldHandleNoCompletedCourses() {
            // Given
            when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(testUser));
            when(studentProfileRepository.findByUserId(1L)).thenReturn(Optional.of(testStudentProfile));
            when(internshipRepository.findByStudentIdAndCurrentStatus(1L, InternshipStatus.COMPLETED))
                    .thenReturn(List.of());

            // When
            StudentInternshipOverviewResponse result = service.overview("student@test.com");

            // Then
            assertThat(result).isNotNull();
            assertThat(result.mandatoryEligibilityStatus()).isEqualTo(MandatoryInternshipEligibilityStatus.ELIGIBLE);
            assertThat(result.completedCourses()).isEmpty();
        }

        @Test
        @DisplayName("Should throw exception when user not found")
        void shouldThrowExceptionWhenUserNotFound() {
            // Given
            when(userRepository.findByEmail("nonexistent@test.com")).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> service.overview("nonexistent@test.com"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("userNotFound");
        }
    }

    @Nested
    @DisplayName("Create or Get Draft Tests")
    class CreateOrGetDraftTests {

        @Test
        @DisplayName("Should create new draft when none exists")
        void shouldCreateNewDraft() {
            // Given
            when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(testUser));
            when(studentProfileRepository.findByUserId(1L)).thenReturn(Optional.of(testStudentProfile));
            when(internshipRepository.findByStudentIdAndCurrentStatus(1L, InternshipStatus.COMPLETED))
                    .thenReturn(List.of());
            when(internshipRepository.findFirstByStudentIdAndCourseCodeOrderByUpdatedAtDesc(1L, CourseCode.CS_301))
                    .thenReturn(Optional.empty());
            when(internshipRepository.save(any(Internship.class))).thenReturn(testInternship);

            // When
            InternshipDraftResponse result = service.createOrGetDraft("student@test.com", CourseCode.CS_301);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.internshipId()).isEqualTo(1L);
            assertThat(result.courseCode()).isEqualTo(CourseCode.CS_301);
            assertThat(result.status()).isEqualTo(InternshipStatus.DRAFT);

            ArgumentCaptor<Internship> internshipCaptor = ArgumentCaptor.forClass(Internship.class);
            verify(internshipRepository).save(internshipCaptor.capture());
            Internship savedInternship = internshipCaptor.getValue();
            assertThat(savedInternship.getStudent()).isEqualTo(testStudentProfile);
            assertThat(savedInternship.getCourseCode()).isEqualTo(CourseCode.CS_301);
            assertThat(savedInternship.getCurrentStatus()).isEqualTo(InternshipStatus.DRAFT);
        }

        @Test
        @DisplayName("Should return existing draft when one exists")
        void shouldReturnExistingDraft() {
            // Given
            when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(testUser));
            when(studentProfileRepository.findByUserId(1L)).thenReturn(Optional.of(testStudentProfile));
            when(internshipRepository.findByStudentIdAndCurrentStatus(1L, InternshipStatus.COMPLETED))
                    .thenReturn(List.of());
            when(internshipRepository.findFirstByStudentIdAndCourseCodeOrderByUpdatedAtDesc(1L, CourseCode.CS_301))
                    .thenReturn(Optional.of(testInternship));

            // When
            InternshipDraftResponse result = service.createOrGetDraft("student@test.com", CourseCode.CS_301);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.internshipId()).isEqualTo(1L);
            assertThat(result.courseCode()).isEqualTo(CourseCode.CS_301);
            assertThat(result.status()).isEqualTo(InternshipStatus.DRAFT);
            
            verify(internshipRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when student not eligible")
        void shouldThrowExceptionWhenNotEligible() {
            // Given
            StudentProfile ineligibleProfile = StudentProfile.builder()
                    .id(1L)
                    .user(testUser)
                    .mandatoryInternshipEligibilityStatus(MandatoryInternshipEligibilityStatus.NOT_ELIGIBLE)
                    .build();

            when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(testUser));
            when(studentProfileRepository.findByUserId(1L)).thenReturn(Optional.of(ineligibleProfile));

            // When & Then
            assertThatThrownBy(() -> service.createOrGetDraft("student@test.com", CourseCode.CS_301))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("notEligible");
        }

        @Test
        @DisplayName("Should throw exception when course already completed")
        void shouldThrowExceptionWhenCourseAlreadyCompleted() {
            // Given
            when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(testUser));
            when(studentProfileRepository.findByUserId(1L)).thenReturn(Optional.of(testStudentProfile));
            when(internshipRepository.findByStudentIdAndCurrentStatus(1L, InternshipStatus.COMPLETED))
                    .thenReturn(List.of(
                            Internship.builder()
                                    .courseCode(CourseCode.CS_301)
                                    .currentStatus(InternshipStatus.COMPLETED)
                                    .build()
                    ));

            // When & Then
            assertThatThrownBy(() -> service.createOrGetDraft("student@test.com", CourseCode.CS_301))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("courseAlreadyCompleted");
        }
    }

    @Nested
    @DisplayName("Update Details Tests")
    class UpdateDetailsTests {

        @Test
        @DisplayName("Should update internship details successfully")
        void shouldUpdateInternshipDetails() {
            // Given
            UpdateInternshipDetailsRequest request = new UpdateInternshipDetailsRequest(
                    "Updated Title",
                    LocalDate.of(2024, 7, 1),
                    LocalDate.of(2024, 9, 30),
                    65
            );

            when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(testUser));
            when(studentProfileRepository.findByUserId(1L)).thenReturn(Optional.of(testStudentProfile));
            when(internshipRepository.findById(1L)).thenReturn(Optional.of(testInternship));
            when(internshipRepository.save(any(Internship.class))).thenReturn(testInternship);
            when(internshipDocumentRepository.findByInternshipIdAndDocumentType(1L, InternshipDocumentType.REPORT))
                    .thenReturn(Optional.empty());
            when(internshipDocumentRepository.findByInternshipIdAndDocumentType(1L, InternshipDocumentType.RESULT))
                    .thenReturn(Optional.empty());

            // When
            InternshipDetailsResponse result = service.updateDetails("student@test.com", 1L, request);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.internshipId()).isEqualTo(1L);

            ArgumentCaptor<Internship> internshipCaptor = ArgumentCaptor.forClass(Internship.class);
            verify(internshipRepository).save(internshipCaptor.capture());
            Internship updatedInternship = internshipCaptor.getValue();
            assertThat(updatedInternship.getTitle()).isEqualTo("Updated Title");
            assertThat(updatedInternship.getStartDate()).isEqualTo(LocalDate.of(2024, 7, 1));
            assertThat(updatedInternship.getEndDate()).isEqualTo(LocalDate.of(2024, 9, 30));
            assertThat(updatedInternship.getWorkingDays()).isEqualTo(65);
        }

        @Test
        @DisplayName("Should throw exception when working days less than 20")
        void shouldThrowExceptionWhenWorkingDaysTooLow() {
            // Given
            UpdateInternshipDetailsRequest request = new UpdateInternshipDetailsRequest(
                    "Title",
                    LocalDate.of(2024, 7, 1),
                    LocalDate.of(2024, 7, 15),
                    19
            );

            when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(testUser));
            when(studentProfileRepository.findByUserId(1L)).thenReturn(Optional.of(testStudentProfile));
            when(internshipRepository.findById(1L)).thenReturn(Optional.of(testInternship));

            // When & Then
            assertThatThrownBy(() -> service.updateDetails("student@test.com", 1L, request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("workingDaysMin20");
        }

        @Test
        @DisplayName("Should throw exception when start date after end date")
        void shouldThrowExceptionWhenInvalidDateRange() {
            // Given
            UpdateInternshipDetailsRequest request = new UpdateInternshipDetailsRequest(
                    "Title",
                    LocalDate.of(2024, 9, 1),
                    LocalDate.of(2024, 7, 31),
                    30
            );

            when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(testUser));
            when(studentProfileRepository.findByUserId(1L)).thenReturn(Optional.of(testStudentProfile));
            when(internshipRepository.findById(1L)).thenReturn(Optional.of(testInternship));

            // When & Then
            assertThatThrownBy(() -> service.updateDetails("student@test.com", 1L, request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("invalidDateRange");
        }
    }

    @Nested
    @DisplayName("Document Upload Tests")
    class DocumentUploadTests {

        @Test
        @DisplayName("Should upload document successfully")
        void shouldUploadDocumentSuccessfully() throws IOException {
            // Given
            MockMultipartFile file = new MockMultipartFile(
                    "file", 
                    "report.pdf", 
                    MediaType.APPLICATION_PDF_VALUE,
                    "PDF content".getBytes()
            );

            InternshipDocument document = InternshipDocument.builder()
                    .id(1L)
                    .internship(testInternship)
                    .documentType(InternshipDocumentType.REPORT)
                    .originalFilename("report.pdf")
                    .contentType(MediaType.APPLICATION_PDF_VALUE)
                    .fileSizeBytes(file.getSize())
                    .build();

            when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(testUser));
            when(studentProfileRepository.findByUserId(1L)).thenReturn(Optional.of(testStudentProfile));
            when(internshipRepository.findById(1L)).thenReturn(Optional.of(testInternship));
            when(internshipDocumentRepository.findByInternshipIdAndDocumentType(1L, InternshipDocumentType.REPORT))
                    .thenReturn(Optional.empty())
                    .thenReturn(Optional.of(document));
            when(internshipDocumentRepository.save(any(InternshipDocument.class))).thenReturn(document);
            when(internshipDocumentRepository.findByInternshipIdAndDocumentType(1L, InternshipDocumentType.RESULT))
                    .thenReturn(Optional.empty());

            // When
            InternshipDetailsResponse result = service.uploadDocument(
                    "student@test.com", 1L, InternshipDocumentType.REPORT, file
            );

            // Then
            assertThat(result).isNotNull();
            assertThat(result.reportUploaded()).isTrue();
            
            verify(internshipDocumentRepository).save(any(InternshipDocument.class));
        }

        @Test
        @DisplayName("Should throw exception when file is empty")
        void shouldThrowExceptionWhenFileEmpty() {
            // Given
            MockMultipartFile emptyFile = new MockMultipartFile("file", "", MediaType.APPLICATION_PDF_VALUE, new byte[0]);

            when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(testUser));
            when(studentProfileRepository.findByUserId(1L)).thenReturn(Optional.of(testStudentProfile));
            when(internshipRepository.findById(1L)).thenReturn(Optional.of(testInternship));

            // When & Then
            assertThatThrownBy(() -> service.uploadDocument(
                    "student@test.com", 1L, InternshipDocumentType.REPORT, emptyFile
            )).isInstanceOf(IllegalArgumentException.class)
              .hasMessage("fileMissing");
        }

        @Test
        @DisplayName("Should throw exception when file is not PDF")
        void shouldThrowExceptionWhenNotPdf() {
            // Given
            MockMultipartFile txtFile = new MockMultipartFile(
                    "file", "document.txt", "text/plain", "content".getBytes()
            );

            when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(testUser));
            when(studentProfileRepository.findByUserId(1L)).thenReturn(Optional.of(testStudentProfile));
            when(internshipRepository.findById(1L)).thenReturn(Optional.of(testInternship));

            // When & Then
            assertThatThrownBy(() -> service.uploadDocument(
                    "student@test.com", 1L, InternshipDocumentType.REPORT, txtFile
            )).isInstanceOf(IllegalArgumentException.class)
              .hasMessage("invalidFileFormat");
        }

        @Test
        @DisplayName("Should throw exception when file too large")
        void shouldThrowExceptionWhenFileTooLarge() {
            // Given
            byte[] largeContent = new byte[21 * 1024 * 1024]; // 21MB
            MockMultipartFile largeFile = new MockMultipartFile(
                    "file", "large.pdf", MediaType.APPLICATION_PDF_VALUE, largeContent
            );

            when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(testUser));
            when(studentProfileRepository.findByUserId(1L)).thenReturn(Optional.of(testStudentProfile));
            when(internshipRepository.findById(1L)).thenReturn(Optional.of(testInternship));

            // When & Then
            assertThatThrownBy(() -> service.uploadDocument(
                    "student@test.com", 1L, InternshipDocumentType.REPORT, largeFile
            )).isInstanceOf(IllegalArgumentException.class)
              .hasMessage("fileTooLarge");
        }
    }

    @Nested
    @DisplayName("Submit Documents Tests")
    class SubmitDocumentsTests {

        @Test
        @DisplayName("Should submit documents successfully when rules pass")
        void shouldSubmitDocumentsSuccessfully() {
            // Given
            SubmitDocumentsRequest request = new SubmitDocumentsRequest();
            
            testInternship.setTitle("Valid Title");
            testInternship.setStartDate(LocalDate.of(2024, 6, 1));
            testInternship.setEndDate(LocalDate.of(2024, 8, 31));
            testInternship.setWorkingDays(60);

            RuleContext context = RuleContext.builder()
                    .internship(testInternship)
                    .phase(RulePhase.APPLICATION)
                    .build();

            RuleEvaluationSummary successSummary = RuleEvaluationSummary.builder()
                    .results(List.of(
                            RuleResult.builder()
                                    .ruleCode("WORKING_DAYS_MIN")
                                    .ruleName("Minimum Working Days")
                                    .phase(RulePhase.APPLICATION)
                                    .status(RuleResultStatus.PASSED)
                                    .severity(RuleSeverity.ERROR)
                                    .message("Working days requirement met")
                                    .build()
                    ))
                    .overallStatus(RuleResultStatus.PASSED)
                    .build();

            when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(testUser));
            when(studentProfileRepository.findByUserId(1L)).thenReturn(Optional.of(testStudentProfile));
            when(internshipRepository.findById(1L)).thenReturn(Optional.of(testInternship));
            when(ruleContextFactory.buildForSubmission(testInternship)).thenReturn(context);
            when(ruleEngineService.evaluate(context, RulePhase.APPLICATION)).thenReturn(successSummary);
            when(internshipRepository.save(any(Internship.class))).thenReturn(testInternship);
            when(internshipDocumentRepository.findByInternshipIdAndDocumentType(1L, InternshipDocumentType.REPORT))
                    .thenReturn(Optional.empty());
            when(internshipDocumentRepository.findByInternshipIdAndDocumentType(1L, InternshipDocumentType.RESULT))
                    .thenReturn(Optional.empty());

            // When
            InternshipDetailsResponse result = service.submitDocuments("student@test.com", 1L, request);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.status()).isEqualTo(InternshipStatus.UNDER_REVIEW);
            
            verify(ruleViolationRepository).deleteByInternshipIdAndPhase(1L, RulePhase.APPLICATION.name());
            verify(internshipRepository).save(argThat(internship -> 
                    internship.getCurrentStatus() == InternshipStatus.UNDER_REVIEW));
        }

        @Test
        @DisplayName("Should fail submission when rules fail")
        void shouldFailSubmissionWhenRulesFail() {
            // Given
            SubmitDocumentsRequest request = new SubmitDocumentsRequest();
            
            testInternship.setTitle("Valid Title");
            testInternship.setStartDate(LocalDate.of(2024, 6, 1));
            testInternship.setEndDate(LocalDate.of(2024, 8, 31));
            testInternship.setWorkingDays(10); // Invalid: less than 20

            RuleContext context = RuleContext.builder()
                    .internship(testInternship)
                    .phase(RulePhase.APPLICATION)
                    .build();

            RuleEvaluationSummary failureSummary = RuleEvaluationSummary.builder()
                    .results(List.of(
                            RuleResult.builder()
                                    .ruleCode("WORKING_DAYS_MIN")
                                    .ruleName("Minimum Working Days")
                                    .phase(RulePhase.APPLICATION)
                                    .status(RuleResultStatus.FAILED)
                                    .severity(RuleSeverity.ERROR)
                                    .message("Working days must be at least 20")
                                    .build()
                    ))
                    .overallStatus(RuleResultStatus.FAILED)
                    .build();

            when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(testUser));
            when(studentProfileRepository.findByUserId(1L)).thenReturn(Optional.of(testStudentProfile));
            when(internshipRepository.findById(1L)).thenReturn(Optional.of(testInternship));
            when(ruleContextFactory.buildForSubmission(testInternship)).thenReturn(context);
            when(ruleEngineService.evaluate(context, RulePhase.APPLICATION)).thenReturn(failureSummary);
            when(internshipRepository.save(any(Internship.class))).thenReturn(testInternship);
            when(internshipDocumentRepository.findByInternshipIdAndDocumentType(1L, InternshipDocumentType.REPORT))
                    .thenReturn(Optional.empty());
            when(internshipDocumentRepository.findByInternshipIdAndDocumentType(1L, InternshipDocumentType.RESULT))
                    .thenReturn(Optional.empty());

            // When
            InternshipDetailsResponse result = service.submitDocuments("student@test.com", 1L, request);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.status()).isEqualTo(InternshipStatus.RULE_CHECK_FAILED);
            assertThat(result.ruleEvaluationSummary()).isNotNull();
            
            verify(ruleViolationRepository).deleteByInternshipIdAndPhase(1L, RulePhase.APPLICATION.name());
            verify(ruleViolationRepository).saveAll(anyList());
            verify(internshipRepository).save(argThat(internship -> 
                    internship.getCurrentStatus() == InternshipStatus.RULE_CHECK_FAILED));
        }

        @Test
        @DisplayName("Should throw exception when internship details incomplete")
        void shouldThrowExceptionWhenDetailsIncomplete() {
            // Given
            SubmitDocumentsRequest request = new SubmitDocumentsRequest();
            
            testInternship.setTitle(null); // Missing title

            when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(testUser));
            when(studentProfileRepository.findByUserId(1L)).thenReturn(Optional.of(testStudentProfile));
            when(internshipRepository.findById(1L)).thenReturn(Optional.of(testInternship));

            // When & Then
            assertThatThrownBy(() -> service.submitDocuments("student@test.com", 1L, request))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("internshipDetailsIncomplete");
        }
    }

    @Nested
    @DisplayName("Security and Access Control Tests")
    class SecurityTests {

        @Test
        @DisplayName("Should throw exception when accessing other student's internship")
        void shouldThrowExceptionWhenAccessingOtherStudentsInternship() {
            // Given
            StudentProfile otherStudentProfile = StudentProfile.builder()
                    .id(2L)
                    .build();

            Internship otherInternship = Internship.builder()
                    .id(1L)
                    .student(otherStudentProfile)
                    .build();

            when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(testUser));
            when(studentProfileRepository.findByUserId(1L)).thenReturn(Optional.of(testStudentProfile));
            when(internshipRepository.findById(1L)).thenReturn(Optional.of(otherInternship));

            // When & Then
            assertThatThrownBy(() -> service.details("student@test.com", 1L))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("forbidden");
        }

        @Test
        @DisplayName("Should throw exception when internship not found")
        void shouldThrowExceptionWhenInternshipNotFound() {
            // Given
            when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(testUser));
            when(studentProfileRepository.findByUserId(1L)).thenReturn(Optional.of(testStudentProfile));
            when(internshipRepository.findById(999L)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> service.details("student@test.com", 999L))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("internshipNotFound");
        }
    }

    @Nested
    @DisplayName("Student Profile Creation Tests")
    class StudentProfileCreationTests {

        @Test
        @DisplayName("Should create default profile for user without profile")
        void shouldCreateDefaultProfileForUserWithoutProfile() {
            // Given
            when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(testUser));
            when(studentProfileRepository.findByUserId(1L)).thenReturn(Optional.empty());
            when(studentProfileRepository.save(any(StudentProfile.class))).thenReturn(testStudentProfile);
            when(internshipRepository.findByStudentIdAndCurrentStatus(anyLong(), any()))
                    .thenReturn(List.of());

            // When
            StudentInternshipOverviewResponse result = service.overview("student@test.com");

            // Then
            assertThat(result).isNotNull();
            
            ArgumentCaptor<StudentProfile> profileCaptor = ArgumentCaptor.forClass(StudentProfile.class);
            verify(studentProfileRepository).save(profileCaptor.capture());
            StudentProfile createdProfile = profileCaptor.getValue();
            assertThat(createdProfile.getUser()).isEqualTo(testUser);
            assertThat(createdProfile.getMandatoryInternshipEligibilityStatus())
                    .isEqualTo(MandatoryInternshipEligibilityStatus.NOT_ELIGIBLE);
        }

        @Test
        @DisplayName("Should auto-enable dev seed user")
        void shouldAutoEnableDevSeedUser() {
            // Given
            User devUser = User.builder()
                    .id(1L)
                    .email("student1@cs.edu")
                    .build();

            StudentProfile devProfile = StudentProfile.builder()
                    .id(1L)
                    .user(devUser)
                    .mandatoryInternshipEligibilityStatus(MandatoryInternshipEligibilityStatus.NOT_ELIGIBLE)
                    .build();

            when(userRepository.findByEmail("student1@cs.edu")).thenReturn(Optional.of(devUser));
            when(studentProfileRepository.findByUserId(1L)).thenReturn(Optional.of(devProfile));
            when(studentProfileRepository.save(any(StudentProfile.class))).thenReturn(devProfile);
            when(internshipRepository.findByStudentIdAndCurrentStatus(anyLong(), any()))
                    .thenReturn(List.of());

            // When
            service.overview("student1@cs.edu");

            // Then
            ArgumentCaptor<StudentProfile> profileCaptor = ArgumentCaptor.forClass(StudentProfile.class);
            verify(studentProfileRepository).save(profileCaptor.capture());
            StudentProfile updatedProfile = profileCaptor.getValue();
            assertThat(updatedProfile.getMandatoryInternshipEligibilityStatus())
                    .isEqualTo(MandatoryInternshipEligibilityStatus.ELIGIBLE);
        }
    }
}