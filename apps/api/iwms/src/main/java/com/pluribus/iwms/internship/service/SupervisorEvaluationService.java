package com.pluribus.iwms.internship.service;

import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.common.exception.BadRequestException;
import com.pluribus.iwms.common.exception.ForbiddenException;
import com.pluribus.iwms.common.exception.NotFoundException;
import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.InternshipDocument;
import com.pluribus.iwms.internship.domain.SupervisorEvaluation;
import com.pluribus.iwms.internship.domain.enums.EvaluationStatus;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.dto.*;
import com.pluribus.iwms.internship.repository.InternshipDocumentRepository;
import com.pluribus.iwms.internship.repository.InternshipRepository;
import com.pluribus.iwms.internship.repository.SupervisorEvaluationRepository;
import com.pluribus.iwms.student.domain.StudentProfile;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SupervisorEvaluationService {

    private final SupervisorEvaluationRepository supervisorEvaluationRepository;
    private final InternshipRepository internshipRepository;
    private final InternshipDocumentRepository internshipDocumentRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Page<SupervisorEvaluationListResponse> getEvaluationsByEmail(String email, EvaluationStatus status, Pageable pageable) {
        User supervisor = getUserByEmail(email);
        return getEvaluationsBySuperId(supervisor.getId(), status, pageable);
    }

    @Transactional(readOnly = true)
    public Page<SupervisorEvaluationListResponse> getEvaluationsBySuperId(Long supervisorId, EvaluationStatus status, Pageable pageable) {
        User supervisor = getUserById(supervisorId);
        validateSupervisorRole(supervisor);

        Page<SupervisorEvaluation> evaluations;
        if (status != null) {
            evaluations = supervisorEvaluationRepository.findBySupervisorIdAndStatus(supervisorId, status, pageable);
        } else {
            evaluations = supervisorEvaluationRepository.findBySupervisorId(supervisorId, pageable);
        }

        return evaluations.map(this::mapToListResponse);
    }

    @Transactional(readOnly = true)
    public SupervisorEvaluationDetailResponse getEvaluationDetailByEmail(Long internshipId, String email) {
        User supervisor = getUserByEmail(email);
        return getEvaluationDetail(internshipId, supervisor.getId());
    }

    @Transactional(readOnly = true)
    public SupervisorEvaluationDetailResponse getEvaluationDetail(Long internshipId, Long supervisorId) {
        User supervisor = getUserById(supervisorId);
        validateSupervisorRole(supervisor);

        Internship internship = getInternshipById(internshipId);
        validateSupervisorAccess(internship, supervisorId);

        SupervisorEvaluation evaluation = supervisorEvaluationRepository
                .findByInternshipIdAndSupervisorId(internshipId, supervisorId)
                .orElseGet(() -> createInitialEvaluation(internship, supervisor));

        return mapToDetailResponse(evaluation);
    }

    @Transactional
    public SupervisorEvaluationDetailResponse saveEvaluationDraftByEmail(Long internshipId, String email, SaveEvaluationRequest request) {
        User supervisor = getUserByEmail(email);
        return saveEvaluationDraft(internshipId, supervisor.getId(), request);
    }

    @Transactional
    public SupervisorEvaluationDetailResponse saveEvaluationDraft(Long internshipId, Long supervisorId, SaveEvaluationRequest request) {
        User supervisor = getUserById(supervisorId);
        validateSupervisorRole(supervisor);

        Internship internship = getInternshipById(internshipId);
        validateSupervisorAccess(internship, supervisorId);

        SupervisorEvaluation evaluation = supervisorEvaluationRepository
                .findByInternshipIdAndSupervisorId(internshipId, supervisorId)
                .orElseGet(() -> createInitialEvaluation(internship, supervisor));

        if (!evaluation.canBeModified()) {
            throw new BadRequestException("Cannot modify submitted evaluation");
        }

        updateEvaluationFromRequest(evaluation, request);
        evaluation.setStatus(EvaluationStatus.IN_REVIEW);
        
        // Update internship status if needed
        if (internship.getCurrentStatus() == InternshipStatus.WAITING_DOCUMENTS) {
            internship.setCurrentStatus(InternshipStatus.EVALUATION_IN_PROGRESS);
        }

        SupervisorEvaluation saved = supervisorEvaluationRepository.save(evaluation);
        log.info("Evaluation draft saved for internship {} by supervisor {}", internshipId, supervisorId);
        
        return mapToDetailResponse(saved);
    }

    @Transactional
    public SupervisorEvaluationDetailResponse signEvaluationByEmail(Long internshipId, String email, SignEvaluationRequest request) {
        User supervisor = getUserByEmail(email);
        return signEvaluation(internshipId, supervisor.getId(), request);
    }

    @Transactional
    public SupervisorEvaluationDetailResponse signEvaluation(Long internshipId, Long supervisorId, SignEvaluationRequest request) {
        if (!request.getSignatureConfirmed()) {
            throw new BadRequestException("Signature confirmation is required");
        }

        User supervisor = getUserById(supervisorId);
        validateSupervisorRole(supervisor);

        Internship internship = getInternshipById(internshipId);
        validateSupervisorAccess(internship, supervisorId);

        SupervisorEvaluation evaluation = supervisorEvaluationRepository
                .findByInternshipIdAndSupervisorId(internshipId, supervisorId)
                .orElseThrow(() -> new NotFoundException("Evaluation not found"));

        if (evaluation.getIsSigned()) {
            throw new BadRequestException("Evaluation already signed");
        }

        validateEvaluationCompleteness(evaluation);

        evaluation.setIsSigned(true);
        evaluation.setSignedBy(request.getSignedBy());
        evaluation.setSignedAt(Instant.now());

        SupervisorEvaluation saved = supervisorEvaluationRepository.save(evaluation);
        log.info("Evaluation signed for internship {} by supervisor {}", internshipId, supervisorId);
        
        return mapToDetailResponse(saved);
    }

    @Transactional
    public SupervisorEvaluationDetailResponse submitEvaluationByEmail(Long internshipId, String email) {
        User supervisor = getUserByEmail(email);
        return submitEvaluation(internshipId, supervisor.getId());
    }

    @Transactional
    public SupervisorEvaluationDetailResponse submitEvaluation(Long internshipId, Long supervisorId) {
        User supervisor = getUserById(supervisorId);
        validateSupervisorRole(supervisor);

        Internship internship = getInternshipById(internshipId);
        validateSupervisorAccess(internship, supervisorId);

        SupervisorEvaluation evaluation = supervisorEvaluationRepository
                .findByInternshipIdAndSupervisorId(internshipId, supervisorId)
                .orElseThrow(() -> new NotFoundException("Evaluation not found"));

        if (evaluation.isSubmitted()) {
            throw new BadRequestException("Evaluation already submitted");
        }

        if (!evaluation.getIsSigned()) {
            throw new BadRequestException("Evaluation must be signed before submission");
        }

        validateEvaluationCompleteness(evaluation);

        evaluation.setSubmittedAt(Instant.now());
        evaluation.setStatus(mapFinalDecisionToEvaluationStatus(evaluation.getFinalDecision()));
        
        // Update internship status based on evaluation result
        updateInternshipStatusFromEvaluation(internship, evaluation);

        SupervisorEvaluation saved = supervisorEvaluationRepository.save(evaluation);
        log.info("Evaluation submitted for internship {} by supervisor {}", internshipId, supervisorId);
        
        return mapToDetailResponse(saved);
    }

    private SupervisorEvaluation createInitialEvaluation(Internship internship, User supervisor) {
        return SupervisorEvaluation.builder()
                .internship(internship)
                .supervisor(supervisor)
                .status(EvaluationStatus.PENDING)
                .isSigned(false)
                .build();
    }

    private void updateEvaluationFromRequest(SupervisorEvaluation evaluation, SaveEvaluationRequest request) {
        evaluation.setSurveyAnswers(request.getSurveyAnswers());
        evaluation.setAttendanceRating(request.getAttendanceRating());
        evaluation.setTechnicalCompetenceRating(request.getTechnicalCompetenceRating());
        evaluation.setProfessionalBehaviorRating(request.getProfessionalBehaviorRating());
        evaluation.setCommunicationRating(request.getCommunicationRating());
        evaluation.setReportQualityRating(request.getReportQualityRating());
        evaluation.setOverallPerformanceRating(request.getOverallPerformanceRating());
        evaluation.setSupervisorComments(request.getSupervisorComments());
        evaluation.setFinalDecision(request.getFinalDecision());
    }

    private void validateEvaluationCompleteness(SupervisorEvaluation evaluation) {
        if (evaluation.getFinalDecision() == null) {
            throw new BadRequestException("Final decision is required");
        }
        
        if (evaluation.getOverallPerformanceRating() == null) {
            throw new BadRequestException("Overall performance rating is required");
        }
    }

    private EvaluationStatus mapFinalDecisionToEvaluationStatus(com.pluribus.iwms.internship.domain.enums.FinalDecision finalDecision) {
        return switch (finalDecision) {
            case APPROVE -> EvaluationStatus.APPROVED;
            case NEEDS_REVISION -> EvaluationStatus.NEEDS_REVISION;
            case REJECT -> EvaluationStatus.REJECTED;
        };
    }

    private void updateInternshipStatusFromEvaluation(Internship internship, SupervisorEvaluation evaluation) {
        switch (evaluation.getFinalDecision()) {
            case APPROVE -> internship.setCurrentStatus(InternshipStatus.APPROVED);
            case NEEDS_REVISION -> internship.setCurrentStatus(InternshipStatus.REVISION_REQUIRED);
            case REJECT -> internship.setCurrentStatus(InternshipStatus.REJECTED);
        }
    }

    private User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    private Internship getInternshipById(Long internshipId) {
        return internshipRepository.findById(internshipId)
                .orElseThrow(() -> new NotFoundException("Internship not found"));
    }

    private void validateSupervisorRole(User user) {
        boolean isSupervisor = user.getUserRoles().stream()
                .anyMatch(userRole -> "SUPERVISOR".equals(userRole.getRole().getName().name()));
        
        if (!isSupervisor) {
            throw new ForbiddenException("User is not a supervisor");
        }
    }

    private void validateSupervisorAccess(Internship internship, Long supervisorId) {
        if (internship.getAssignedSupervisor() == null || 
            !internship.getAssignedSupervisor().getId().equals(supervisorId)) {
            throw new ForbiddenException("Not authorized to evaluate this internship");
        }
    }

    private SupervisorEvaluationListResponse mapToListResponse(SupervisorEvaluation evaluation) {
        Internship internship = evaluation.getInternship();
        StudentProfile student = internship.getStudent();
        
        return SupervisorEvaluationListResponse.builder()
                .evaluationId(evaluation.getId())
                .internshipId(internship.getId())
                .studentName(student.getUser().getFirstName() + " " + student.getUser().getLastName())
                .studentNumber(student.getStudentNumber())
                .studentEmail(student.getUser().getEmail())
                .internshipTitle(internship.getTitle())
                .companyName("Company Name") // TODO: Add company info when available
                .internshipStartDate(internship.getStartDate())
                .internshipEndDate(internship.getEndDate())
                .internshipStatus(internship.getCurrentStatus())
                .evaluationStatus(evaluation.getStatus())
                .submissionDate(evaluation.getSubmittedAt())
                .lastUpdated(evaluation.getUpdatedAt())
                .isSubmitted(evaluation.isSubmitted())
                .isSigned(evaluation.getIsSigned())
                .build();
    }

    private SupervisorEvaluationDetailResponse mapToDetailResponse(SupervisorEvaluation evaluation) {
        Internship internship = evaluation.getInternship();
        StudentProfile student = internship.getStudent();
        List<InternshipDocument> documents = internshipDocumentRepository.findByInternshipId(internship.getId());
        
        return SupervisorEvaluationDetailResponse.builder()
                .evaluationId(evaluation.getId())
                .status(evaluation.getStatus())
                .surveyAnswers(evaluation.getSurveyAnswers())
                .attendanceRating(evaluation.getAttendanceRating())
                .technicalCompetenceRating(evaluation.getTechnicalCompetenceRating())
                .professionalBehaviorRating(evaluation.getProfessionalBehaviorRating())
                .communicationRating(evaluation.getCommunicationRating())
                .reportQualityRating(evaluation.getReportQualityRating())
                .overallPerformanceRating(evaluation.getOverallPerformanceRating())
                .supervisorComments(evaluation.getSupervisorComments())
                .finalDecision(evaluation.getFinalDecision())
                .isSigned(evaluation.getIsSigned())
                .signedBy(evaluation.getSignedBy())
                .signedAt(evaluation.getSignedAt())
                .submittedAt(evaluation.getSubmittedAt())
                .createdAt(evaluation.getCreatedAt())
                .updatedAt(evaluation.getUpdatedAt())
                .internship(mapToInternshipInfo(internship))
                .student(mapToStudentInfo(student))
                .reports(mapToReportInfoList(documents))
                .build();
    }

    private SupervisorEvaluationDetailResponse.InternshipInfo mapToInternshipInfo(Internship internship) {
        return SupervisorEvaluationDetailResponse.InternshipInfo.builder()
                .id(internship.getId())
                .title(internship.getTitle())
                .companyName("Company Name") // TODO: Add company info when available
                .startDate(internship.getStartDate())
                .endDate(internship.getEndDate())
                .workingDays(internship.getWorkingDays())
                .internshipType(internship.getInternshipType().name())
                .courseCode(internship.getCourseCode() != null ? internship.getCourseCode().name() : null)
                .build();
    }

    private SupervisorEvaluationDetailResponse.StudentInfo mapToStudentInfo(StudentProfile student) {
        User user = student.getUser();
        return SupervisorEvaluationDetailResponse.StudentInfo.builder()
                .id(student.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .studentNumber(student.getStudentNumber())
                .department(student.getDepartment())
                .classYear(student.getClassYear())
                .build();
    }

    private List<SupervisorEvaluationDetailResponse.InternshipReportInfo> mapToReportInfoList(List<InternshipDocument> documents) {
        return documents.stream()
                .map(doc -> SupervisorEvaluationDetailResponse.InternshipReportInfo.builder()
                        .id(doc.getId())
                        .originalFilename(doc.getOriginalFilename())
                        .documentType(doc.getDocumentType().name())
                        .fileSizeBytes(doc.getFileSizeBytes())
                        .uploadedAt(doc.getUploadedAt())
                        .downloadUrl("/api/supervisor/evaluations/" + doc.getInternship().getId() + "/reports/" + doc.getId())
                        .build())
                .toList();
    }
}