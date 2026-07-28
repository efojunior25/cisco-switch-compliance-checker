package com.efojunior.ciscocompliance.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SwitchDevice {

    private String id;
    private String hostname;
    private String managementIp;
    private String serialNumber;
    private String softwareVersion;
    private String site;
    private ReachabilityStatus reachabilityStatus;

    public enum ReachabilityStatus {
        REACHABLE,
        UNREACHABLE
    }
}
