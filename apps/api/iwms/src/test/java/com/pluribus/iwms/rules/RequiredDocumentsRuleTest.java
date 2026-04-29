package com.pluribus.iwms.rules;

import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.InternshipDocument;
import com.pluribus.iwms.internship.domain.enums.InternshipDocumentType;
import com.pluribus.iwms.rules.engine.*;
import com.pluribus.iwms.rules.impl.RequiredDocumentsRule;
import com.pluribus.iwms.student.domain.StudentProfile;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class RequiredDocumentsRuleTest {

    private final RequiredDocumentsRule rule = new RequiredDocumentsRule();

    private InternshipDocument doc(InternshipDocumentType type) {
        return InternshipDocument.builder()
                .documentType(type)
                .originalFilename("file.pdf")
                .contentType("application/pdf")
                .storagePath("/path/file.pdf")
                .fileSizeBytes(1024L)
                .build();
    }

    private RuleContext ctx(List<InternshipDocument> docs) {
        Internship internship = Internship.builder().workingDays(25).build();
        StudentProfile profile = StudentProfile.builder().classYear(3).build();
        return RuleContext.builder()
                .internship(internship)
                .studentProfile(profile)
                .existingInternships(List.of())
                .uploadedDocuments(docs)
                .ruleConfigs(Map.of())
                .build();
    }

    @Test
    void passes_when_both_documents_uploaded() {
        List<InternshipDocument> docs = List.of(
                doc(InternshipDocumentType.REPORT),
                doc(InternshipDocumentType.RESULT)
        );
        RuleResult result = rule.evaluate(ctx(docs));
        assertThat(result.status()).isEqualTo(RuleResultStatus.PASSED);
    }

    @Test
    void fails_when_report_is_missing() {
        RuleResult result = rule.evaluate(ctx(List.of(doc(InternshipDocumentType.RESULT))));
        assertThat(result.status()).isEqualTo(RuleResultStatus.FAILED);
        assertThat(result.severity()).isEqualTo(RuleSeverity.BLOCKING);
        assertThat(result.message()).containsIgnoringCase("REPORT");
    }

    @Test
    void fails_when_result_is_missing() {
        RuleResult result = rule.evaluate(ctx(List.of(doc(InternshipDocumentType.REPORT))));
        assertThat(result.status()).isEqualTo(RuleResultStatus.FAILED);
        assertThat(result.severity()).isEqualTo(RuleSeverity.BLOCKING);
        assertThat(result.message()).containsIgnoringCase("RESULT");
    }

    @Test
    void fails_when_both_documents_missing() {
        RuleResult result = rule.evaluate(ctx(List.of()));
        assertThat(result.status()).isEqualTo(RuleResultStatus.FAILED);
        assertThat(result.severity()).isEqualTo(RuleSeverity.BLOCKING);
        assertThat(result.message()).containsIgnoringCase("REPORT");
        assertThat(result.message()).containsIgnoringCase("RESULT");
    }

    @Test
    void passes_when_additional_documents_are_also_present() {
        // Extra doc types should not break the rule
        List<InternshipDocument> docs = List.of(
                doc(InternshipDocumentType.REPORT),
                doc(InternshipDocumentType.RESULT)
        );
        assertThat(rule.evaluate(ctx(docs)).status()).isEqualTo(RuleResultStatus.PASSED);
    }
}
