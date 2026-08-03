package com.payguard.api.service.serviceImp;

import com.payguard.api.service.NotificationSender;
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
    private String twilioFromPhone;

    @Value("${spring.datasource.username}")
    private String mailFrom;

    @PostConstruct
    public void initTwilio() {
        Twilio.init(twilioSid, twilioToken);
        System.out.println("Twilio SMS Sender initialized.");
    }

    @Override
    public void sendSms(String toPhoneNumber, String text) {
        try {
            Message message = Message.creator(new PhoneNumber(toPhoneNumber), new PhoneNumber(twilioFromPhone), text).create();
            System.out.println("Real SMS dispatched successfully. SID: " + message.getSid());
        } catch (Exception e) {
            System.err.println("Failed to send real SMS via Twilio: " + e.getMessage());
        }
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