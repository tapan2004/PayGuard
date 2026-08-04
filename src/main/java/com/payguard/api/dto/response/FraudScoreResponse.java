package com.payguard.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FraudScoreResponse {
    private String orderId;       // Razorpay Order ID (e.g. order_DBs41a)
    private BigDecimal amount;    // In Rupees
    private String currency;
    private String razorpayKeyId; // Frontend needs this key to load the SDK
}
