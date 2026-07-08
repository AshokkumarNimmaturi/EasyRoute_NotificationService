package com.logistics.notification.controller;

import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications/config")
public class ConfigController {

    // In a real app, this would be backed by a DB table like 'notification_settings'
    private boolean emailEnabled = true;
    private boolean whatsappEnabled = true;
    private String frequency = "REALTIME"; // REALTIME, HOURLY, DAILY

    @GetMapping
    public Map<String, Object> getConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("emailEnabled", emailEnabled);
        config.put("whatsappEnabled", whatsappEnabled);
        config.put("frequency", frequency);
        config.put("status", "UP");
        return config;
    }

    @PutMapping
    public Map<String, Object> updateConfig(@RequestBody Map<String, Object> payload) {
        if (payload.containsKey("emailEnabled")) {
            emailEnabled = (Boolean) payload.get("emailEnabled");
        }
        if (payload.containsKey("whatsappEnabled")) {
            whatsappEnabled = (Boolean) payload.get("whatsappEnabled");
        }
        if (payload.containsKey("frequency")) {
            frequency = (String) payload.get("frequency");
        }
        
        return getConfig();
    }
}
