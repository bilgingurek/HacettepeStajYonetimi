package com.pluribus.iwms.rules;

import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.InternshipDocument;
import com.pluribus.iwms.internship.domain.enums.InternshipDocumentType;
import com.pluribus.iwms.rules.domain.RuleConfig;
import com.pluribus.iwms.rules.engine.*;
import com.pluribus.iwms.rules.impl.EnglishReportRule;
import com.pluribus.iwms.student.domain.StudentProfile;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class EnglishReportRuleTest {

    private final EnglishReportRule rule = new EnglishReportRule();

    private RuleConfig blockingConfig(boolean blocking) {
        return RuleConfig.builder()
                .ruleCode("ENGLISH_REPORT")
                .parameterKey("BLOCKING")
                .parameterValue(String.valueOf(blocking))
                .enabled(true)
                .build();
    }

    private InternshipDocument reportDoc(String filename, String contentType) {
        return InternshipDocument.builder()
                .documentType(InternshipDocumentType.REPORT)
                .originalFilename(filename)
                .contentType(contentType)
                .storagePath("/path/" + filename)
                .fileSizeBytes(1024L)
                .build();
    }

    private RuleContext ctx(List<InternshipDocument> docs, boolean blocking) {
        Internship internship = Internship.builder().workingDays(25).build();
        StudentProfile profile = StudentProfile.builder().classYear(3).build();

        Map<String, RuleConfig> configs = blocking
                ? Map.of("ENGLISH_REPORT:BLOCKING", blockingConfig(true))
                : Map.of("ENGLISH_REPORT:BLOCKING", blockingConfig(false));

        return RuleContext.builder()
                .internship(internship)
                .studentProfile(profile)
                .existingInternships(List.of())
                .uploadedDocuments(docs)
                .ruleConfigs(configs)
                .build();
    }

    @Test
    void passes_when_report_is_valid_pdf_filename_and_content_type() {
        RuleContext c = ctx(List.of(reportDoc("report.pdf", "application/pdf")), false);
        assertThat(rule.evaluate(c).status()).isEqualTo(RuleResultStatus.PASSED);
    }

    @Test
    void skipped_when_no_report_uploaded() {
        // No REPORT document → supports() returns false → SKIPPED
        RuleContext c = ctx(List.of(), false);
        assertThat(rule.evaluate(c).status()).isEqualTo(RuleResultStatus.SKIPPED);
    }

    @Test
    void fails_with_warning_when_not_blocking_and_wrong_content_type() {
        RuleContext c = ctx(List.of(reportDoc("report.pdf", "application/msword")), false);
        RuleResult result = rule.evaluate(c);
        assertThat(result.status()).isEqualTo(RuleResultStatus.FAILED);
        assertThat(result.severity()).isEqualTo(RuleSeverity.WARNING);
    }

    @Test
    void fails_with_blocking_when_blocking_flag_enabled_and_wrong_content_type() {
        RuleContext c = ctx(List.of(reportDoc("report.docx", "application/msword")), true);
        RuleResult result = rule.evaluate(c);
        assertThat(result.status()).isEqualTo(RuleResultStatus.FAILED);
        assertThat(result.severity()).isEqualTo(RuleSeverity.BLOCKING);
    }

    @Test
    void fails_when_filename_does_not_end_with_pdf() {
        RuleContext c = ctx(List.of(reportDoc("report.docx", "application/pdf")), false);
        RuleResult result = rule.evaluate(c);
        assertThat(result.status()).isEqualTo(RuleResultStatus.FAILED);
    }

    @Test
    void passes_with_uppercase_pdf_extension() {
        // Lowercase check — .PDF extension should still pass
        RuleContext c = ctx(List.of(reportDoc("REPORT.PDF", "application/pdf")), false);
        // filename ends with .PDF → toLower → .pdf → passes
        assertThat(rule.evaluate(c).status()).isEqualTo(RuleResultStatus.PASSED);
    }
}
