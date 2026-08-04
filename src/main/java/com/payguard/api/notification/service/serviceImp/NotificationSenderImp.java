package com.payguard.api.notification.service.serviceImp;

import com.payguard.api.notification.service.NotificationSender;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@Profile("prod") // Active ONLY when spring.profiles.active=prod
@RequiredArgsConstructor
public class NotificationSenderImp implements NotificationSender {
    private final JavaMailSender mailSender;

    @Value("${twilio.account-sid}")
    private String twilioSid;

    @Value("${twilio.auth-token}")
    private String twilioToken;

    @Value("${twilio.phone-number}")
    private String twilioPhoneNumber;

    @Value("${spring.datasource.username}")
    private String mailFrom;

    @PostConstruct
    public void initTwilio() {
        Twilio.init(twilioSid, twilioToken);
        System.out.println("Twilio SMS Sender initialized.");
    }

    @Override
    public String sendSms(String toPhoneNumber, String messageBody) {
        try {
            Message message = Message.creator(
                    new PhoneNumber(toPhoneNumber),   // To
                    new PhoneNumber(twilioPhoneNumber), // From
                    messageBody                         // Message body
            ).create();
            System.out.println("SMS Sent Successfully! Message SID: " + message.getSid() +" : "+ messageBody);
        } catch (Exception e) {
            System.err.println("Failed to send SMS : " + e.getMessage());
        }
        return toPhoneNumber;
    }

    @Override
    public void sendEmail(String toEmail, String subject, String body) {
        try {
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setFrom(mailFrom);
            mailMessage.setTo(toEmail);
            mailMessage.setSubject(subject);
            mailMessage.setText(body);
            mailSender.send(mailMessage);
            System.out.println("Real Email dispatched successfully to " + toEmail);
        } catch (Exception e) {
            System.err.println("Failed to send real Email via SMTP: " + e.getMessage());
        }
    }
}