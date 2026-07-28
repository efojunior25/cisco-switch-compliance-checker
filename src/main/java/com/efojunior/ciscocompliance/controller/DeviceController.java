package com.efojunior.ciscocompliance.controller;

import com.efojunior.ciscocompliance.model.SwitchDevice;
import com.efojunior.ciscocompliance.service.MockCiscoDnaClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class DeviceController {

    private final MockCiscoDnaClient dnaClient;

    public DeviceController(MockCiscoDnaClient dnaClient) {
        this.dnaClient = dnaClient;
    }

    @GetMapping("/api/devices")
    public List<SwitchDevice> listDevices(@RequestParam(required = false) String site) {
        return dnaClient.listDevicesBySite(site);
    }
}
