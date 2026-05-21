package com.pluribus.iwms.internship.service;

import com.pluribus.iwms.auth.domain.SupervisorAccessCode;
import com.pluribus.iwms.auth.repository.SupervisorAccessCodeRepository;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.coordinator.domain.InternshipPeriod;
import com.pluribus.iwms.coordinator.repository.InternshipPeriodRepository;
import com.pluribus.iwms.internship.domain.*;
import com.pluribus.iwms.internship.domain.enums.*;
import com.pluribus.iwms.internship.dto.*;
import com.pluribus.iwms.internship.repository.InternshipDocumentRepository;
import com.pluribus.iwms.internship.repository.InternshipRepository;
import com.pluribus.iwms.rules.domain.RuleViolation;
import com.pluribus.iwms.rules.dto.RuleEvaluationSummaryDTO;
import com.pluribus.iwms.rules.engine.RuleContext;
import com.pluribus.iwms.rules.engine.RuleContextFactory;
import com.pluribus.iwms.rules.engine.RuleEvaluationSummary;
import com.pluribus.iwms.rules.engine.RuleEngineService;
import com.pluribus.iwms.rules.engine.RulePhase;
import com.pluribus.iwms.rules.engine.RuleResultStatus;
import com.pluribus.iwms.rules.repository.RuleViolationRepository;
import com.pluribus.iwms.rules.service.RuleConfigService;
import com.pluribus.iwms.student.domain.StudentProfile;
import com.pluribus.iwms.student.repository.StudentProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentInternshipApplicationService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final InternshipRepository internshipRepository;
    private final InternshipDocumentRepository internshipDocumentRepository;
    private final RuleEngineService ruleEngineService;
    private final RuleContextFactory ruleContextFactory;
    private final RuleViolationRepository ruleViolationRepository;
    private final SupervisorAccessCodeRepository supervisorAccessCodeRepository;
    private final InternshipPeriodRepository internshipPeriodRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock = Clock.systemUTC();

    @Value("${app.upload-dir:./uploads}")
    private String uploadDir;

    @Value("${app.documents-deadline-days-after-end:30}")
    private int documentsDeadlineDaysAfterEnd;

    @Value("${app.documents-deadline-enforced:false}")
    private boolean documentsDeadlineEnforced;

    @Transactional
    public StudentInternshipOverviewResponse overview(String email) {
        StudentProfile profile = requireStudentProfile(email);

        Set<CourseCode> completedCourses = internshipRepository
                .findByStudentIdAndCurrentStatus(profile.getId(), InternshipStatus.COMPLETED)
                .stream()
                .map(Internship::getCourseCode)
                .filter(c -> c != null)
                .collect(Collectors.toSet());

        return StudentInternshipOverviewResponse.builder()
                .mandatoryEligibilityStatus(profile.getMandatoryInternshipEligibilityStatus())
                .completedCourses(completedCourses)
                .build();
    }

    @Transactional
    public InternshipDraftResponse createOrGetDraft(String email, CourseCode courseCode) {
        StudentProfile profile = requireStudentProfile(email);

        if (profile.getMandatoryInternshipEligibilityStatus() != MandatoryInternshipEligibilityStatus.ELIGIBLE) {
            throw new IllegalStateException("notEligible");
        }

        boolean alreadyCompleted = internshipRepository
                .findByStudentIdAndCurrentStatus(profile.getId(), InternshipStatus.COMPLETED)
                .stream()
                .anyMatch(i -> courseCode.equals(i.getCourseCode()));
        if (alreadyCompleted) {
            throw new IllegalStateException("courseAlreadyCompleted");
        }

        Internship internship = internshipRepository
                .findFirstByStudentIdAndCourseCodeOrderByUpdatedAtDesc(profile.getId(), courseCode)
                .orElseGet(() -> internshipRepository.save(Internship.builder()
                        .student(profile)
                        .internshipType(InternshipType.MANDATORY)
                        .courseCode(courseCode)
                        .currentStatus(InternshipStatus.DRAFT)
                        .build()));

        return InternshipDraftResponse.builder()
                .internshipId(internship.getId())
                .courseCode(internship.getCourseCode())
                .status(internship.getCurrentStatus())
                .build();
    }

    @Transactional
    public InternshipDetailsResponse details(String email, Long internshipId) {
        StudentProfile profile = requireStudentProfile(email);
        Internship internship = requireOwnedInternship(profile.getId(), internshipId);

        var reportDoc = internshipDocumentRepository.findByInternshipIdAndDocumentType(internshipId, InternshipDocumentType.REPORT);
        var resultDoc = internshipDocumentRepository.findByInternshipIdAndDocumentType(internshipId, InternshipDocumentType.RESULT);
        boolean reportUploaded = reportDoc.isPresent();
        boolean resultUploaded = resultDoc.isPresent();

        return InternshipDetailsResponse.builder()
                .internshipId(internship.getId())
                .courseCode(internship.getCourseCode())
                .status(internship.getCurrentStatus())
                .title(internship.getTitle())
                .startDate(internship.getStartDate())
                .endDate(internship.getEndDate())
                .workingDays(internship.getWorkingDays())
                .supervisorEmail(internship.getSupervisorEmail())
                .supervisorName(internship.getSupervisorName())
                .companyName(internship.getCompanyName())
                .reportUploaded(reportUploaded)
                .reportFileName(reportDoc.map(InternshipDocument::getOriginalFilename).orElse(null))
                .resultUploaded(resultUploaded)
                .resultFileName(resultDoc.map(InternshipDocument::getOriginalFilename).orElse(null))
                .deadlinePassed(isDeadlinePassed(internship))
                .ruleEvaluationSummary(null)
                .build();
    }

    @Transactional
    public InternshipDetailsResponse updateDetails(String email, Long internshipId, UpdateInternshipDetailsRequest req) {
        StudentProfile profile = requireStudentProfile(email);
        Internship internship = requireOwnedInternship(profile.getId(), internshipId);
        if (req.workingDays() < 20) {
            throw new IllegalArgumentException("workingDaysMin20");
        }
        if (req.startDate().isAfter(req.endDate())) {
            throw new IllegalArgumentException("invalidDateRange");
        }

        internship.setTitle(req.title());
        internship.setStartDate(req.startDate());
        internship.setEndDate(req.endDate());
        internship.setWorkingDays(req.workingDays());
        internship.setSupervisorEmail(req.supervisorEmail());
        internship.setSupervisorName(req.supervisorName());
        internship.setCompanyName(req.companyName());
        internshipRepository.save(internship);

        return details(email, internshipId);
    }

    @Transactional
    public InternshipDetailsResponse uploadDocument(String email, Long internshipId, InternshipDocumentType type, MultipartFile file) {
        StudentProfile profile = requireStudentProfile(email);
        Internship internship = requireOwnedInternship(profile.getId(), internshipId);

        if (isDeadlinePassed(internship)) {
            throw new IllegalStateException("deadlinePassed");
        }

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("fileMissing");
        }

        if (!MediaType.APPLICATION_PDF_VALUE.equalsIgnoreCase(file.getContentType())) {
            throw new IllegalArgumentException("invalidFileFormat");
        }

        // 20MB hard limit (server-side safety)
        if (file.getSize() > 20L * 1024L * 1024L) {
            throw new IllegalArgumentException("fileTooLarge");
        }

        String safeName = UUID.randomUUID() + ".pdf";
        Path baseDir = Path.of(uploadDir, "internship-documents", String.valueOf(internshipId));
        Path target = baseDir.resolve(type.name().toLowerCase() + "-" + safeName);

        try {
            Files.createDirectories(baseDir);
            file.transferTo(target);
        } catch (IOException e) {
            throw new RuntimeException("uploadFailed", e);
        }

        InternshipDocument doc = internshipDocumentRepository
                .findByInternshipIdAndDocumentType(internshipId, type)
                .orElseGet(() -> InternshipDocument.builder()
                        .internship(internship)
                        .documentType(type)
                        .build());

        doc.setOriginalFilename(file.getOriginalFilename() != null ? file.getOriginalFilename() : type.name() + ".pdf");
        doc.setContentType(file.getContentType() != null ? file.getContentType() : MediaType.APPLICATION_PDF_VALUE);
        doc.setFileSizeBytes(file.getSize());
        doc.setStoragePath(target.toString());
        internshipDocumentRepository.save(doc);

        return details(email, internshipId);
    }

    @Transactional(readOnly = true)
    public ResponseEntity<Resource> downloadDocument(String email, Long internshipId, InternshipDocumentType type) {
        StudentProfile profile = requireStudentProfile(email);
        requireOwnedInternship(profile.getId(), internshipId);

        InternshipDocument doc = internshipDocumentRepository
                .findByInternshipIdAndDocumentType(internshipId, type)
                .orElseThrow(() -> new IllegalStateException("documentNotFound"));

        Path filePath = Path.of(doc.getStoragePath());
        Resource resource;
        try {
            resource = new UrlResource(filePath.toUri());
        } catch (MalformedURLException e) {
            throw new RuntimeException("fileReadFailed", e);
        }

        if (!resource.exists() || !resource.isReadable()) {
            throw new IllegalStateException("fileNotReadable");
        }

        String filename = doc.getOriginalFilename();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline().filename(filename).build().toString())
                .body(resource);
    }

    @Transactional
    public InternshipDetailsResponse deleteDocument(String email, Long internshipId, InternshipDocumentType type) {
        StudentProfile profile = requireStudentProfile(email);
        requireOwnedInternship(profile.getId(), internshipId);

        InternshipDocument doc = internshipDocumentRepository
                .findByInternshipIdAndDocumentType(internshipId, type)
                .orElseThrow(() -> new IllegalStateException("documentNotFound"));

        // Delete the physical file silently (ignore if already missing)
        try {
            Files.deleteIfExists(Path.of(doc.getStoragePath()));
        } catch (IOException ignored) {}

        internshipDocumentRepository.delete(doc);

        return details(email, internshipId);
    }

    @Transactional
    public InternshipDetailsResponse submitDocuments(String email, Long internshipId, SubmitDocumentsRequest req) {
        StudentProfile profile = requireStudentProfile(email);
        Internship internship = requireOwnedInternship(profile.getId(), internshipId);

        if (internship.getTitle() == null || internship.getTitle().isBlank()
                || internship.getStartDate() == null
                || internship.getEndDate() == null
                || internship.getWorkingDays() == null) {
            throw new IllegalStateException("internshipDetailsIncomplete");
        }

        // Build context and run APPLICATION phase rules
        RuleContext context = ruleContextFactory.buildForSubmission(internship);
        RuleEvaluationSummary summary = ruleEngineService.evaluate(context, RulePhase.APPLICATION);

        // Persist results (clear old ones first for idempotence)
        ruleViolationRepository.deleteByInternshipIdAndPhase(internshipId, RulePhase.APPLICATION.name());
        List<RuleViolation> violations = summary.results().stream()
                .filter(r -> r.status() == RuleResultStatus.FAILED || r.status() == RuleResultStatus.ERROR)
                .map(r -> RuleViolation.builder()
                        .internshipId(internshipId)
                        .ruleCode(r.ruleCode())
                        .ruleName(r.ruleName())
                        .phase(r.phase().name())
                        .status(r.status().name())
                        .severity(r.severity().name())
                        .message(r.message())
                        .detectedAt(Instant.now())
                        .build())
                .toList();
        ruleViolationRepository.saveAll(violations);

        RuleEvaluationSummaryDTO summaryDTO = RuleConfigService.toSummaryDTO(summary);

        if (summary.hasBlockingFailure()) {
            internship.setCurrentStatus(InternshipStatus.RULE_CHECK_FAILED);
            internshipRepository.save(internship);

            // Return structured error with summary — frontend shows per-rule messages
            var doc_report = internshipDocumentRepository.findByInternshipIdAndDocumentType(internshipId, InternshipDocumentType.REPORT);
            var doc_result = internshipDocumentRepository.findByInternshipIdAndDocumentType(internshipId, InternshipDocumentType.RESULT);
            return InternshipDetailsResponse.builder()
                    .internshipId(internship.getId())
                    .courseCode(internship.getCourseCode())
                    .status(internship.getCurrentStatus())
                    .title(internship.getTitle())
                    .startDate(internship.getStartDate())
                    .endDate(internship.getEndDate())
                    .workingDays(internship.getWorkingDays())
                    .supervisorEmail(internship.getSupervisorEmail())
                    .supervisorName(internship.getSupervisorName())
                    .companyName(internship.getCompanyName())
                    .reportUploaded(doc_report.isPresent())
                    .reportFileName(doc_report.map(InternshipDocument::getOriginalFilename).orElse(null))
                    .resultUploaded(doc_result.isPresent())
                    .resultFileName(doc_result.map(InternshipDocument::getOriginalFilename).orElse(null))
                    .deadlinePassed(isDeadlinePassed(internship))
                    .ruleEvaluationSummary(summaryDTO)
                    .build();
        }

        // All rules passed (or warnings only) — advance to supervisor's queue.
        // Workflow: WAITING_COMPANY_CONFIRMATION → (supervisor signs evaluation) →
        // UNDER_REVIEW → (coordinator approves) → COMPLETED.
        internship.setCurrentStatus(InternshipStatus.WAITING_COMPANY_CONFIRMATION);

        // Bind the internship to the active period whose submission window
        // covers today. We do not overwrite an existing assignment so a
        // re-submission preserves the original period the student applied in.
        assignActivePeriodIfMissing(internship);

        internshipRepository.save(internship);

        ensureSupervisorAccessCode(internship);

        var baseResponse = details(email, internshipId);
        // Return with summary attached
        return InternshipDetailsResponse.builder()
                .internshipId(baseResponse.internshipId())
                .courseCode(baseResponse.courseCode())
                .status(baseResponse.status())
                .title(baseResponse.title())
                .startDate(baseResponse.startDate())
                .endDate(baseResponse.endDate())
                .workingDays(baseResponse.workingDays())
                .supervisorEmail(baseResponse.supervisorEmail())
                .supervisorName(baseResponse.supervisorName())
                .companyName(baseResponse.companyName())
                .reportUploaded(baseResponse.reportUploaded())
                .reportFileName(baseResponse.reportFileName())
                .resultUploaded(baseResponse.resultUploaded())
                .resultFileName(baseResponse.resultFileName())
                .deadlinePassed(baseResponse.deadlinePassed())
                .ruleEvaluationSummary(summaryDTO)
                .build();
    }

    /**
     * Resolves the currently-active {@link InternshipPeriod} whose submission
     * window covers today and links the internship to it. No-op if the
     * internship already has a period assigned, or if no active period covers
     * today's date (e.g. coordinator hasn't opened a period yet — the
     * internship is still submitted; statistics simply won't bucket it by
     * period). Uses the same clock the rest of the service uses for deadlines.
     */
    private void assignActivePeriodIfMissing(Internship internship) {
        if (internship.getInternshipPeriod() != null) {
            return;
        }
        LocalDate today = LocalDate.now(clock);
        internshipPeriodRepository.findActivePeriodCoveringDate(today)
                .ifPresent(period -> internship.setInternshipPeriod(period.getId()));
    }

    /**
     * Ensures a {@link SupervisorAccessCode} row exists for the internship's
     * supervisor email so the supervisor can request an OTP and log in.
     *
     * The row is intentionally created as a placeholder: token and verification
     * code hashes are set to unguessable random values and {@code expiresAt}
     * is set to "now" (immediately expired). {@link com.pluribus.iwms.auth.service.SupervisorAuthService#handleCodeRequest}
     * overwrites these with a real OTP and a 1-hour expiry the first time the
     * supervisor requests a code.
     *
     * If a row already exists for this supervisor email (e.g. the same
     * supervisor was nominated for a previous internship) we leave it
     * untouched and rely on the existing single-row-per-email contract that
     * {@code findBySupervisorEmail} expects.
     */
    private void ensureSupervisorAccessCode(Internship internship) {
        String supervisorEmail = internship.getSupervisorEmail();
        if (supervisorEmail == null || supervisorEmail.isBlank()) {
            return;
        }
        if (supervisorAccessCodeRepository.findBySupervisorEmail(supervisorEmail).isPresent()) {
            return;
        }

        Instant now = Instant.now();
        String placeholderToken = UUID.randomUUID().toString().replace("-", "");
        String placeholderCodeHash = passwordEncoder.encode(UUID.randomUUID().toString());

        SupervisorAccessCode accessCode = SupervisorAccessCode.builder()
                .tokenHash(placeholderToken)
                .verificationCodeHash(placeholderCodeHash)
                .supervisorEmail(supervisorEmail)
                .internshipId(internship.getId())
                .expiresAt(now)
                .used(false)
                .build();

        supervisorAccessCodeRepository.save(accessCode);
    }

    private boolean isDeadlinePassed(Internship internship) {
        if (!documentsDeadlineEnforced) {
            return false;
        }
        LocalDate end = internship.getEndDate();
        if (end == null) return false;
        LocalDate deadline = end.plusDays(Math.max(0, documentsDeadlineDaysAfterEnd));
        LocalDate today = LocalDate.now(clock);
        return today.isAfter(deadline);
    }

    private StudentProfile requireStudentProfile(String email) {
        var user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalStateException("userNotFound"));
        var profile = studentProfileRepository.findByUserId(user.getId()).orElseGet(() -> {
            // Safe fallback: if a historical user has no profile row yet, create a default
            // NOT_ELIGIBLE profile so endpoints never crash with 500.
            // Keep the fallback student number short to satisfy VARCHAR(20).
            String generatedStudentNo = "S" + Long.toString(user.getId(), 36).toUpperCase();
            StudentProfile createdProfile = StudentProfile.builder()
                    .user(user)
                    .studentNumber(generatedStudentNo)
                    .department("Computer Science")
                    .classYear(1)
                    .programType("BSc")
                    .mandatoryInternshipEligibilityStatus(MandatoryInternshipEligibilityStatus.NOT_ELIGIBLE)
                    .build();

            return studentProfileRepository.save(createdProfile);
        });

        // Dev seed guarantee requested by product flow.
        if ("student1@cs.edu".equalsIgnoreCase(user.getEmail())
                && profile.getMandatoryInternshipEligibilityStatus() != MandatoryInternshipEligibilityStatus.ELIGIBLE) {
            profile.setMandatoryInternshipEligibilityStatus(MandatoryInternshipEligibilityStatus.ELIGIBLE);
            profile = studentProfileRepository.save(profile);
        }

        return profile;
    }

    private Internship requireOwnedInternship(Long studentProfileId, Long internshipId) {
        Internship internship = internshipRepository.findById(internshipId).orElseThrow(() -> new IllegalStateException("internshipNotFound"));
        if (!internship.getStudent().getId().equals(studentProfileId)) {
            throw new IllegalStateException("forbidden");
        }
        return internship;
    }
}

