package com.payguard.api.dto.request;

import lombok.Data;

import java.math.BigDecimal;
@Data
public class FraudScoreRequest {
    private String merchantId;
    private String userId;
    private BigDecimal amount;
    private String cardCountry;
    private String userCountry;
    private String deviceFingerprint;
}
