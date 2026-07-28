package com.efojunior.ciscocompliance.rules;

import com.efojunior.ciscocompliance.model.SwitchPortConfig;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DhcpSnoopingTrustRuleTest {

    private final DhcpSnoopingTrustRule rule = new DhcpSnoopingTrustRule();

    @Test
    void flagsAccessPortMarkedAsTrusted() {
        SwitchPortConfig port = SwitchPortConfig.builder()
                .interfaceName("Gi1/0/7")
                .mode(SwitchPortConfig.PortMode.ACCESS)
                .dhcpSnoopingTrusted(true)
                .build();

        assertThat(rule.evaluate(port)).isPresent();
    }

    @Test
    void flagsTrunkPortNotMarkedAsTrusted() {
        SwitchPortConfig port = SwitchPortConfig.builder()
                .interfaceName("Gi1/0/24")
                .mode(SwitchPortConfig.PortMode.TRUNK)
                .dhcpSnoopingTrusted(false)
                .build();

        assertThat(rule.evaluate(port)).isPresent();
    }

    @Test
    void doesNotFlagCorrectlyConfiguredPorts() {
        SwitchPortConfig accessPort = SwitchPortConfig.builder()
                .interfaceName("Gi1/0/1")
                .mode(SwitchPortConfig.PortMode.ACCESS)
                .dhcpSnoopingTrusted(false)
                .build();

        SwitchPortConfig trunkPort = SwitchPortConfig.builder()
                .interfaceName("Gi1/0/24")
                .mode(SwitchPortConfig.PortMode.TRUNK)
                .dhcpSnoopingTrusted(true)
                .build();

        assertThat(rule.evaluate(accessPort)).isEmpty();
        assertThat(rule.evaluate(trunkPort)).isEmpty();
    }
}
