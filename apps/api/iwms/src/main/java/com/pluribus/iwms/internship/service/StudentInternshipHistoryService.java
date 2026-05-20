package com.pluribus.iwms.internship.service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.InternshipDocument;
import com.pluribus.iwms.internship.domain.InternshipReview;
import com.pluribus.iwms.internship.domain.enums.InternshipDocumentType;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.dto.InternshipHistoryDetailResponse;
import com.pluribus.iwms.internship.dto.InternshipHistoryItemResponse;
import com.pluribus.iwms.internship.repository.InternshipDocumentRepository;
import com.pluribus.iwms.internship.repository.InternshipRepository;
import com.pluribus.iwms.internship.repository.InternshipReviewRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudentInternshipHistoryService {

    /**
     * Status set that the history view exposes: terminal / archived outcomes only.
     * Active workflow statuses (DRAFT, SUBMITTED, UNDER_REVIEW, etc.) are intentionally excluded.
     */
    private static final List<InternshipStatus> HISTORY_STATUSES = List.of(
            InternshipStatus.APPROVED,
            InternshipStatus.REJECTED,
            InternshipStatus.COMPLETED,
            InternshipStatus.INVALIDATED
    );

    private final InternshipRepository internshipRepository;
    private final InternshipReviewRepository internshipReviewRepository;
    private final InternshipDocumentRepository internshipDocumentRepository;

    @Transactional(readOnly = true)
    public List<InternshipHistoryItemResponse> getHistory(String studentEmail) {
        return internshipRepository
                .findByStudentUserEmailAndCurrentStatusIn(studentEmail, HISTORY_STATUSES)
                .stream()
                .sorted(Comparator.comparing(Internship::getUpdatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(this::toHistoryItem)
                .toList();
    }

    @Transactional(readOnly = true)
    public InternshipHistoryDetailResponse getHistoryDetail(String studentEmail, Long internshipId) {
        Internship internship = internshipRepository.findById(internshipId)
                .orElseThrow(() -> new IllegalStateException("internshipNotFound"));

        if (internship.getStudent() == null
                || internship.getStudent().getUser() == null
                || !studentEmail.equalsIgnoreCase(internship.getStudent().getUser().getEmail())) {
            throw new IllegalStateException("forbidden");
        }

        if (!HISTORY_STATUSES.contains(internship.getCurrentStatus())) {
            throw new IllegalStateException("notInHistory");
        }

        return toHistoryDetail(internship);
    }

    private InternshipHistoryItemResponse toHistoryItem(Internship internship) {
        Optional<InternshipReview> latestReview = internshipReviewRepository
                .findTopByInternshipIdOrderByReviewedAtDesc(internship.getId());

        return InternshipHistoryItemResponse.builder()
                .internshipId(internship.getId())
                .academicPeriodId(internship.getInternshipPeriod())
                .courseCode(internship.getCourseCode())
                .title(internship.getTitle())
                .startDate(internship.getStartDate())
                .endDate(internship.getEndDate())
                .workingDays(internship.getWorkingDays())
                .status(internship.getCurrentStatus())
                .reviewDecision(latestReview.map(InternshipReview::getDecision).orElse(null))
                .reviewMessage(latestReview.map(InternshipReview::getMessage).orElse(null))
                .reviewerEmail(latestReview.map(InternshipReview::getReviewerEmail).orElse(null))
                .reviewedAt(latestReview.map(InternshipReview::getReviewedAt).orElse(null))
                .submittedAt(internship.getUpdatedAt())
                .build();
    }

    private InternshipHistoryDetailResponse toHistoryDetail(Internship internship) {
        Optional<InternshipReview> latestReview = internshipReviewRepository
                .findTopByInternshipIdOrderByReviewedAtDesc(internship.getId());

        Optional<InternshipDocument> reportDoc = internshipDocumentRepository
                .findByInternshipIdAndDocumentType(internship.getId(), InternshipDocumentType.REPORT);
        Optional<InternshipDocument> resultDoc = internshipDocumentRepository
                .findByInternshipIdAndDocumentType(internship.getId(), InternshipDocumentType.RESULT);

        return InternshipHistoryDetailResponse.builder()
                .internshipId(internship.getId())
                .academicPeriodId(internship.getInternshipPeriod())
                .courseCode(internship.getCourseCode())
                .title(internship.getTitle())
                .startDate(internship.getStartDate())
                .endDate(internship.getEndDate())
                .workingDays(internship.getWorkingDays())
                .status(internship.getCurrentStatus())
                .companyName(internship.getCompanyName())
                .supervisorName(internship.getSupervisorName())
                .supervisorEmail(internship.getSupervisorEmail())
                .reportUploaded(reportDoc.isPresent())
                .reportFileName(reportDoc.map(InternshipDocument::getOriginalFilename).orElse(null))
                .resultUploaded(resultDoc.isPresent())
                .resultFileName(resultDoc.map(InternshipDocument::getOriginalFilename).orElse(null))
                .submittedAt(internship.getUpdatedAt())
                .reviewDecision(latestReview.map(InternshipReview::getDecision).orElse(null))
                .reviewMessage(latestReview.map(InternshipReview::getMessage).orElse(null))
                .reviewerEmail(latestReview.map(InternshipReview::getReviewerEmail).orElse(null))
                .reviewedAt(latestReview.map(InternshipReview::getReviewedAt).orElse(null))
                .build();
    }
}
