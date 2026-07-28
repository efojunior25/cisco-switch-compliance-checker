package com.efojunior.ciscocompliance.service;

import com.efojunior.ciscocompliance.model.SwitchDevice;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * Simula um cliente da API do Cisco DNA Center (ou plataforma equivalente de
 * gestão de rede): expõe inventário de switches por site e a configuração
 * bruta ("show running-config") de cada um.
 *
 * Numa integração real isso faria chamadas HTTP autenticadas contra a API da
 * plataforma. Aqui, pra fins de estudo/portfólio, os dados vêm de arquivos de
 * config de exemplo em src/main/resources/sample-configs.
 */
@Component
public class MockCiscoDnaClient {

    private static final Map<String, SwitchDevice> DEVICES = Map.of(
            "sw-dc-natal-01", SwitchDevice.builder()
                    .id("sw-dc-natal-01")
                    .hostname("SW-DC-NATAL-01")
                    .managementIp("10.10.1.2")
                    .serialNumber("FCW2214L0K1")
                    .softwareVersion("17.9.4a")
                    .site("CD-Natal")
                    .reachabilityStatus(SwitchDevice.ReachabilityStatus.REACHABLE)
                    .build(),
            "sw-dc-recife-03", SwitchDevice.builder()
                    .id("sw-dc-recife-03")
                    .hostname("SW-DC-RECIFE-03")
                    .managementIp("10.20.3.4")
                    .serialNumber("FCW2318M2Z9")
                    .softwareVersion("17.6.1")
                    .site("CD-Recife")
                    .reachabilityStatus(SwitchDevice.ReachabilityStatus.REACHABLE)
                    .build()
    );

    private static final Map<String, String> CONFIG_FILE_BY_DEVICE_ID = Map.of(
            "sw-dc-natal-01", "sample-configs/dc-natal-01.txt",
            "sw-dc-recife-03", "sample-configs/dc-recife-03.txt"
    );

    public List<SwitchDevice> listDevicesBySite(String site) {
        return DEVICES.values().stream()
                .filter(device -> site == null || site.isBlank() || device.getSite().equalsIgnoreCase(site))
                .toList();
    }

    public Optional<SwitchDevice> findDevice(String deviceId) {
        return Optional.ofNullable(DEVICES.get(deviceId));
    }

    public String getRawConfig(String deviceId) {
        String resourcePath = CONFIG_FILE_BY_DEVICE_ID.get(deviceId);
        if (resourcePath == null) {
            throw new NoSuchElementException("Dispositivo não encontrado: " + deviceId);
        }
        try (InputStream inputStream = new ClassPathResource(resourcePath).getInputStream()) {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Falha ao ler config de exemplo para " + deviceId, e);
        }
    }
}
