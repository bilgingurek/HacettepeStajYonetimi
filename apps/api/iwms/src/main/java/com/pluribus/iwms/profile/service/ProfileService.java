package com.pluribus.iwms.profile.service;

import com.pluribus.iwms.auth.domain.RoleName;
import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.auth.repository.UserRepository;
import com.pluribus.iwms.coordinator.domain.CoordinatorProfile;
import com.pluribus.iwms.coordinator.repository.CoordinatorProfileRepository;
import com.pluribus.iwms.profile.dto.ProfileResponse;
import com.pluribus.iwms.profile.dto.UpdateProfileRequest;
import com.pluribus.iwms.student.domain.StudentProfile;
import com.pluribus.iwms.student.repository.StudentProfileRepository;
import com.pluribus.iwms.supervisor.domain.SupervisorProfile;
import com.pluribus.iwms.supervisor.repository.SupervisorProfileRepository;
import com.pluribus.iwms.user.domain.TeachingAssistantProfile;
import com.pluribus.iwms.user.repository.TeachingAssistantProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final CoordinatorProfileRepository coordinatorProfileRepository;
    private final SupervisorProfileRepository supervisorProfileRepository;
    private final TeachingAssistantProfileRepository teachingAssistantProfileRepository;

    // ── GET /api/profile/me ────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(String email) {
        User user = userRepository.findByEmailWithRoles(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));

        Set<RoleName> roles = user.getUserRoles().stream()
                .map(ur -> ur.getRole().getName())
                .collect(Collectors.toSet());

        ProfileResponse.ProfileResponseBuilder builder = ProfileResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .displayName(user.getFirstName() + " " + user.getLastName())
                .accountStatus(user.getAccountStatus() != null ? user.getAccountStatus().name() : null)
                .roles(roles);

        // Attach role-specific profile data
        if (roles.contains(RoleName.STUDENT)) {
            studentProfileRepository.findByUserId(user.getId())
                    .ifPresent(p -> builder.studentProfile(toStudentData(p)));
        }
        if (roles.contains(RoleName.COORDINATOR)) {
            coordinatorProfileRepository.findByUserId(user.getId())
                    .ifPresent(p -> builder.coordinatorProfile(toDeptData(p.getDepartment(), p.getProfileStatus())));
        }
        if (roles.contains(RoleName.SUPERVISOR)) {
            supervisorProfileRepository.findByUserId(user.getId())
                    .ifPresent(p -> builder.supervisorProfile(toDeptData(p.getDepartment(), p.getProfileStatus())));
        }
        if (roles.contains(RoleName.TEACHING_ASSISTANT)) {
            teachingAssistantProfileRepository.findByUserId(user.getId())
                    .ifPresent(p -> builder.teachingAssistantProfile(toDeptData(p.getDepartment(), p.getProfileStatus())));
        }

        log.info("Profile fetched for email={}", email);
        return builder.build();
    }

    // ── PATCH /api/profile/me ──────────────────────────────────────────────────

    @Transactional
    public ProfileResponse updateProfile(String email, UpdateProfileRequest req) {
        User user = userRepository.findByEmailWithRoles(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));

        user.setFirstName(req.getFirstName().strip());
        user.setLastName(req.getLastName().strip());
        userRepository.save(user);

        log.info("Profile updated for email={}", email);
        return getProfile(email);
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    private ProfileResponse.StudentProfileData toStudentData(StudentProfile p) {
        return ProfileResponse.StudentProfileData.builder()
                .studentNumber(p.getStudentNumber())
                .department(p.getDepartment())
                .classYear(p.getClassYear())
                .programType(p.getProgramType())
                .mandatoryInternshipEligibilityStatus(
                        p.getMandatoryInternshipEligibilityStatus() != null
                                ? p.getMandatoryInternshipEligibilityStatus().name()
                                : null)
                .build();
    }

    private ProfileResponse.DepartmentProfileData toDeptData(String department, String profileStatus) {
        return ProfileResponse.DepartmentProfileData.builder()
                .department(department)
                .profileStatus(profileStatus)
                .build();
    }
}
