package com.payguard.api.notification.controller;

import com.payguard.api.notification.service.NotificationSender;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sms")
@RequiredArgsConstructor
public class SmsController {

    private final NotificationSender notificationSender;

    @PostMapping("/send")
    public String sendSms(@RequestParam String to, @RequestParam String message) {
        return notificationSender.sendSms(to, message);
    }
}
