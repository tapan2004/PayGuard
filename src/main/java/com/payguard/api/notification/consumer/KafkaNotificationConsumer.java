package com.payguard.api.notification.consumer;

import com.payguard.api.notification.service.NotificationSender;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class KafkaNotificationConsumer {
    private final NotificationSender sender;

    // 1. Listen for successful payment transactions
    @KafkaListener(topics = "payment.transaction.completed", groupId = "notification-group")
    public void consumePaymentSuccess(Map<String, Object> message) {
        String userId = String.valueOf(message.get("userId"));
        Object amount = message.get("Amount");
        String stripeId = String.valueOf(message.get("StripeId"));

        String email = "user_" + userId + "@test.com";
        String subject = "Payment process Successfully";
        String body = "Dear Customer, your payment of $" + amount + "was completed. Transaction Ref: " + stripeId;
        sender.sendEmail(email, subject, body); // Automatically calls console or real sender based on profile
    }

    // 2. Listen for real-time high fraud warnings
    public void consumerFraudAlert(Map<String, Object> message) {
        String userId = String.valueOf(message.get("userId"));
        Object riskScore = message.get("riskScore");
        Object amount = message.get("Amount");

        String phoneNumber = "+15512344567";
        String smsMessage = "ALERT: Transaction of $" + amount + "for user ID " + userId + "was BLOCKED. High fraud risk score:" + riskScore;
        sender.sendSms(phoneNumber, smsMessage); // Automatically calls console or real sender based on profile
    }
}
