package com.efojunior.ciscocompliance.service;

import com.efojunior.ciscocompliance.model.SwitchPortConfig;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Faz o parsing de um "show running-config" bruto de um switch Cisco IOS e
 * extrai a configuração relevante de cada interface para fins de checagem de
 * conformidade de segurança.
 *
 * Implementação própria, feita como estudo — não usa nenhuma biblioteca de
 * parsing de config Cisco existente, só regex sobre o texto puro.
 */
@Component
public class IosConfigParser {

    private static final Pattern INTERFACE_LINE = Pattern.compile("^interface\\s+(\\S+)\\s*$");
    private static final Pattern DESCRIPTION_LINE = Pattern.compile("^\\s*description\\s+(.+)$");
    private static final Pattern ACCESS_VLAN_LINE = Pattern.compile("^\\s*switchport access vlan\\s+(\\d+)\\s*$");
    private static final Pattern MODE_LINE = Pattern.compile("^\\s*switchport mode\\s+(access|trunk)\\s*$");
    private static final Pattern PORT_SECURITY_MAX_LINE = Pattern.compile("^\\s*switchport port-security maximum\\s+(\\d+)\\s*$");

    public List<SwitchPortConfig> parse(String rawConfig) {
        List<SwitchPortConfig> ports = new ArrayList<>();
        if (rawConfig == null || rawConfig.isBlank()) {
            return ports;
        }

        String[] lines = rawConfig.split("\\R");
        SwitchPortConfig.SwitchPortConfigBuilder current = null;

        for (String line : lines) {
            Matcher interfaceMatcher = INTERFACE_LINE.matcher(line.trim());

            if (interfaceMatcher.matches()) {
                if (current != null) {
                    ports.add(current.build());
                }
                current = SwitchPortConfig.builder()
                        .interfaceName(interfaceMatcher.group(1))
                        .mode(SwitchPortConfig.PortMode.UNKNOWN)
                        .administrativelyDown(false)
                        .portSecurityEnabled(false)
                        .dot1xEnabled(false)
                        .macAuthenticationBypassEnabled(false)
                        .spanningTreePortfastEnabled(false)
                        .dhcpSnoopingTrusted(false);
                continue;
            }

            if (current == null) {
                // linha fora de qualquer bloco "interface" — ignorada (ex: hostname, vlan database)
                continue;
            }

            if (line.trim().equals("!")) {
                // fim do bloco da interface atual
                ports.add(current.build());
                current = null;
                continue;
            }

            applyLine(current, line);
        }

        if (current != null) {
            ports.add(current.build());
        }

        return ports;
    }

    private void applyLine(SwitchPortConfig.SwitchPortConfigBuilder builder, String line) {
        String trimmed = line.trim();

        Matcher description = DESCRIPTION_LINE.matcher(line);
        if (description.matches()) {
            builder.description(description.group(1).trim());
            return;
        }

        Matcher mode = MODE_LINE.matcher(line);
        if (mode.matches()) {
            builder.mode("access".equals(mode.group(1))
                    ? SwitchPortConfig.PortMode.ACCESS
                    : SwitchPortConfig.PortMode.TRUNK);
            return;
        }

        Matcher accessVlan = ACCESS_VLAN_LINE.matcher(line);
        if (accessVlan.matches()) {
            builder.accessVlan(Integer.parseInt(accessVlan.group(1)));
            return;
        }

        Matcher portSecurityMax = PORT_SECURITY_MAX_LINE.matcher(line);
        if (portSecurityMax.matches()) {
            builder.portSecurityMaxMacAddresses(Integer.parseInt(portSecurityMax.group(1)));
            return;
        }

        if (trimmed.equals("shutdown")) {
            builder.administrativelyDown(true);
            return;
        }

        if (trimmed.startsWith("switchport port-security")) {
            builder.portSecurityEnabled(true);
            return;
        }

        if (trimmed.equals("dot1x pae authenticator") || trimmed.equals("authentication port-control auto")) {
            builder.dot1xEnabled(true);
            return;
        }

        if (trimmed.equals("mab")) {
            builder.macAuthenticationBypassEnabled(true);
            return;
        }

        if (trimmed.startsWith("spanning-tree portfast")) {
            builder.spanningTreePortfastEnabled(true);
            return;
        }

        if (trimmed.equals("ip dhcp snooping trust")) {
            builder.dhcpSnoopingTrusted(true);
        }
    }
}
