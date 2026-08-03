package com.payguard.api.service;

public interface NotificationSender {
    void sendSms(String toPhoneNumber, String message);
    void sendEmail(String toEmail, String subject, String body);
}
