package com.pluribus.iwms.rules.impl;

import com.pluribus.iwms.internship.domain.enums.InternshipDocumentType;
import com.pluribus.iwms.rules.engine.*;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Blocks submission when required documents (REPORT and RESULT) have not been uploaded.
 */
@Component
public class RequiredDocumentsRule extends AbstractRule {

    private static final String CODE = "REQUIRED_DOCUMENTS";
    private static final String NAME = "Required Documents";

    @Override public String getCode() { return CODE; }
    @Override public String getName() { return NAME; }
    @Override public RulePhase getPhase() { return RulePhase.APPLICATION; }

    @Override
    protected RuleResult check(RuleContext ctx) {
        Set<InternshipDocumentType> uploadedTypes = ctx.getUploadedDocuments().stream()
                .map(doc -> doc.getDocumentType())
                .collect(Collectors.toSet());

        boolean reportMissing = !uploadedTypes.contains(InternshipDocumentType.REPORT);
        boolean resultMissing = !uploadedTypes.contains(InternshipDocumentType.RESULT);

        if (reportMissing || resultMissing) {
            String missing = (reportMissing && resultMissing) ? "REPORT and RESULT documents"
                    : reportMissing ? "REPORT document"
                    : "RESULT document";
            return RuleResult.failed(CODE, NAME, getPhase(), RuleSeverity.BLOCKING,
                    "Required documents are missing: " + missing + ". Please upload all required files before submitting.");
        }
        return RuleResult.passed(CODE, NAME, getPhase());
    }
}
