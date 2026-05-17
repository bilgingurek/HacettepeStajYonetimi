package com.pluribus.iwms.rules.controller;

import com.pluribus.iwms.rules.dto.RuleConfigDTO;
import com.pluribus.iwms.rules.dto.RuleResultDTO;
import com.pluribus.iwms.rules.dto.UpdateRuleConfigRequest;
import com.pluribus.iwms.rules.service.RuleConfigService;
import com.pluribus.iwms.common.audit.annotation.Auditable;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rules")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'COORDINATOR')")
public class RuleConfigController {

    private final RuleConfigService ruleConfigService;

    @GetMapping("/configs")
    public ResponseEntity<List<RuleConfigDTO>> getAllConfigs() {
        return ResponseEntity.ok(ruleConfigService.getAllConfigs());
    }

    @Auditable(actionType = "UPDATE", targetEntity = "RULE_ENGINE")
    @PutMapping("/configs/{id}")
    public ResponseEntity<RuleConfigDTO> updateConfig(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRuleConfigRequest req,
            @AuthenticationPrincipal String email
    ) {
        return ResponseEntity.ok(ruleConfigService.updateConfig(id, req, email));
    }

    @GetMapping("/evaluations/{internshipId}")
    public ResponseEntity<List<RuleResultDTO>> getViolations(
            @PathVariable Long internshipId
    ) {
        return ResponseEntity.ok(ruleConfigService.getViolationsForInternship(internshipId));
    }
}
