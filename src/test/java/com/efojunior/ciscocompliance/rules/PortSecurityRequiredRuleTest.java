package com.efojunior.ciscocompliance.rules;

import com.efojunior.ciscocompliance.model.SwitchPortConfig;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class PortSecurityRequiredRuleTest {

    private final PortSecurityRequiredRule rule = new PortSecurityRequiredRule();

    @Test
    void flagsActiveAccessPortWithoutPortSecurity() {
        SwitchPortConfig port = SwitchPortConfig.builder()
                .interfaceName("Gi1/0/1")
                .mode(SwitchPortConfig.PortMode.ACCESS)
                .administrativelyDown(false)
                .portSecurityEnabled(false)
                .build();

        Optional<com.efojunior.ciscocompliance.model.ComplianceViolation> result = rule.evaluate(port);

        assertThat(result).isPresent();
        assertThat(result.get().getRuleName()).isEqualTo("PORT_SECURITY_REQUIRED");
    }

    @Test
    void doesNotFlagAccessPortWithPortSecurityEnabled() {
        SwitchPortConfig port = SwitchPortConfig.builder()
                .interfaceName("Gi1/0/1")
                .mode(SwitchPortConfig.PortMode.ACCESS)
                .administrativelyDown(false)
                .portSecurityEnabled(true)
                .build();

        assertThat(rule.evaluate(port)).isEmpty();
    }

    @Test
    void ignoresAdministrativelyDownPorts() {
        SwitchPortConfig port = SwitchPortConfig.builder()
                .interfaceName("Gi1/0/3")
                .mode(SwitchPortConfig.PortMode.ACCESS)
                .administrativelyDown(true)
                .portSecurityEnabled(false)
                .build();

        assertThat(rule.evaluate(port)).isEmpty();
    }

    @Test
    void ignoresTrunkPorts() {
        SwitchPortConfig port = SwitchPortConfig.builder()
                .interfaceName("Gi1/0/24")
                .mode(SwitchPortConfig.PortMode.TRUNK)
                .administrativelyDown(false)
                .portSecurityEnabled(false)
                .build();

        assertThat(rule.evaluate(port)).isEmpty();
    }
}
