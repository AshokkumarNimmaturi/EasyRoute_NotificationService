package com.logistics.notification.service;

import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import java.util.Map;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public void sendSimpleEmail(String to, String subject, String textBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            
            // Convert plain text newlines to HTML line breaks
            String htmlBody = textBody.replace("\n", "<br>");
            
            // Create a colourful HTML template with EasyRoute branding
            String htmlTemplate = "<div style=\"font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; border: 1px solid #e0e0e0; border-radius: 8px; overflow: hidden; box-shadow: 0 4px 6px rgba(0,0,0,0.1);\">"
                    + "<div style=\"background: linear-gradient(135deg, #07192b 0%, #163e63 100%); padding: 25px; text-align: center; border-bottom: 3px solid #f59e0b;\">"
                    + "<h1 style=\"color: #ffffff; margin: 0; font-size: 28px; letter-spacing: 1px;\">Easy<span style=\"color: #fbbf24;\">Route</span></h1>"
                    + "<div style=\"color: #cbd5e1; font-size: 11px; letter-spacing: 2px; text-transform: uppercase; margin-top: 4px;\">Enterprise Logistics</div>"
                    + "</div>"
                    + "<div style=\"padding: 30px; background-color: #ffffff; color: #444444; line-height: 1.6; font-size: 16px;\">"
                    + htmlBody
                    + "</div>"
                    + "<div style=\"background-color: #f8f9fa; padding: 20px; text-align: center; font-size: 13px; color: #777777; border-top: 1px solid #eeeeee;\">"
                    + "<p style=\"margin: 0;\">Need help? Contact our support team at support@easyroute.com</p>"
                    + "<p style=\"margin: 5px 0 0 0;\">&copy; 2026 EasyRoute Logistics. All rights reserved.</p>"
                    + "</div>"
                    + "</div>";

            helper.setText(htmlTemplate, true);
            mailSender.send(message);
            System.out.println("Colourful HTML email successfully sent to: " + to);
        } catch (Exception e) {
            System.err.println("Failed to send HTML email to " + to + ". Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void sendTemplateEmail(String to, String subject, String templateName, Map<String, Object> model) {
        try {
            Context context = new Context();
            if (model != null) {
                context.setVariables(model);
            }
            
            String htmlContent = templateEngine.process(templateName, context);
            
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            System.out.println("Thymeleaf template email '" + templateName + "' successfully sent to: " + to);
        } catch (Exception e) {
            System.err.println("Failed to send Thymeleaf template email to " + to + ". Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
