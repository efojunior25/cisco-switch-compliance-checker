package com.efojunior.ciscocompliance.rules;

import com.efojunior.ciscocompliance.model.ComplianceViolation;
import com.efojunior.ciscocompliance.model.SwitchPortConfig;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Toda porta de acesso ativa precisa ter alguma forma de autenticação de
 * dispositivo: 802.1X (preferencial) ou, no mínimo, MAC Authentication Bypass
 * para dispositivos que não suportam 802.1X (ex: impressoras, câmeras).
 */
@Component
public class PortAuthenticationRequiredRule implements ComplianceRule {

    @Override
    public Optional<ComplianceViolation> evaluate(SwitchPortConfig port) {
        if (port.isAdministrativelyDown() || port.getMode() != SwitchPortConfig.PortMode.ACCESS) {
            return Optional.empty();
        }
        if (port.isDot1xEnabled() || port.isMacAuthenticationBypassEnabled()) {
            return Optional.empty();
        }
        return Optional.of(ComplianceViolation.builder()
                .interfaceName(port.getInterfaceName())
                .ruleName(ruleName())
                .severity(ComplianceViolation.Severity.HIGH)
                .message("Porta de acesso ativa sem 802.1X nem MAC Authentication Bypass configurados")
                .build());
    }

    @Override
    public String ruleName() {
        return "PORT_AUTHENTICATION_REQUIRED";
    }
}
