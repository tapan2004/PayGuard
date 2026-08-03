package com.payguard.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class ChargeResponse {
    private String status; //SUCCESS, BLOCK, FAILED
    private String transactionId;
    private BigDecimal riskScore;
    private String message;
}
