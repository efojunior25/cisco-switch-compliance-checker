package com.efojunior.ciscocompliance.controller;

import com.efojunior.ciscocompliance.dto.ComplianceReportResponse;
import com.efojunior.ciscocompliance.service.ComplianceCheckService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.NoSuchElementException;

@RestController
public class ComplianceController {

    private final ComplianceCheckService complianceCheckService;

    public ComplianceController(ComplianceCheckService complianceCheckService) {
        this.complianceCheckService = complianceCheckService;
    }

    @GetMapping("/api/devices/{deviceId}/compliance")
    public ResponseEntity<ComplianceReportResponse> checkCompliance(@PathVariable String deviceId) {
        try {
            return ResponseEntity.ok(complianceCheckService.checkDevice(deviceId));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
