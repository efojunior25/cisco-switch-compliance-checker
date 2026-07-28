package com.efojunior.ciscocompliance.rules;

import com.efojunior.ciscocompliance.model.ComplianceViolation;
import com.efojunior.ciscocompliance.model.SwitchPortConfig;

import java.util.Optional;

public interface ComplianceRule {

    /**
     * Avalia uma única porta e retorna a violação encontrada, se houver.
     * Portas administrativamente desligadas são ignoradas por todas as regras
     * (uma porta desligada não representa risco de rede).
     */
    Optional<ComplianceViolation> evaluate(SwitchPortConfig port);

    String ruleName();
}
