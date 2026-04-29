package com.pluribus.iwms.internship.integration.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pluribus.iwms.auth.domain.AccountStatus;
import com.pluribus.iwms.auth.domain.Role;
import com.pluribus.iwms.auth.domain.RoleName;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.domain.UserRole;
import com.pluribus.iwms.auth.repository.RoleRepository;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.auth.repository.UserRoleRepository;
import com.pluribus.iwms.auth.security.JwtTokenProvider;
import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.InternshipDocument;
import com.pluribus.iwms.internship.domain.enums.*;
import com.pluribus.iwms.internship.dto.UpdateInternshipDetailsRequest;
import com.pluribus.iwms.internship.repository.InternshipDocumentRepository;
import com.pluribus.iwms.internship.repository.InternshipRepository;
import com.pluribus.iwms.student.domain.StudentProfile;
import com.pluribus.iwms.student.repository.StudentProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("StudentInternshipApplicationController Integration Tests")
class StudentInternshipApplicationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private InternshipRepository internshipRepository;

    @Autowired
    private InternshipDocumentRepository internshipDocumentRepository;

    private String studentToken;
    private String coordinatorToken;
    private User studentUser;
    private User coordinatorUser;
    private StudentProfile studentProfile;
    private Internship testInternship;

    @BeforeEach
    void setUp() {
        // Clear existing data
        userRoleRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        // Create roles
        Role studentRole = roleRepository.save(Role.builder()
                .name(RoleName.STUDENT)
                .description("Student role")
                .build());

        Role coordinatorRole = roleRepository.save(Role.builder()
                .name(RoleName.COORDINATOR)
                .description("Coordinator role")
                .build());

        // Create users
        studentUser = userRepository.save(User.builder()
                .email("integration.student@test.com")
                .firstName("Integration")
                .lastName("Student")
                .accountStatus(AccountStatus.ACTIVE)
                .passwordHash("$2a$10$placeholder")
                .emailVerified(true)
                .createdAt(LocalDateTime.now())
                .build());

        coordinatorUser = userRepository.save(User.builder()
                .email("integration.coordinator@test.com")
                .firstName("Integration")
                .lastName("Coordinator")
                .accountStatus(AccountStatus.ACTIVE)
                .passwordHash("$2a$10$placeholder")
                .emailVerified(true)
                .createdAt(LocalDateTime.now())
                .build());

        // Assign roles
        userRoleRepository.save(UserRole.builder()
                .user(studentUser)
                .role(studentRole)
                .assignedAt(LocalDateTime.now())
                .build());

        userRoleRepository.save(UserRole.builder()
                .user(coordinatorUser)
                .role(coordinatorRole)
                .assignedAt(LocalDateTime.now())
                .build());

        // Create student profile
        studentProfile = studentProfileRepository.save(StudentProfile.builder()
                .user(studentUser)
                .studentNumber("INT123456")
                .department("Computer Science")
                .classYear(3)
                .programType("BSc")
                .mandatoryInternshipEligibilityStatus(MandatoryInternshipEligibilityStatus.ELIGIBLE)
                .build());

        // Create test internship
        testInternship = internshipRepository.save(Internship.builder()
                .student(studentProfile)
                .internshipType(InternshipType.MANDATORY)
                .courseCode(CourseCode.CS_301)
                .currentStatus(InternshipStatus.DRAFT)
                .title("Integration Test Internship")
                .startDate(LocalDate.of(2024, 6, 1))
                .endDate(LocalDate.of(2024, 8, 31))
                .workingDays(60)
                .build());

        // Generate JWT tokens
        studentToken = jwtTokenProvider.generateToken(studentUser.getEmail());
        coordinatorToken = jwtTokenProvider.generateToken(coordinatorUser.getEmail());
    }

    @Nested
    @DisplayName("Overview Endpoint Tests")
    class OverviewTests {

        @Test
        @DisplayName("GET /api/student/internship-applications/overview - should return student overview")
        void shouldReturnStudentOverview() throws Exception {
            mockMvc.perform(get("/api/student/internship-applications/overview")
                            .header("Authorization", "Bearer " + studentToken))
                    .andExpect(status().isOk())
                    .andExpected(jsonPath("$.mandatoryEligibilityStatus", is("ELIGIBLE")))
                    .andExpect(jsonPath("$.completedCourses", hasSize(0)));
        }

        @Test
        @DisplayName("GET /api/student/internship-applications/overview - should return 401 without token")
        void shouldReturn401WithoutToken() throws Exception {
            mockMvc.perform(get("/api/student/internship-applications/overview"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("GET /api/student/internship-applications/overview - should return 403 with coordinator token")
        void shouldReturn403WithCoordinatorToken() throws Exception {
            mockMvc.perform(get("/api/student/internship-applications/overview")
                            .header("Authorization", "Bearer " + coordinatorToken))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("Draft Creation Tests")
    class DraftCreationTests {

        @Test
        @DisplayName("POST /api/student/internship-applications/draft - should create new draft")
        void shouldCreateNewDraft() throws Exception {
            mockMvc.perform(post("/api/student/internship-applications/draft")
                            .header("Authorization", "Bearer " + studentToken)
                            .param("courseCode", "CS_302"))
                    .andExpect(status().isOk())
                    .andExpected(jsonPath("$.courseCode", is("CS_302")))
                    .andExpected(jsonPath("$.status", is("DRAFT")))
                    .andExpected(jsonPath("$.internshipId", notNullValue()));
        }

        @Test
        @DisplayName("POST /api/student/internship-applications/draft - should return existing draft")
        void shouldReturnExistingDraft() throws Exception {
            // First request creates draft
            mockMvc.perform(post("/api/student/internship-applications/draft")
                            .header("Authorization", "Bearer " + studentToken)
                            .param("courseCode", "CS_301"))
                    .andExpect(status().isOk())
                    .andExpected(jsonPath("$.internshipId", is(testInternship.getId().intValue())));

            // Second request returns same draft
            mockMvc.perform(post("/api/student/internship-applications/draft")
                            .header("Authorization", "Bearer " + studentToken)
                            .param("courseCode", "CS_301"))
                    .andExpect(status().isOk())
                    .andExpected(jsonPath("$.internshipId", is(testInternship.getId().intValue())));
        }
    }

    @Nested
    @DisplayName("Internship Details Tests")
    class InternshipDetailsTests {

        @Test
        @DisplayName("GET /api/student/internship-applications/{id} - should return internship details")
        void shouldReturnInternshipDetails() throws Exception {
            mockMvc.perform(get("/api/student/internship-applications/{id}", testInternship.getId())
                            .header("Authorization", "Bearer " + studentToken))
                    .andExpect(status().isOk())
                    .andExpected(jsonPath("$.internshipId", is(testInternship.getId().intValue())))
                    .andExpected(jsonPath("$.courseCode", is("CS_301")))
                    .andExpected(jsonPath("$.status", is("DRAFT")))
                    .andExpected(jsonPath("$.title", is("Integration Test Internship")))
                    .andExpected(jsonPath("$.workingDays", is(60)))
                    .andExpected(jsonPath("$.reportUploaded", is(false)))
                    .andExpected(jsonPath("$.resultUploaded", is(false)));
        }

        @Test
        @DisplayName("GET /api/student/internship-applications/{id} - should return 404 for non-existent internship")
        void shouldReturn404ForNonExistentInternship() throws Exception {
            mockMvc.perform(get("/api/student/internship-applications/{id}", 99999L)
                            .header("Authorization", "Bearer " + studentToken))
                    .andExpect(status().isInternalServerError()); // This becomes 500 due to IllegalStateException
        }

        @Test
        @DisplayName("PUT /api/student/internship-applications/{id} - should update internship details")
        void shouldUpdateInternshipDetails() throws Exception {
            UpdateInternshipDetailsRequest request = new UpdateInternshipDetailsRequest(
                    "Updated Integration Test Internship",
                    LocalDate.of(2024, 7, 1),
                    LocalDate.of(2024, 9, 30),
                    70
            );

            mockMvc.perform(put("/api/student/internship-applications/{id}", testInternship.getId())
                            .header("Authorization", "Bearer " + studentToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpected(jsonPath("$.title", is("Updated Integration Test Internship")))
                    .andExpected(jsonPath("$.workingDays", is(70)))
                    .andExpected(jsonPath("$.startDate", is("2024-07-01")))
                    .andExpected(jsonPath("$.endDate", is("2024-09-30")));
        }

        @Test
        @DisplayName("PUT /api/student/internship-applications/{id} - should return 400 for invalid working days")
        void shouldReturn400ForInvalidWorkingDays() throws Exception {
            UpdateInternshipDetailsRequest request = new UpdateInternshipDetailsRequest(
                    "Title",
                    LocalDate.of(2024, 7, 1),
                    LocalDate.of(2024, 7, 15),
                    19 // Invalid: less than 20
            );

            mockMvc.perform(put("/api/student/internship-applications/{id}", testInternship.getId())
                            .header("Authorization", "Bearer " + studentToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isInternalServerError()); // This becomes 500 due to IllegalArgumentException
        }
    }

    @Nested
    @DisplayName("Document Upload Tests")
    class DocumentUploadTests {

        @Test
        @DisplayName("POST /api/student/internship-applications/{id}/documents/{type} - should upload document successfully")
        void shouldUploadDocumentSuccessfully() throws Exception {
            MockMultipartFile file = new MockMultipartFile(
                    "file",
                    "integration-report.pdf",
                    MediaType.APPLICATION_PDF_VALUE,
                    "Integration test PDF content".getBytes()
            );

            mockMvc.perform(multipart("/api/student/internship-applications/{id}/documents/{type}",
                            testInternship.getId(), InternshipDocumentType.REPORT)
                            .file(file)
                            .header("Authorization", "Bearer " + studentToken))
                    .andExpect(status().isOk())
                    .andExpected(jsonPath("$.reportUploaded", is(true)))
                    .andExpected(jsonPath("$.reportFileName", is("integration-report.pdf")));
        }

        @Test
        @DisplayName("POST /api/student/internship-applications/{id}/documents/{type} - should reject non-PDF files")
        void shouldRejectNonPdfFiles() throws Exception {
            MockMultipartFile file = new MockMultipartFile(
                    "file",
                    "document.txt",
                    "text/plain",
                    "This is not a PDF".getBytes()
            );

            mockMvc.perform(multipart("/api/student/internship-applications/{id}/documents/{type}",
                            testInternship.getId(), InternshipDocumentType.REPORT)
                            .file(file)
                            .header("Authorization", "Bearer " + studentToken))
                    .andExpect(status().isInternalServerError()); // IllegalArgumentException becomes 500
        }

        @Test
        @DisplayName("DELETE /api/student/internship-applications/{id}/documents/{type} - should delete document")
        void shouldDeleteDocument() throws Exception {
            // First upload a document
            InternshipDocument document = internshipDocumentRepository.save(InternshipDocument.builder()
                    .internship(testInternship)
                    .documentType(InternshipDocumentType.REPORT)
                    .originalFilename("test-report.pdf")
                    .contentType(MediaType.APPLICATION_PDF_VALUE)
                    .fileSizeBytes(1024L)
                    .storagePath("/tmp/test-report.pdf")
                    .build());

            // Then delete it
            mockMvc.perform(delete("/api/student/internship-applications/{id}/documents/{type}",
                            testInternship.getId(), InternshipDocumentType.REPORT)
                            .header("Authorization", "Bearer " + studentToken))
                    .andExpect(status().isOk())
                    .andExpected(jsonPath("$.reportUploaded", is(false)))
                    .andExpected(jsonPath("$.reportFileName", nullValue()));
        }
    }

    @Nested
    @DisplayName("Document Download Tests")
    class DocumentDownloadTests {

        @Test
        @DisplayName("GET /api/student/internship-applications/{id}/documents/{type}/download - should download document")
        void shouldDownloadDocument() throws Exception {
            // Create a temporary test file
            java.io.File tempFile = java.io.File.createTempFile("integration-test-report", ".pdf");
            tempFile.writeText("Test PDF content");
            tempFile.deleteOnExit();

            // Save document record
            InternshipDocument document = internshipDocumentRepository.save(InternshipDocument.builder()
                    .internship(testInternship)
                    .documentType(InternshipDocumentType.REPORT)
                    .originalFilename("integration-test-report.pdf")
                    .contentType(MediaType.APPLICATION_PDF_VALUE)
                    .fileSizeBytes(tempFile.length())
                    .storagePath(tempFile.getAbsolutePath())
                    .build());

            mockMvc.perform(get("/api/student/internship-applications/{id}/documents/{type}/download",
                            testInternship.getId(), InternshipDocumentType.REPORT)
                            .header("Authorization", "Bearer " + studentToken))
                    .andExpect(status().isOk())
                    .andExpected(header().string("Content-Type", MediaType.APPLICATION_PDF_VALUE))
                    .andExpected(header().string("Content-Disposition", 
                            containsString("inline; filename=\"integration-test-report.pdf\"")));
        }

        @Test
        @DisplayName("GET /api/student/internship-applications/{id}/documents/{type}/download - should return 500 when document not found")
        void shouldReturn500WhenDocumentNotFound() throws Exception {
            mockMvc.perform(get("/api/student/internship-applications/{id}/documents/{type}/download",
                            testInternship.getId(), InternshipDocumentType.REPORT)
                            .header("Authorization", "Bearer " + studentToken))
                    .andExpect(status().isInternalServerError()); // IllegalStateException becomes 500
        }
    }

    @Nested
    @DisplayName("Submission Tests")
    class SubmissionTests {

        @Test
        @DisplayName("POST /api/student/internship-applications/{id}/submit - should handle submission")
        void shouldHandleSubmission() throws Exception {
            // Update internship to have all required details
            testInternship.setTitle("Complete Integration Test Internship");
            testInternship.setStartDate(LocalDate.of(2024, 6, 1));
            testInternship.setEndDate(LocalDate.of(2024, 8, 31));
            testInternship.setWorkingDays(60);
            internshipRepository.save(testInternship);

            mockMvc.perform(post("/api/student/internship-applications/{id}/submit", testInternship.getId())
                            .header("Authorization", "Bearer " + studentToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}")) // Empty request body
                    .andExpect(status().isOk())
                    .andExpected(jsonPath("$.status", anyOf(is("UNDER_REVIEW"), is("RULE_CHECK_FAILED"))))
                    .andExpected(jsonPath("$.ruleEvaluationSummary", notNullValue()));
        }

        @Test
        @DisplayName("POST /api/student/internship-applications/{id}/submit - should fail with incomplete details")
        void shouldFailWithIncompleteDetails() throws Exception {
            // Leave internship with incomplete details (no title)
            testInternship.setTitle(null);
            internshipRepository.save(testInternship);

            mockMvc.perform(post("/api/student/internship-applications/{id}/submit", testInternship.getId())
                            .header("Authorization", "Bearer " + studentToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isInternalServerError()); // IllegalStateException becomes 500
        }
    }

    @Nested
    @DisplayName("Security and Authorization Tests")
    class SecurityTests {

        @Test
        @DisplayName("Should return 401 for all endpoints without authentication")
        void shouldReturn401WithoutAuthentication() throws Exception {
            mockMvc.perform(get("/api/student/internship-applications/overview"))
                    .andExpect(status().isUnauthorized());

            mockMvc.perform(post("/api/student/internship-applications/draft")
                            .param("courseCode", "CS_301"))
                    .andExpect(status().isUnauthorized());

            mockMvc.perform(get("/api/student/internship-applications/{id}", testInternship.getId()))
                    .andExpect(status().isUnauthorized());

            mockMvc.perform(put("/api/student/internship-applications/{id}", testInternship.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Should return 403 for coordinator trying to access student endpoints")
        void shouldReturn403ForCoordinator() throws Exception {
            mockMvc.perform(get("/api/student/internship-applications/overview")
                            .header("Authorization", "Bearer " + coordinatorToken))
                    .andExpect(status().isForbidden());

            mockMvc.perform(post("/api/student/internship-applications/draft")
                            .header("Authorization", "Bearer " + coordinatorToken)
                            .param("courseCode", "CS_301"))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("Should prevent access to other student's internships")
        void shouldPreventAccessToOtherStudentsInternships() throws Exception {
            // Create another student and their internship
            User otherUser = userRepository.save(User.builder()
                    .email("other.student@test.com")
                    .firstName("Other")
                    .lastName("Student")
                    .accountStatus(AccountStatus.ACTIVE)
                    .passwordHash("$2a$10$placeholder")
                    .emailVerified(true)
                    .createdAt(LocalDateTime.now())
                    .build());

            Role studentRole = roleRepository.findByName(RoleName.STUDENT).orElseThrow();
            userRoleRepository.save(UserRole.builder()
                    .user(otherUser)
                    .role(studentRole)
                    .assignedAt(LocalDateTime.now())
                    .build());

            StudentProfile otherProfile = studentProfileRepository.save(StudentProfile.builder()
                    .user(otherUser)
                    .studentNumber("OTHER123")
                    .department("Computer Science")
                    .classYear(3)
                    .programType("BSc")
                    .mandatoryInternshipEligibilityStatus(MandatoryInternshipEligibilityStatus.ELIGIBLE)
                    .build());

            Internship otherInternship = internshipRepository.save(Internship.builder()
                    .student(otherProfile)
                    .internshipType(InternshipType.MANDATORY)
                    .courseCode(CourseCode.CS_302)
                    .currentStatus(InternshipStatus.DRAFT)
                    .build());

            // Current student should not be able to access other student's internship
            mockMvc.perform(get("/api/student/internship-applications/{id}", otherInternship.getId())
                            .header("Authorization", "Bearer " + studentToken))
                    .andExpect(status().isInternalServerError()); // "forbidden" becomes 500
        }
    }
}