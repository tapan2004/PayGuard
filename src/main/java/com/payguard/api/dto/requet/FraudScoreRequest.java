package com.payguard.api.dto.requet;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class FraudScoreRequest {
    private String merchantId;
    private String userId;
    private BigDecimal amount; // in dollars/cents, e.g. 50.00
    private String cardCountry; // e.g. "US"
    private String userCountry; // e.g. "US"
    private String deviceFingerprint;
}
