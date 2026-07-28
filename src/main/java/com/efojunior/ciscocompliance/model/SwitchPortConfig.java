package com.efojunior.ciscocompliance.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Representa a configuração de uma única interface, extraída do texto bruto
 * de um "show running-config" de um switch Cisco IOS.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SwitchPortConfig {

    private String interfaceName;
    private String description;
    private PortMode mode;
    private Integer accessVlan;
    private boolean administrativelyDown;
    private boolean portSecurityEnabled;
    private Integer portSecurityMaxMacAddresses;
    private boolean dot1xEnabled;
    private boolean macAuthenticationBypassEnabled;
    private boolean spanningTreePortfastEnabled;
    private boolean dhcpSnoopingTrusted;

    public enum PortMode {
        ACCESS,
        TRUNK,
        UNKNOWN
    }
}
