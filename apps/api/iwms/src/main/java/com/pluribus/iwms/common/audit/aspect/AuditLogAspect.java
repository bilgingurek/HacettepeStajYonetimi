package com.pluribus.iwms.common.audit.aspect;

import com.pluribus.iwms.common.audit.annotation.Auditable;
import com.pluribus.iwms.common.audit.entity.AuditLog;
import com.pluribus.iwms.common.audit.service.AuditLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class AuditLogAspect {

    private final AuditLogService auditLogService;

    @Around("@annotation(auditable)")
    public Object audit(ProceedingJoinPoint joinPoint, Auditable auditable) throws Throwable {
        String status = "SUCCESS";
        String details = "";
        String payload = "[]";
        Object result;

        try {
            payload = Arrays.toString(joinPoint.getArgs());
            result = joinPoint.proceed();
            details = generateDescription(auditable, joinPoint);
        } catch (Throwable throwable) {
            status = "FAILED";
            details = "Operation failed: " + throwable.getMessage();
            throw throwable;
        } finally {
            saveLog(auditable, status, details, payload, joinPoint);
        }

        return result;
    }

    private void saveLog(Auditable auditable, String status, String details, String payload, ProceedingJoinPoint joinPoint) {
        String email = resolveEmail(joinPoint);
        
        HttpServletRequest request = null;
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            request = attributes.getRequest();
        }

        String ipAddress = (request != null) ? getClientIp(request) : "UNKNOWN";

        AuditLog auditLog = AuditLog.builder()
                .actionType(auditable.actionType())
                .targetEntity(auditable.targetEntity())
                .email(email)
                .ipAddress(ipAddress)
                .status(status)
                .details(details)
                .payload(payload)
                .build();

        auditLogService.log(auditLog);
    }

    private String resolveEmail(ProceedingJoinPoint joinPoint) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
            return auth.getName();
        }

        // Try to find email in method arguments (common for Login/Auth actions)
        for (Object arg : joinPoint.getArgs()) {
            if (arg == null) continue;
            
            try {
                // Reflection check for 'getEmail()' method common in Auth DTOs
                var method = arg.getClass().getMethod("getEmail");
                Object email = method.invoke(arg);
                if (email instanceof String s && !s.isBlank()) {
                    return s;
                }
            } catch (Exception ignored) {
                // Method doesn't exist or is not accessible
            }
        }

        return "ANONYMOUS";
    }

    private String generateDescription(Auditable auditable, ProceedingJoinPoint joinPoint) {
        String action = auditable.actionType().toLowerCase();
        String entity = auditable.targetEntity().toLowerCase().replace("_", " ");
        
        if (action.contains("create")) return "Created a new " + entity;
        if (action.contains("update")) return "Updated " + entity + " information";
        if (action.contains("delete")) return "Removed " + entity + " from system";
        if (action.equals("auth")) return "User authentication event";
        
        return String.format("%s operation on %s", auditable.actionType(), entity);
    }

    private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0];
    }
}
