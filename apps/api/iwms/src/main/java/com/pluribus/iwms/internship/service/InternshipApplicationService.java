package com.pluribus.iwms.internship.service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.exception.UserNotFoundException;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.coordinator.domain.InternshipPeriod;
import com.pluribus.iwms.coordinator.repository.InternshipPeriodRepository;
import com.pluribus.iwms.internship.dto.response.InternshipApplicationResponse;
import com.pluribus.iwms.internship.repository.InternshipApplicationRepository;
import com.pluribus.iwms.student.domain.StudentProfile;
import com.pluribus.iwms.student.repository.StudentProfileRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class InternshipApplicationService {

    private final InternshipApplicationRepository applicationRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final InternshipPeriodRepository periodRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<InternshipApplicationResponse> getMyApplications(String studentEmail) {
        User user = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new UserNotFoundException(studentEmail));

        Optional<StudentProfile> profileOpt = studentProfileRepository.findByUserId(user.getId());
        if (profileOpt.isEmpty()) {
            log.debug("No student profile found for user [email={}]", studentEmail);
            return Collections.emptyList();
        }

        return applicationRepository
                .findByStudentIdOrderByCreatedAtDesc(profileOpt.get().getId())
                .stream()
                .map(i -> InternshipApplicationResponse.from(i, resolvePeriod(i.getInternshipPeriod())))
                .toList();
    }

    private InternshipPeriod resolvePeriod(Long internshipPeriod) {
        if (internshipPeriod == null) {
            return null;
        }
        return periodRepository.findById(internshipPeriod).orElse(null);
    }
}
