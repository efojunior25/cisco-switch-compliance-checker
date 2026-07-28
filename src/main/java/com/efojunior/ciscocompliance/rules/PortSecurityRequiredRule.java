package com.efojunior.ciscocompliance.rules;

import com.efojunior.ciscocompliance.model.ComplianceViolation;
import com.efojunior.ciscocompliance.model.SwitchPortConfig;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Toda porta de acesso (access) ativa precisa ter port-security habilitado,
 * para limitar quantos endereços MAC podem se conectar naquela porta física.
 */
@Component
public class PortSecurityRequiredRule implements ComplianceRule {

    @Override
    public Optional<ComplianceViolation> evaluate(SwitchPortConfig port) {
        if (port.isAdministrativelyDown() || port.getMode() != SwitchPortConfig.PortMode.ACCESS) {
            return Optional.empty();
        }
        if (port.isPortSecurityEnabled()) {
            return Optional.empty();
        }
        return Optional.of(ComplianceViolation.builder()
                .interfaceName(port.getInterfaceName())
                .ruleName(ruleName())
                .severity(ComplianceViolation.Severity.HIGH)
                .message("Porta de acesso ativa sem port-security habilitado")
                .build());
    }

    @Override
    public String ruleName() {
        return "PORT_SECURITY_REQUIRED";
    }
}
