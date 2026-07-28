package com.efojunior.ciscocompliance.service;

import com.efojunior.ciscocompliance.model.SwitchPortConfig;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class IosConfigParserTest {

    private final IosConfigParser parser = new IosConfigParser();

    @Test
    void parsesAccessPortWithFullSecurityConfig() {
        String config = """
                hostname SW-TEST
                !
                interface GigabitEthernet1/0/1
                 description Estacao teste
                 switchport access vlan 20
                 switchport mode access
                 switchport port-security
                 switchport port-security maximum 2
                 dot1x pae authenticator
                 spanning-tree portfast
                !
                """;

        List<SwitchPortConfig> ports = parser.parse(config);

        assertThat(ports).hasSize(1);
        SwitchPortConfig port = ports.get(0);
        assertThat(port.getInterfaceName()).isEqualTo("GigabitEthernet1/0/1");
        assertThat(port.getDescription()).isEqualTo("Estacao teste");
        assertThat(port.getMode()).isEqualTo(SwitchPortConfig.PortMode.ACCESS);
        assertThat(port.getAccessVlan()).isEqualTo(20);
        assertThat(port.isPortSecurityEnabled()).isTrue();
        assertThat(port.getPortSecurityMaxMacAddresses()).isEqualTo(2);
        assertThat(port.isDot1xEnabled()).isTrue();
        assertThat(port.isSpanningTreePortfastEnabled()).isTrue();
        assertThat(port.isAdministrativelyDown()).isFalse();
    }

    @Test
    void parsesShutdownPortAsAdministrativelyDown() {
        String config = """
                interface GigabitEthernet1/0/3
                 description Porta reservada
                 shutdown
                !
                """;

        List<SwitchPortConfig> ports = parser.parse(config);

        assertThat(ports).hasSize(1);
        assertThat(ports.get(0).isAdministrativelyDown()).isTrue();
    }

    @Test
    void parsesTrunkPortWithDhcpSnoopingTrust() {
        String config = """
                interface GigabitEthernet1/0/24
                 description Uplink para Core
                 switchport mode trunk
                 ip dhcp snooping trust
                !
                """;

        List<SwitchPortConfig> ports = parser.parse(config);

        assertThat(ports).hasSize(1);
        SwitchPortConfig port = ports.get(0);
        assertThat(port.getMode()).isEqualTo(SwitchPortConfig.PortMode.TRUNK);
        assertThat(port.isDhcpSnoopingTrusted()).isTrue();
    }

    @Test
    void parsesMultipleInterfacesFromSameConfig() {
        String config = """
                hostname SW-TEST
                !
                interface GigabitEthernet1/0/1
                 switchport mode access
                !
                interface GigabitEthernet1/0/2
                 switchport mode access
                !
                interface GigabitEthernet1/0/24
                 switchport mode trunk
                !
                """;

        List<SwitchPortConfig> ports = parser.parse(config);

        assertThat(ports).hasSize(3);
        assertThat(ports).extracting(SwitchPortConfig::getInterfaceName)
                .containsExactly("GigabitEthernet1/0/1", "GigabitEthernet1/0/2", "GigabitEthernet1/0/24");
    }

    @Test
    void returnsEmptyListForBlankInput() {
        assertThat(parser.parse("")).isEmpty();
        assertThat(parser.parse(null)).isEmpty();
    }
}
