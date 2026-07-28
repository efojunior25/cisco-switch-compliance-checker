package com.efojunior.ciscocompliance.service;

import com.efojunior.ciscocompliance.dto.ComplianceReportResponse;
import com.efojunior.ciscocompliance.model.ComplianceViolation;
import com.efojunior.ciscocompliance.model.SwitchDevice;
import com.efojunior.ciscocompliance.model.SwitchPortConfig;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Orquestra o fluxo completo: busca o dispositivo e sua config bruta no
 * "Cisco DNA Center" (mock), faz o parsing e roda o motor de regras.
 */
@Service
public class ComplianceCheckService {

    private final MockCiscoDnaClient dnaClient;
    private final IosConfigParser parser;
    private final ComplianceRuleEngine ruleEngine;

    public ComplianceCheckService(MockCiscoDnaClient dnaClient, IosConfigParser parser, ComplianceRuleEngine ruleEngine) {
        this.dnaClient = dnaClient;
        this.parser = parser;
        this.ruleEngine = ruleEngine;
    }

    public ComplianceReportResponse checkDevice(String deviceId) {
        SwitchDevice device = dnaClient.findDevice(deviceId)
                .orElseThrow(() -> new NoSuchElementException("Dispositivo não encontrado: " + deviceId));

        String rawConfig = dnaClient.getRawConfig(deviceId);
        List<SwitchPortConfig> ports = parser.parse(rawConfig);
        List<ComplianceViolation> violations = ruleEngine.evaluate(ports);

        return ComplianceReportResponse.builder()
                .deviceId(device.getId())
                .hostname(device.getHostname())
                .totalPortsAnalyzed(ports.size())
                .compliant(violations.isEmpty())
                .violations(violations)
                .build();
    }
}
