package com.pluribus.iwms.profile.dto;

import com.pluribus.iwms.auth.domain.RoleName;
import lombok.Builder;
import lombok.Getter;

import java.util.Set;

/**
 * Returned by GET /api/profile/me and PATCH /api/profile/me.
 * Never exposes JPA entities directly.
 */
@Getter
@Builder
public class ProfileResponse {

    private Long userId;
    private String email;
    private String firstName;
    private String lastName;
    private String displayName;
    private String accountStatus;
    private Set<RoleName> roles;

    // Role-specific — null unless the authenticated user has that role
    private StudentProfileData studentProfile;
    private DepartmentProfileData coordinatorProfile;
    private DepartmentProfileData supervisorProfile;
    private DepartmentProfileData teachingAssistantProfile;

    // ── Nested field groups ────────────────────────────────────────────────────

    @Getter
    @Builder
    public static class StudentProfileData {
        private String studentNumber;
        private String department;
        private Integer classYear;
        private String programType;
        private String mandatoryInternshipEligibilityStatus;
    }

    @Getter
    @Builder
    public static class DepartmentProfileData {
        private String department;
        private String profileStatus;
    }
}
