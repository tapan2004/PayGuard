package com.payguard.api.notification.config;

import com.payguard.api.notification.service.NotificationSender;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!prod")
public class ConsoleNotificationSender implements NotificationSender {
    @Override
    public String sendSms(String toPhoneNumber, String message) {
        System.out.println("\n[SIMULATED SMS SENT TO " + toPhoneNumber + "]:");
        System.out.println(message + "\n");
        return toPhoneNumber;
    }

    @Override
    public void sendEmail(String toEmail, String subject, String body) {
        System.out.println("\n[SIMULATED EMAIL SENT TO " + toEmail + "]:");
        System.out.println("Subject: " + subject);
        System.out.println("Body: " + body + "\n");
    }
}
