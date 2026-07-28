package com.efojunior.ciscocompliance.service;

import com.efojunior.ciscocompliance.model.ComplianceViolation;
import com.efojunior.ciscocompliance.model.SwitchPortConfig;
import com.efojunior.ciscocompliance.rules.ComplianceRule;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Roda todas as regras de conformidade (injetadas automaticamente pelo Spring,
 * um bean por regra) contra cada porta parseada e agrega as violações.
 */
@Service
public class ComplianceRuleEngine {

    private final List<ComplianceRule> rules;

    public ComplianceRuleEngine(List<ComplianceRule> rules) {
        this.rules = rules;
    }

    public List<ComplianceViolation> evaluate(List<SwitchPortConfig> ports) {
        return ports.stream()
                .flatMap(port -> rules.stream()
                        .map(rule -> rule.evaluate(port))
                        .filter(java.util.Optional::isPresent)
                        .map(java.util.Optional::get))
                .toList();
    }
}
