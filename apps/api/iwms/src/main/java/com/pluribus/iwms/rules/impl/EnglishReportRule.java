package com.pluribus.iwms.rules.impl;

import com.pluribus.iwms.internship.domain.InternshipDocument;
import com.pluribus.iwms.internship.domain.enums.InternshipDocumentType;
import com.pluribus.iwms.rules.engine.*;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Validates that the uploaded report is a PDF (content-type check).
 * Severity is configurable: WARNING by default, BLOCKING when BLOCKING=true in config.
 *
 * <p>Intentionally lightweight — no NLP or PDF content analysis.
 * Validates only file presence and content-type sanity.
 */
@Component
public class EnglishReportRule extends AbstractRule {

    private static final String CODE = "ENGLISH_REPORT";
    private static final String NAME = "English Report Validation";
    private static final String PDF_CONTENT_TYPE = "application/pdf";

    @Override public String getCode() { return CODE; }
    @Override public String getName() { return NAME; }
    @Override public RulePhase getPhase() { return RulePhase.APPLICATION; }

    @Override
    protected boolean supports(RuleContext ctx) {
        // Only runs when the report is actually uploaded
        return ctx.getUploadedDocuments().stream()
                .anyMatch(d -> d.getDocumentType() == InternshipDocumentType.REPORT);
    }

    @Override
    protected RuleResult check(RuleContext ctx) {
        boolean isBlocking = ctx.getConfigBool(CODE, "BLOCKING", false);
        RuleSeverity severity = isBlocking ? RuleSeverity.BLOCKING : RuleSeverity.WARNING;

        Optional<InternshipDocument> reportOpt = ctx.getUploadedDocuments().stream()
                .filter(d -> d.getDocumentType() == InternshipDocumentType.REPORT)
                .findFirst();

        if (reportOpt.isEmpty()) {
            return RuleResult.skipped(CODE, NAME, getPhase());
        }

        InternshipDocument report = reportOpt.get();
        String contentType = report.getContentType();

        if (contentType == null || !contentType.toLowerCase().contains("pdf")) {
            return RuleResult.failed(CODE, NAME, getPhase(), severity,
                    "The uploaded report does not appear to be a valid PDF document (content-type: " + contentType + "). "
                            + "Please ensure your report is a properly formatted PDF.");
        }

        // Basic filename sanity check — warn on obviously non-PDF filenames
        String filename = report.getOriginalFilename();
        if (filename != null && !filename.toLowerCase().endsWith(".pdf")) {
            return RuleResult.failed(CODE, NAME, getPhase(), severity,
                    "The report filename '" + filename + "' does not have a .pdf extension. "
                            + "Please upload a valid PDF document.");
        }

        return RuleResult.passed(CODE, NAME, getPhase());
    }
}
