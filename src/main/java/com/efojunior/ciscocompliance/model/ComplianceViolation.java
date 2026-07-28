package com.efojunior.ciscocompliance.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplianceViolation {

    private String interfaceName;
    private String ruleName;
    private Severity severity;
    private String message;

    public enum Severity {
        LOW,
        MEDIUM,
        HIGH
    }
}
