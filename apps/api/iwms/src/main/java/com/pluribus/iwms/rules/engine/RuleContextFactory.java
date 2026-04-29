package com.pluribus.iwms.rules.engine;

import com.pluribus.iwms.rules.repository.RuleConfigRepository;
import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.repository.InternshipDocumentRepository;
import com.pluribus.iwms.internship.repository.InternshipRepository;
import com.pluribus.iwms.rules.domain.RuleConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * Assembles a {@link RuleContext} for a given internship.
 * Called once per submission; all DB access is here — rules are pure logic.
 */
@Component
@RequiredArgsConstructor
public class RuleContextFactory {

    private final InternshipRepository internshipRepository;
    private final InternshipDocumentRepository internshipDocumentRepository;
    private final RuleConfigRepository ruleConfigRepository;

    public RuleContext buildForSubmission(Internship internship) {
        var student = internship.getStudent();

        var existingInternships = internshipRepository
                .findByStudentId(student.getId())
                .stream()
                .filter(i -> !i.getId().equals(internship.getId()))
                .filter(i -> i.getCurrentStatus() != InternshipStatus.DRAFT
                        && i.getCurrentStatus() != InternshipStatus.INVALIDATED)
                .toList();

        var documents = internshipDocumentRepository.findByInternshipId(internship.getId());

        Map<String, RuleConfig> configMap = ruleConfigRepository.findAll()
                .stream()
                .collect(Collectors.toMap(
                        c -> c.getRuleCode() + ":" + c.getParameterKey(),
                        c -> c,
                        (a, b) -> a   // keep first on unlikely duplicate
                ));

        return RuleContext.builder()
                .internship(internship)
                .studentProfile(student)
                .existingInternships(existingInternships)
                .uploadedDocuments(documents)
                .ruleConfigs(configMap)
                .build();
    }
}
