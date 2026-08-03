package com.payguard.api.dto.requet;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ChargeRequest {
    private String merchantId;
    private String userId;
    private BigDecimal amount;
    private String currency;
    private String cardToken; // visa,rupay
    private String cardCountry;
    private String userCountry;
    private String deviceFingerprint;
}
