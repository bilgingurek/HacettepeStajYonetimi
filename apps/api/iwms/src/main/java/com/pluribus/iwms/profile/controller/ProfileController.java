package com.pluribus.iwms.profile.controller;

import com.pluribus.iwms.profile.dto.ProfileResponse;
import com.pluribus.iwms.profile.dto.UpdateProfileRequest;
import com.pluribus.iwms.profile.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Profile endpoints — every authenticated user may GET/PATCH their own profile.
 * No role restrictions beyond being authenticated; users can only see/edit themselves
 * because the email principal is injected directly from the JWT.
 */
@Slf4j
@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    /**
     * GET /api/profile/me
     * Returns the full profile of the currently authenticated user.
     */
    @GetMapping("/me")
    public ResponseEntity<ProfileResponse> getMyProfile(
            @AuthenticationPrincipal String email) {
        log.info("GET /api/profile/me for email={}", email);
        return ResponseEntity.ok(profileService.getProfile(email));
    }

    /**
     * PATCH /api/profile/me
     * Updates only safe, user-editable fields (firstName, lastName).
     * Returns the updated profile.
     */
    @PatchMapping("/me")
    public ResponseEntity<ProfileResponse> updateMyProfile(
            @AuthenticationPrincipal String email,
            @Valid @RequestBody UpdateProfileRequest request) {
        log.info("PATCH /api/profile/me for email={}", email);
        return ResponseEntity.ok(profileService.updateProfile(email, request));
    }
}
