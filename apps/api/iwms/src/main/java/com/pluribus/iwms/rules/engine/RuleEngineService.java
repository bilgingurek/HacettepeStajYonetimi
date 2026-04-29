package com.pluribus.iwms.rules.engine;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Evaluates all rules registered in the Spring context for the requested phase.
 * Rules are auto-discovered via {@code List<Rule>} injection.
 */
@Service
@RequiredArgsConstructor
public class RuleEngineService {

    private final List<Rule> rules;

    /**
     * Run all rules matching {@code phase} against {@code context}.
     *
     * @param context populated rule context
     * @param phase   the lifecycle phase to evaluate
     * @return aggregated summary including per-rule results
     */
    public RuleEvaluationSummary evaluate(RuleContext context, RulePhase phase) {
        List<RuleResult> results = rules.stream()
                .filter(rule -> rule.getPhase() == phase)
                .map(rule -> rule.evaluate(context))
                .toList();

        return new RuleEvaluationSummary(phase, results);
    }
}
