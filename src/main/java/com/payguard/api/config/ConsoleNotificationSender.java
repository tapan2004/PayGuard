package com.payguard.api.config;

import com.payguard.api.service.NotificationSender;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!prod")
public class ConsoleNotificationSender implements NotificationSender {
    @Override
    public void sendSms(String toPhoneNumber, String message) {
        System.out.println("\n[SIMULATED SMS SENT TO " + toPhoneNumber + "]:");
        System.out.println(message + "\n");
    }

    @Override
    public void sendEmail(String toEmail, String subject, String body) {
        System.out.println("\n[SIMULATED EMAIL SENT TO " + toEmail + "]:");
        System.out.println("Subject: " + subject);
        System.out.println("Body: " + body + "\n");
    }
}
