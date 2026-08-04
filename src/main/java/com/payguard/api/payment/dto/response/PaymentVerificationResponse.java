package com.payguard.api.payment.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class PaymentVerificationResponse {
    private String status;
    private BigDecimal riskScore;
    private String message;
}
