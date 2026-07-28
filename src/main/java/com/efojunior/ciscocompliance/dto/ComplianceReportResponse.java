package com.efojunior.ciscocompliance.dto;

import com.efojunior.ciscocompliance.model.ComplianceViolation;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ComplianceReportResponse {

    private String deviceId;
    private String hostname;
    private int totalPortsAnalyzed;
    private boolean compliant;
    private List<ComplianceViolation> violations;
}
