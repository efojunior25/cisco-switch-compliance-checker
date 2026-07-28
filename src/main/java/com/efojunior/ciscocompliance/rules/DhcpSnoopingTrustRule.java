package com.efojunior.ciscocompliance.rules;

import com.efojunior.ciscocompliance.model.ComplianceViolation;
import com.efojunior.ciscocompliance.model.SwitchPortConfig;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * DHCP snooping: portas de uplink (trunk) devem ser marcadas como "trusted",
 * porta de acesso NUNCA deve ser "trusted" — senão um dispositivo final
 * conectado ali pode agir como servidor DHCP não autorizado na rede (rogue DHCP).
 */
@Component
public class DhcpSnoopingTrustRule implements ComplianceRule {

    @Override
    public Optional<ComplianceViolation> evaluate(SwitchPortConfig port) {
        if (port.isAdministrativelyDown()) {
            return Optional.empty();
        }

        if (port.getMode() == SwitchPortConfig.PortMode.ACCESS && port.isDhcpSnoopingTrusted()) {
            return Optional.of(violation(port, ComplianceViolation.Severity.HIGH,
                    "Porta de acesso marcada como 'trusted' para DHCP snooping — risco de servidor DHCP não autorizado"));
        }

        if (port.getMode() == SwitchPortConfig.PortMode.TRUNK && !port.isDhcpSnoopingTrusted()) {
            return Optional.of(violation(port, ComplianceViolation.Severity.MEDIUM,
                    "Porta trunk (uplink) não marcada como 'trusted' para DHCP snooping — pode bloquear DHCP legítimo"));
        }

        return Optional.empty();
    }

    private ComplianceViolation violation(SwitchPortConfig port, ComplianceViolation.Severity severity, String message) {
        return ComplianceViolation.builder()
                .interfaceName(port.getInterfaceName())
                .ruleName(ruleName())
                .severity(severity)
                .message(message)
                .build();
    }

    @Override
    public String ruleName() {
        return "DHCP_SNOOPING_TRUST_BOUNDARY";
    }
}
