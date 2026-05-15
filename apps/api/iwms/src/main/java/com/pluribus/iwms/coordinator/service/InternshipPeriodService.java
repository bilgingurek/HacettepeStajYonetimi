package com.pluribus.iwms.coordinator.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.exception.UserNotFoundException;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.coordinator.domain.InternshipPeriod;
import com.pluribus.iwms.coordinator.dto.request.CreateInternshipPeriodRequest;
import com.pluribus.iwms.coordinator.dto.request.UpdateDeadlineRequest;
import com.pluribus.iwms.coordinator.dto.response.InternshipPeriodResponse;
import com.pluribus.iwms.coordinator.exception.InternshipPeriodNotFoundException;
import com.pluribus.iwms.coordinator.repository.InternshipPeriodRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class InternshipPeriodService {

    private final InternshipPeriodRepository periodRepository;
    private final UserRepository userRepository;

    @Transactional
    public InternshipPeriodResponse createPeriod(CreateInternshipPeriodRequest request, String coordinatorEmail) {
        if (!request.submissionStartDate().isBefore(request.submissionDeadline()))
            throw new IllegalArgumentException("Submission start date must be before the deadline");

        if (periodRepository.existsByAcademicYearAndSemester(request.academicYear(), request.semester()))
            throw new IllegalArgumentException(
                    "A period already exists for " + request.academicYear() + " " + request.semester());

        User coordinator = userRepository.findByEmail(coordinatorEmail)
                .orElseThrow(() -> new UserNotFoundException(coordinatorEmail));

        InternshipPeriod period = InternshipPeriod.builder()
                .academicYear(request.academicYear())
                .semester(request.semester())
                .submissionStartDate(request.submissionStartDate())
                .submissionDeadline(request.submissionDeadline())
                .description(request.description())
                .isActive(Boolean.TRUE)
                .createdBy(coordinator)
                .build();

        InternshipPeriod saved = periodRepository.save(period);
        log.info("Internship period created [id={}] by {}", saved.getId(), coordinatorEmail);
        return InternshipPeriodResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<InternshipPeriodResponse> getAllPeriods() {
        return periodRepository.findAllOrderByCreatedAtDesc()
                .stream()
                .map(InternshipPeriodResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InternshipPeriodResponse> getActivePeriods() {
        return periodRepository.findActivePeriods()
                .stream()
                .map(InternshipPeriodResponse::from)
                .toList();
    }

    @Transactional
    public InternshipPeriodResponse updateDeadline(Long id, UpdateDeadlineRequest request) {
        if (!request.submissionStartDate().isBefore(request.submissionDeadline()))
            throw new IllegalArgumentException("Submission start date must be before the deadline");

        InternshipPeriod period = periodRepository.findById(id)
                .orElseThrow(() -> new InternshipPeriodNotFoundException(id));

        period.setSubmissionStartDate(request.submissionStartDate());
        period.setSubmissionDeadline(request.submissionDeadline());
        if (request.description() != null) period.setDescription(request.description());

        log.info("Internship period deadline updated [id={}]", id);
        return InternshipPeriodResponse.from(periodRepository.save(period));
    }

    @Transactional
    public InternshipPeriodResponse deactivatePeriod(Long id) {
        InternshipPeriod period = periodRepository.findById(id)
                .orElseThrow(() -> new InternshipPeriodNotFoundException(id));

        period.setIsActive(Boolean.FALSE);
        log.info("Internship period deactivated [id={}]", id);
        return InternshipPeriodResponse.from(periodRepository.save(period));
    }
}
