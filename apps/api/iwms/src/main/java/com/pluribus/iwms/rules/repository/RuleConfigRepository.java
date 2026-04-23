package com.pluribus.iwms.rules.repository;

import com.pluribus.iwms.rules.domain.RuleConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RuleConfigRepository extends JpaRepository<RuleConfig, Long> {

    List<RuleConfig> findAllByOrderByRuleCodeAscParameterKeyAsc();

    List<RuleConfig> findByRuleCode(String ruleCode);

    Optional<RuleConfig> findByRuleCodeAndParameterKey(String ruleCode, String parameterKey);
}
