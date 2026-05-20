package com.pluribus.iwms.internship.service;

import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.InternshipDocument;
import com.pluribus.iwms.internship.domain.enums.CourseCode;
import com.pluribus.iwms.internship.domain.enums.InternshipDocumentType;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.domain.enums.InternshipType;
import com.pluribus.iwms.internship.domain.enums.MandatoryInternshipEligibilityStatus;
import com.pluribus.iwms.internship.dto.InternshipDetailsResponse;
import com.pluribus.iwms.internship.dto.InternshipDraftResponse;
import com.pluribus.iwms.internship.dto.StudentInternshipOverviewResponse;
import com.pluribus.iwms.internship.dto.SubmitDocumentsRequest;
import com.pluribus.iwms.internship.dto.UpdateInternshipDetailsRequest;
import com.pluribus.iwms.internship.repository.InternshipDocumentRepository;
import com.pluribus.iwms.internship.repository.InternshipRepository;
import com.pluribus.iwms.rules.engine.RuleContext;
import com.pluribus.iwms.rules.engine.RuleContextFactory;
import com.pluribus.iwms.rules.engine.RuleEngineService;
import com.pluribus.iwms.rules.engine.RuleEvaluationSummary;
import com.pluribus.iwms.rules.engine.RulePhase;
import com.pluribus.iwms.rules.engine.RuleResult;
import com.pluribus.iwms.rules.engine.RuleSeverity;
import com.pluribus.iwms.rules.repository.RuleViolationRepository;
import com.pluribus.iwms.student.domain.StudentProfile;
import com.pluribus.iwms.student.repository.StudentProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@org.mockito.junit.jupiter.MockitoSettings(strictness = Strictness.LENIENT)
class StudentInternshipApplicationServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private StudentProfileRepository studentProfileRepository;
    @Mock private InternshipRepository internshipRepository;
    @Mock private InternshipDocumentRepository internshipDocumentRepository;
    @Mock private RuleEngineService ruleEngineService;
    @Mock private RuleContextFactory ruleContextFactory;
    @Mock private RuleViolationRepository ruleViolationRepository;
    @Mock private com.pluribus.iwms.auth.repository.SupervisorAccessCodeRepository supervisorAccessCodeRepository;
    @Mock private com.pluribus.iwms.coordinator.repository.InternshipPeriodRepository internshipPeriodRepository;
    @Mock private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @InjectMocks
    private StudentInternshipApplicationService service;

    private static final String EMAIL = "student@cs.edu";
    private static final Long PROFILE_ID = 1L;
    private static final Long INTERNSHIP_ID = 10L;

    private User user;
    private StudentProfile profile;
    private Internship internship;

    @BeforeEach
    void setUp() {
        user = User.builder().id(100L).email(EMAIL).firstName("Ali").lastName("Demir").build();

        profile = StudentProfile.builder()
                .id(PROFILE_ID)
                .user(user)
                .studentNumber("ST001")
                .department("CS")
                .classYear(3)
                .mandatoryInternshipEligibilityStatus(MandatoryInternshipEligibilityStatus.ELIGIBLE)
                .build();

        internship = Internship.builder()
                .id(INTERNSHIP_ID)
                .student(profile)
                .internshipType(InternshipType.MANDATORY)
                .courseCode(CourseCode.BBM325)
                .currentStatus(InternshipStatus.DRAFT)
                .title("Internship at ACME")
                .startDate(LocalDate.of(2024, 6, 1))
                .endDate(LocalDate.of(2024, 8, 31))
                .workingDays(60)
                .build();

        // Common stubs
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(studentProfileRepository.findByUserId(user.getId())).thenReturn(Optional.of(profile));
    }

    // ── Helper stubs ───────────────────────────────────────────────────────────

    private void stubDocuments(boolean reportPresent, boolean resultPresent) {
        when(internshipDocumentRepository.findByInternshipIdAndDocumentType(INTERNSHIP_ID, InternshipDocumentType.REPORT))
                .thenReturn(reportPresent ? Optional.of(doc(InternshipDocumentType.REPORT)) : Optional.empty());
        when(internshipDocumentRepository.findByInternshipIdAndDocumentType(INTERNSHIP_ID, InternshipDocumentType.RESULT))
                .thenReturn(resultPresent ? Optional.of(doc(InternshipDocumentType.RESULT)) : Optional.empty());
    }

    private InternshipDocument doc(InternshipDocumentType type) {
        return InternshipDocument.builder()
                .internship(internship)
                .documentType(type)
                .originalFilename(type.name().toLowerCase() + ".pdf")
                .storagePath("/tmp/" + type.name() + ".pdf")
                .contentType("application/pdf")
                .fileSizeBytes(1024L)
                .build();
    }

    private RuleEvaluationSummary passingRules() {
        return new RuleEvaluationSummary(RulePhase.APPLICATION,
                List.of(RuleResult.passed("R001", "DummyRule", RulePhase.APPLICATION)));
    }

    private RuleEvaluationSummary blockingFailureRules() {
        return new RuleEvaluationSummary(RulePhase.APPLICATION,
                List.of(RuleResult.failed("R001", "DummyRule", RulePhase.APPLICATION,
                        RuleSeverity.BLOCKING, "Rule failed")));
    }

    // ── overview ──────────────────────────────────────────────────────────────

    @Test
    void overview_eligibleStudent_returnsEligibleStatus() {
        when(internshipRepository.findByStudentIdAndCurrentStatus(PROFILE_ID, InternshipStatus.COMPLETED))
                .thenReturn(List.of());

        StudentInternshipOverviewResponse result = service.overview(EMAIL);

        assertThat(result.mandatoryEligibilityStatus()).isEqualTo(MandatoryInternshipEligibilityStatus.ELIGIBLE);
        assertThat(result.completedCourses()).isEmpty();
    }

    @Test
    void overview_withCompletedInternship_includesCompletedCourse() {
        Internship completed = Internship.builder()
                .id(99L).student(profile)
                .courseCode(CourseCode.BBM325)
                .currentStatus(InternshipStatus.COMPLETED)
                .internshipType(InternshipType.MANDATORY)
                .build();
        when(internshipRepository.findByStudentIdAndCurrentStatus(PROFILE_ID, InternshipStatus.COMPLETED))
                .thenReturn(List.of(completed));

        StudentInternshipOverviewResponse result = service.overview(EMAIL);

        assertThat(result.completedCourses()).contains(CourseCode.BBM325);
    }

    @Test
    void overview_userNotFound_throwsIllegalState() {
        when(userRepository.findByEmail("unknown@cs.edu")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.overview("unknown@cs.edu"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("userNotFound");
    }

    // ── createOrGetDraft ──────────────────────────────────────────────────────

    @Test
    void createOrGetDraft_eligibleNoExisting_createsNewDraft() {
        when(internshipRepository.findByStudentIdAndCurrentStatus(PROFILE_ID, InternshipStatus.COMPLETED))
                .thenReturn(List.of());
        when(internshipRepository.findFirstByStudentIdAndCourseCodeOrderByUpdatedAtDesc(PROFILE_ID, CourseCode.BBM325))
                .thenReturn(Optional.empty());
        when(internshipRepository.save(any(Internship.class))).thenReturn(internship);

        InternshipDraftResponse result = service.createOrGetDraft(EMAIL, CourseCode.BBM325);

        assertThat(result.internshipId()).isEqualTo(INTERNSHIP_ID);
        assertThat(result.status()).isEqualTo(InternshipStatus.DRAFT);
        verify(internshipRepository).save(any(Internship.class));
    }

    @Test
    void createOrGetDraft_eligibleExistingDraft_returnsDraftWithoutCreate() {
        when(internshipRepository.findByStudentIdAndCurrentStatus(PROFILE_ID, InternshipStatus.COMPLETED))
                .thenReturn(List.of());
        when(internshipRepository.findFirstByStudentIdAndCourseCodeOrderByUpdatedAtDesc(PROFILE_ID, CourseCode.BBM325))
                .thenReturn(Optional.of(internship));

        InternshipDraftResponse result = service.createOrGetDraft(EMAIL, CourseCode.BBM325);

        assertThat(result.internshipId()).isEqualTo(INTERNSHIP_ID);
        verify(internshipRepository, never()).save(any());
    }

    @Test
    void createOrGetDraft_notEligible_throwsIllegalState() {
        profile.setMandatoryInternshipEligibilityStatus(MandatoryInternshipEligibilityStatus.NOT_ELIGIBLE);

        assertThatThrownBy(() -> service.createOrGetDraft(EMAIL, CourseCode.BBM325))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("notEligible");
    }

    @Test
    void createOrGetDraft_courseAlreadyCompleted_throwsIllegalState() {
        Internship completed = Internship.builder()
                .id(5L).student(profile)
                .courseCode(CourseCode.BBM325)
                .currentStatus(InternshipStatus.COMPLETED)
                .internshipType(InternshipType.MANDATORY)
                .build();
        when(internshipRepository.findByStudentIdAndCurrentStatus(PROFILE_ID, InternshipStatus.COMPLETED))
                .thenReturn(List.of(completed));

        assertThatThrownBy(() -> service.createOrGetDraft(EMAIL, CourseCode.BBM325))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("courseAlreadyCompleted");
    }

    // ── details ───────────────────────────────────────────────────────────────

    @Test
    void details_ownedInternship_returnsResponse() {
        when(internshipRepository.findById(INTERNSHIP_ID)).thenReturn(Optional.of(internship));
        stubDocuments(true, false);

        InternshipDetailsResponse result = service.details(EMAIL, INTERNSHIP_ID);

        assertThat(result.internshipId()).isEqualTo(INTERNSHIP_ID);
        assertThat(result.reportUploaded()).isTrue();
        assertThat(result.resultUploaded()).isFalse();
        assertThat(result.deadlinePassed()).isFalse(); // deadline not enforced by default
    }

    @Test
    void details_internshipNotFound_throwsIllegalState() {
        when(internshipRepository.findById(INTERNSHIP_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.details(EMAIL, INTERNSHIP_ID))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("internshipNotFound");
    }

    @Test
    void details_wrongOwner_throwsForbidden() {
        StudentProfile otherProfile = StudentProfile.builder().id(999L).user(user).build();
        Internship otherInternship = Internship.builder()
                .id(INTERNSHIP_ID).student(otherProfile)
                .internshipType(InternshipType.MANDATORY).build();
        when(internshipRepository.findById(INTERNSHIP_ID)).thenReturn(Optional.of(otherInternship));

        assertThatThrownBy(() -> service.details(EMAIL, INTERNSHIP_ID))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("forbidden");
    }

    // ── updateDetails ─────────────────────────────────────────────────────────

    @Test
    void updateDetails_validRequest_updatesAndReturns() {
        UpdateInternshipDetailsRequest req = new UpdateInternshipDetailsRequest(
                "New Title",
                LocalDate.of(2024, 6, 1),
                LocalDate.of(2024, 8, 31),
                60,
                "supervisor@test.com",
                "John Doe",
                "Acme Corp"
        );
        when(internshipRepository.findById(INTERNSHIP_ID)).thenReturn(Optional.of(internship));
        when(internshipRepository.save(any())).thenReturn(internship);
        stubDocuments(false, false);

        InternshipDetailsResponse result = service.updateDetails(EMAIL, INTERNSHIP_ID, req);

        assertThat(result.internshipId()).isEqualTo(INTERNSHIP_ID);
        verify(internshipRepository).save(internship);
    }

    @Test
    void updateDetails_workingDaysBelow20_throwsIllegalArgument() {
        UpdateInternshipDetailsRequest req = new UpdateInternshipDetailsRequest(
                "Title",
                LocalDate.of(2024, 6, 1),
                LocalDate.of(2024, 8, 31),
                10,
                "supervisor@test.com",
                "John Doe",
                "Acme Corp"
        );
        when(internshipRepository.findById(INTERNSHIP_ID)).thenReturn(Optional.of(internship));

        assertThatThrownBy(() -> service.updateDetails(EMAIL, INTERNSHIP_ID, req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("workingDaysMin20");
    }

    @Test
    void updateDetails_startAfterEnd_throwsIllegalArgument() {
        UpdateInternshipDetailsRequest req = new UpdateInternshipDetailsRequest(
                "Title",
                LocalDate.of(2024, 9, 1),
                LocalDate.of(2024, 8, 31),
                20,
                "supervisor@test.com",
                "John Doe",
                "Acme Corp"
        );
        when(internshipRepository.findById(INTERNSHIP_ID)).thenReturn(Optional.of(internship));

        assertThatThrownBy(() -> service.updateDetails(EMAIL, INTERNSHIP_ID, req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("invalidDateRange");
    }

    // ── submitDocuments ───────────────────────────────────────────────────────

    @Test
    void submitDocuments_rulesPass_transitionsToWaitingCompanyConfirmation() {
        when(internshipRepository.findById(INTERNSHIP_ID)).thenReturn(Optional.of(internship));
        when(ruleContextFactory.buildForSubmission(internship)).thenReturn(mock(RuleContext.class));
        when(ruleEngineService.evaluate(any(RuleContext.class), eq(RulePhase.APPLICATION))).thenReturn(passingRules());
        doNothing().when(ruleViolationRepository).deleteByInternshipIdAndPhase(any(), any());
        when(ruleViolationRepository.saveAll(any())).thenReturn(List.of());
        when(internshipRepository.save(any())).thenReturn(internship);
        stubDocuments(true, true);

        SubmitDocumentsRequest req = new SubmitDocumentsRequest(true, true);
        InternshipDetailsResponse result = service.submitDocuments(EMAIL, INTERNSHIP_ID, req);

        // New workflow: submit -> supervisor queue, then UNDER_REVIEW after supervisor signs.
        verify(internshipRepository, atLeastOnce())
                .save(argThat(i -> i.getCurrentStatus() == InternshipStatus.WAITING_COMPANY_CONFIRMATION));
    }

    @Test
    void submitDocuments_blockingRuleFailure_transitionsToRuleCheckFailed() {
        when(internshipRepository.findById(INTERNSHIP_ID)).thenReturn(Optional.of(internship));
        when(ruleContextFactory.buildForSubmission(internship)).thenReturn(mock(RuleContext.class));
        when(ruleEngineService.evaluate(any(RuleContext.class), eq(RulePhase.APPLICATION))).thenReturn(blockingFailureRules());
        doNothing().when(ruleViolationRepository).deleteByInternshipIdAndPhase(any(), any());
        when(ruleViolationRepository.saveAll(any())).thenReturn(List.of());
        when(internshipRepository.save(any())).thenReturn(internship);
        stubDocuments(true, true);

        SubmitDocumentsRequest req = new SubmitDocumentsRequest(true, true);
        service.submitDocuments(EMAIL, INTERNSHIP_ID, req);

        verify(internshipRepository).save(argThat(i -> i.getCurrentStatus() == InternshipStatus.RULE_CHECK_FAILED));
    }

    @Test
    void submitDocuments_incompleteDetails_throwsIllegalState() {
        Internship incomplete = Internship.builder()
                .id(INTERNSHIP_ID)
                .student(profile)
                .internshipType(InternshipType.MANDATORY)
                .currentStatus(InternshipStatus.DRAFT)
                .build(); // no title, startDate, endDate, workingDays
        when(internshipRepository.findById(INTERNSHIP_ID)).thenReturn(Optional.of(incomplete));

        assertThatThrownBy(() -> service.submitDocuments(EMAIL, INTERNSHIP_ID, new SubmitDocumentsRequest(true, true)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("internshipDetailsIncomplete");
    }

    // ── requireStudentProfile: fallback ───────────────────────────────────────

    @Test
    void requireStudentProfile_noProfile_fallbackCreatesDefault() {
        when(studentProfileRepository.findByUserId(user.getId())).thenReturn(Optional.empty());
        when(studentProfileRepository.save(any(StudentProfile.class))).thenAnswer(inv -> inv.getArgument(0));
        when(internshipRepository.findByStudentIdAndCurrentStatus(any(), any())).thenReturn(List.of());

        // overview triggers requireStudentProfile internally
        StudentInternshipOverviewResponse result = service.overview(EMAIL);

        verify(studentProfileRepository).save(any(StudentProfile.class));
        assertThat(result.mandatoryEligibilityStatus()).isEqualTo(MandatoryInternshipEligibilityStatus.NOT_ELIGIBLE);
    }
}
