package com.payguard.api.notification.service;

public interface NotificationSender {
    String sendSms(String toPhoneNumber, String message);
    void sendEmail(String toEmail, String subject, String body);
}
