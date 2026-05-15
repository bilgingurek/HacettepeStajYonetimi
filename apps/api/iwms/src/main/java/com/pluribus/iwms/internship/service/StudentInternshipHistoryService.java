package com.pluribus.iwms.internship.service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.InternshipReview;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.dto.InternshipHistoryItemResponse;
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

    @Transactional(readOnly = true)
    public List<InternshipHistoryItemResponse> getHistory(String studentEmail) {
        return internshipRepository
                .findByStudentUserEmailAndCurrentStatusIn(studentEmail, HISTORY_STATUSES)
                .stream()
                .sorted(Comparator.comparing(Internship::getUpdatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(this::toHistoryItem)
                .toList();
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
}
