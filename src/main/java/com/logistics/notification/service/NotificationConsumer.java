package com.logistics.notification.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.logistics.notification.controller.ConfigController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class NotificationConsumer {

    @Autowired
    private EmailService emailService;

    @Autowired
    private ConfigController configController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // This must match the queue name defined in the Core Service
    @RabbitListener(queues = "notification_queue")
    public void consumeMessage(String message) {
        System.out.println("Received raw message from Core Service via RabbitMQ: " + message);
        
        try {
            // Parse the JSON message
            Map<String, Object> payload = objectMapper.readValue(message, Map.class);
            
            String to = (String) payload.get("to");
            String subject = (String) payload.get("subject");
            String body = (String) payload.get("body");
            String type = (String) payload.get("type"); // EMAIL, WHATSAPP, or BOTH
            String templateName = (String) payload.get("template");
            Map<String, Object> model = (Map<String, Object>) payload.get("model");

            // Fetch current settings from Admin Command Center (ConfigController)
            Map<String, Object> currentConfig = configController.getConfig();
            boolean emailEnabled = (Boolean) currentConfig.get("emailEnabled");
            
            // Check if we should send an email
            if (emailEnabled && (type == null || type.contains("EMAIL") || type.equals("BOTH"))) {
                if (to != null && subject != null) {
                    if (templateName != null) {
                        System.out.println("Email master switch is ON. Dispatching Smart Template email to: " + to);
                        emailService.sendTemplateEmail(to, subject, templateName, model);
                    } else if (body != null) {
                        System.out.println("Email master switch is ON. Dispatching plain-text email to: " + to);
                        emailService.sendSimpleEmail(to, subject, body);
                    }
                }
            } else if (!emailEnabled) {
                System.out.println("Email master switch is OFF. Skipping email dispatch to: " + to);
            }

        } catch (Exception e) {
            System.err.println("Failed to process RabbitMQ message: " + e.getMessage());
        }
    }
}
