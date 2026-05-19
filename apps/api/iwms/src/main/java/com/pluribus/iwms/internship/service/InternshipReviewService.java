package com.pluribus.iwms.internship.service;

import com.pluribus.iwms.auth.domain.SupervisorAccessCode;
import com.pluribus.iwms.auth.repository.SupervisorAccessCodeRepository;
import com.pluribus.iwms.auth.service.EmailService;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.auth.domain.Role;
import com.pluribus.iwms.auth.domain.RoleName;
import com.pluribus.iwms.auth.domain.UserRole;
import com.pluribus.iwms.auth.domain.AccountStatus;
import com.pluribus.iwms.auth.repository.RoleRepository;
import com.pluribus.iwms.auth.repository.UserRoleRepository;
import com.pluribus.iwms.supervisor.domain.SupervisorProfile;
import com.pluribus.iwms.supervisor.repository.SupervisorProfileRepository;
import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.InternshipDocument;
import com.pluribus.iwms.internship.domain.InternshipReview;
import com.pluribus.iwms.internship.domain.enums.InternshipDocumentType;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.domain.enums.ReviewDecision;
import com.pluribus.iwms.internship.dto.ApplicationDetailResponse;
import com.pluribus.iwms.internship.dto.ApplicationSummaryResponse;
import com.pluribus.iwms.internship.dto.ReviewDecisionRequest;
import com.pluribus.iwms.internship.repository.InternshipDocumentRepository;
import com.pluribus.iwms.internship.repository.InternshipRepository;
import com.pluribus.iwms.internship.repository.InternshipReviewRepository;
import com.pluribus.iwms.notification.domain.StudentNotification;
import com.pluribus.iwms.notification.repository.StudentNotificationRepository;
import com.pluribus.iwms.student.domain.StudentProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InternshipReviewService {

    private final InternshipRepository internshipRepository;
    private final InternshipDocumentRepository internshipDocumentRepository;
    private final InternshipReviewRepository internshipReviewRepository;
    private final UserRepository userRepository;
    private final StudentNotificationRepository studentNotificationRepository;
    private final SupervisorAccessCodeRepository supervisorAccessCodeRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final SupervisorProfileRepository supervisorProfileRepository;

    @Transactional(readOnly = true)
    public List<ApplicationSummaryResponse> listApplications() {
        return internshipRepository
                .findByCurrentStatusIn(List.of(InternshipStatus.UNDER_REVIEW))
                .stream()
                .map(this::toSummary)
                .toList();
    }

    private static final List<InternshipStatus> REVIEWABLE_STATUSES = List.of(
            InternshipStatus.SUBMITTED,
            InternshipStatus.RULE_CHECK_FAILED,
            InternshipStatus.WAITING_COMPANY_CONFIRMATION,
            InternshipStatus.WAITING_DOCUMENTS,
            InternshipStatus.UNDER_REVIEW,
            InternshipStatus.REVISION_REQUIRED,
            InternshipStatus.APPROVED,
            InternshipStatus.REJECTED,
            InternshipStatus.INVALIDATED,
            InternshipStatus.COMPLETED
    );

    @Transactional(readOnly = true)
    public Page<ApplicationSummaryResponse> listApplicationsPaged(
            List<InternshipStatus> statuses,
            String search,
            Pageable pageable) {
        List<InternshipStatus> effective = (statuses == null || statuses.isEmpty())
                ? REVIEWABLE_STATUSES
                : statuses;
        String searchClean = (search == null) ? "" : search.trim();
        return internshipRepository
                .findReviewableByStatusesAndSearch(effective, searchClean, pageable)
                .map(this::toSummary);
    }

    @Transactional(readOnly = true)
    public ApplicationDetailResponse getDetail(Long internshipId) {
        Internship internship = requireInternship(internshipId);
        return toDetail(internship);
    }

    @Transactional
    public ApplicationDetailResponse submitReview(Long internshipId, ReviewDecisionRequest req, String reviewerEmail) {
        Internship internship = requireInternship(internshipId);

        if (internship.getCurrentStatus() != InternshipStatus.UNDER_REVIEW) {
            throw new IllegalStateException("invalidStateTransition");
        }

        User reviewer = userRepository.findByEmail(reviewerEmail)
                .orElseThrow(() -> new IllegalStateException("reviewerNotFound"));

        InternshipStatus newStatus = switch (req.getDecision()) {
            case APPROVED -> InternshipStatus.APPROVED;
            case REJECTED -> InternshipStatus.REJECTED;
            case REVISION_REQUIRED -> InternshipStatus.REVISION_REQUIRED;
        };
        internship.setCurrentStatus(newStatus);
        internshipRepository.save(internship);

        if (newStatus == InternshipStatus.APPROVED) {
            createSupervisorAccessCode(internship);
        }

        InternshipReview review = InternshipReview.builder()
                .internship(internship)
                .reviewerUserId(reviewer.getId())
                .reviewerEmail(reviewerEmail)
                .decision(req.getDecision())
                .message(req.getMessage())
                .reviewedAt(Instant.now())
                .build();
        internshipReviewRepository.save(review);

        sendStudentNotification(internship, reviewer, req.getDecision(), req.getMessage());

        return toDetail(internship);
    }

    private void createSupervisorAccessCode(Internship internship) {
        String supervisorEmail = internship.getSupervisorEmail();
        if (supervisorEmail == null || supervisorEmail.isBlank()) {
            return;
        }



        // Clean up any existing code for the same email to prevent NonUniqueResultException
        supervisorAccessCodeRepository.findBySupervisorEmail(supervisorEmail)
                .ifPresent(existing -> supervisorAccessCodeRepository.delete(existing));

        // Generate 6-digit OTP
        String rawCode = String.format("%06d", new java.security.SecureRandom().nextInt(1000000));
        String codeHash = passwordEncoder.encode(rawCode);

        // Generate a random UUID as token and SHA-256 hash it
        String rawToken = UUID.randomUUID().toString();
        String tokenHash;
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            tokenHash = hexString.toString();
        } catch (Exception e) {
            tokenHash = rawToken; // Fallback
        }

        SupervisorAccessCode accessCode = SupervisorAccessCode.builder()
                .tokenHash(tokenHash)
                .verificationCodeHash(codeHash)
                .supervisorEmail(supervisorEmail)
                .internshipId(internship.getId())
                .expiresAt(Instant.now().plus(1, java.time.temporal.ChronoUnit.HOURS))
                .accessExpiresAt(Instant.now().plus(90, java.time.temporal.ChronoUnit.DAYS))
                .used(false)
                .build();

        supervisorAccessCodeRepository.save(accessCode);

        // Print debug OTP in console
        System.out.println("DEBUG - Supervisor OTP for " + supervisorEmail + " is: " + rawCode);

        // Send email
        emailService.sendSupervisorAccessEmail(supervisorEmail, rawCode);
    }

    @Transactional(readOnly = true)
    public ResponseEntity<Resource> downloadDocument(Long internshipId, InternshipDocumentType type) {
        requireInternship(internshipId);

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

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline().filename(doc.getOriginalFilename()).build().toString())
                .body(resource);
    }

    private void sendStudentNotification(Internship internship, User reviewer, ReviewDecision decision, String message) {
        User student = internship.getStudent().getUser();

        String course = internship.getCourseCode() != null ? internship.getCourseCode().name() : "Internship";
        String title = switch (decision) {
            case APPROVED -> course + " application approved";
            case REJECTED -> course + " application rejected";
            case REVISION_REQUIRED -> course + " application requires revision";
        };
        String body = (message != null && !message.isBlank())
                ? message
                : title + ".";

        StudentNotification notification = StudentNotification.builder()
                .recipientUser(student)
                .createdBy(reviewer)
                .dispatchGroupId(UUID.randomUUID().toString())
                .title(title)
                .message(body)
                .build();
        studentNotificationRepository.save(notification);
    }

    private ApplicationSummaryResponse toSummary(Internship internship) {
        StudentProfile student = internship.getStudent();
        User user = student.getUser();
        return ApplicationSummaryResponse.builder()
                .internshipId(internship.getId())
                .studentName(user.getFirstName() + " " + user.getLastName())
                .studentNumber(student.getStudentNumber())
                .studentEmail(user.getEmail())
                .studentUserId(user.getId())
                .courseCode(internship.getCourseCode() != null ? internship.getCourseCode().name() : null)
                .status(internship.getCurrentStatus())
                .title(internship.getTitle())
                .submittedAt(internship.getUpdatedAt())
                .build();
    }

    private ApplicationDetailResponse toDetail(Internship internship) {
        StudentProfile student = internship.getStudent();
        User user = student.getUser();

        var reportDoc = internshipDocumentRepository.findByInternshipIdAndDocumentType(
                internship.getId(), InternshipDocumentType.REPORT);
        var resultDoc = internshipDocumentRepository.findByInternshipIdAndDocumentType(
                internship.getId(), InternshipDocumentType.RESULT);

        var latestReview = internshipReviewRepository
                .findTopByInternshipIdOrderByReviewedAtDesc(internship.getId());

        return ApplicationDetailResponse.builder()
                .internshipId(internship.getId())
                .studentName(user.getFirstName() + " " + user.getLastName())
                .studentNumber(student.getStudentNumber())
                .studentEmail(user.getEmail())
                .studentUserId(user.getId())
                .courseCode(internship.getCourseCode())
                .status(internship.getCurrentStatus())
                .title(internship.getTitle())
                .startDate(internship.getStartDate())
                .endDate(internship.getEndDate())
                .workingDays(internship.getWorkingDays())
                .supervisorEmail(internship.getSupervisorEmail())
                .supervisorName(internship.getSupervisorName())
                .companyName(internship.getCompanyName())
                .reportUploaded(reportDoc.isPresent())
                .reportFileName(reportDoc.map(InternshipDocument::getOriginalFilename).orElse(null))
                .resultUploaded(resultDoc.isPresent())
                .resultFileName(resultDoc.map(InternshipDocument::getOriginalFilename).orElse(null))
                .submittedAt(internship.getUpdatedAt())
                .reviewerEmail(latestReview.map(InternshipReview::getReviewerEmail).orElse(null))
                .reviewDecision(latestReview.map(InternshipReview::getDecision).orElse(null))
                .reviewMessage(latestReview.map(InternshipReview::getMessage).orElse(null))
                .reviewedAt(latestReview.map(InternshipReview::getReviewedAt).orElse(null))
                .build();
    }

    private Internship requireInternship(Long internshipId) {
        return internshipRepository.findById(internshipId)
                .orElseThrow(() -> new IllegalStateException("internshipNotFound"));
    }
}
