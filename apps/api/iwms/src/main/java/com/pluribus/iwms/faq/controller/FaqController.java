package com.pluribus.iwms.faq.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pluribus.iwms.auth.dto.response.MessageResponse;
import com.pluribus.iwms.faq.dto.request.FaqUpsertRequest;
import com.pluribus.iwms.faq.dto.response.FaqResponse;
import com.pluribus.iwms.faq.service.FaqService;

import com.pluribus.iwms.common.audit.annotation.Auditable;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/faqs")
@RequiredArgsConstructor
public class FaqController {

    private final FaqService faqService;

    @GetMapping
    public ResponseEntity<List<FaqResponse>> getActiveFaqs() {
        return ResponseEntity.ok(faqService.getActiveFaqs());
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> getAvailableCategories() {
        return ResponseEntity.ok(faqService.getAvailableCategories());
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<FaqResponse>> getAllFaqsForAdmin() {
        return ResponseEntity.ok(faqService.getAllFaqsForAdmin());
    }

    @Auditable(actionType = "CREATE", targetEntity = "FAQ")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FaqResponse> createFaq(@Valid @RequestBody FaqUpsertRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(faqService.createFaq(request));
    }

    @Auditable(actionType = "UPDATE", targetEntity = "FAQ")
    @PutMapping("/{faqId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FaqResponse> updateFaq(
            @PathVariable Long faqId,
            @Valid @RequestBody FaqUpsertRequest request) {
        return ResponseEntity.ok(faqService.updateFaq(faqId, request));
    }

    @Auditable(actionType = "DELETE", targetEntity = "FAQ")
    @DeleteMapping("/{faqId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MessageResponse> deleteFaq(@PathVariable Long faqId) {
        return ResponseEntity.ok(faqService.deleteFaq(faqId));
    }

    @Auditable(actionType = "DELETE", targetEntity = "FAQ")
    @DeleteMapping("/{faqId}/hard")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MessageResponse> hardDeleteFaq(@PathVariable Long faqId) {
        return ResponseEntity.ok(faqService.hardDeleteFaq(faqId));
    }
}
