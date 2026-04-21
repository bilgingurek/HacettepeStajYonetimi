package com.pluribus.iwms.auth.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "supervisor_access_codes")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupervisorAccessCode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String tokenHash; // Linkteki uzun token'ın hash'i
    private String verificationCodeHash; // 6 haneli OTP'nin hash'i
    private String supervisorEmail;
    private Long internshipId; // Hangi staj formu için erişim verildi?

    private Instant accessExpiresAt;
    private Instant expiresAt;
    private boolean used = false;

    public boolean isExpired() {
        return expiresAt == null || expiresAt.isBefore(Instant.now());
    }

    public boolean isValid() {
        return !isUsed() && !isExpired() && !isAccessExpired();    
    }

    public boolean isAccessExpired() {
    return accessExpiresAt != null && accessExpiresAt.isBefore(Instant.now());
}
}