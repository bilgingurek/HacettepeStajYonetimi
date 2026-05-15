package com.pluribus.iwms.auth.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pluribus.iwms.auth.dto.request.InitiateLoginRequest;
import com.pluribus.iwms.auth.dto.request.LoginRequest;
import com.pluribus.iwms.auth.dto.request.SetPasswordRequest;
import com.pluribus.iwms.auth.dto.request.SupervisorLoginRequest;
import com.pluribus.iwms.auth.dto.request.SupervisorOTPRequest;
import com.pluribus.iwms.auth.dto.response.AuthResponse;
import com.pluribus.iwms.auth.dto.response.MessageResponse;
import com.pluribus.iwms.auth.service.AuthService;
import com.pluribus.iwms.auth.service.SupervisorAuthService;

import com.pluribus.iwms.common.audit.annotation.Auditable;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;
    private final SupervisorAuthService supervisorAuthService;

    // Step 1 — user submits their email
    @PostMapping("/initiate")
    public ResponseEntity<MessageResponse> initiateLogin(
            @Valid @RequestBody InitiateLoginRequest request) {
        log.info("Auth initiate login requested for email={}", request.getEmail());
        return ResponseEntity.ok(authService.initiateLogin(request));
    }

    // Step 2 — frontend verifies the token from the email link before showing the set-password form
    @GetMapping("/verify")
    public ResponseEntity<MessageResponse> verifyToken(
            @RequestParam String token) {
        log.info("Auth token verification requested");
        return ResponseEntity.ok(authService.verifyToken(token));
    }

    // Step 3 — user submits their new password
    @Auditable(actionType = "AUTH", targetEntity = "USER")
    @PostMapping("/set-password")
    public ResponseEntity<MessageResponse> setPassword(
            @Valid @RequestBody SetPasswordRequest request) {
        log.info("Auth set-password requested for token");
        return ResponseEntity.ok(authService.setPassword(request));
    }

    // Step 4 — normal login from second visit onwards
    @Auditable(actionType = "AUTH", targetEntity = "USER")
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {
        log.info("Auth login attempt for email={}", request.getEmail());
        return ResponseEntity.ok(authService.login(request));
    }

    // Step 5 — frontend calls this on app load to rehydrate auth state
    @GetMapping("/me")
    public ResponseEntity<AuthResponse> me(
            @AuthenticationPrincipal String email) {
        log.info("Auth me request for email={}", email);
        return ResponseEntity.ok(authService.me(email));
    }
    
    @PostMapping("/forgot-password")
    public ResponseEntity<MessageResponse> forgotPassword(
            @Valid @RequestBody InitiateLoginRequest request) {
        log.info("Auth forgot-password requested for email={}", request.getEmail());
        return ResponseEntity.ok(authService.forgotPassword(request));
    }

  // 1. AŞAMA: Supervisor mailini girer, kod talep eder
    @PostMapping("/supervisor/request-code")
    public ResponseEntity<Void> requestSupervisorCode(
            @Valid @RequestBody SupervisorOTPRequest request) { // İstersen bunu bir DTO ile de alabilirsin
        log.info("Supervisor code request received for email={}", request.getEmail());
        supervisorAuthService.handleCodeRequest(request.getEmail());
        return ResponseEntity.ok().build();
    }

    // 2. AŞAMA: Supervisor mail ve kodu girer, JWT token alır
    @Auditable(actionType = "AUTH", targetEntity = "SUPERVISOR")
    @PostMapping("/supervisor/login")
    public ResponseEntity<AuthResponse> supervisorLogin(
            @Valid @RequestBody SupervisorLoginRequest request) {
        log.info("Supervisor login attempt for email={}", request.getEmail());
        return ResponseEntity.ok(supervisorAuthService.login(request));
    }

    @Auditable(actionType = "AUTH", targetEntity = "USER")
    @PostMapping("/logout")
    public ResponseEntity<MessageResponse> logout(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            log.info("Auth logout requested");
            return ResponseEntity.ok(authService.logout(token));
        }
        return ResponseEntity.badRequest().body(new MessageResponse("No token found"));
    }
}