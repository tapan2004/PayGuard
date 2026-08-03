package com.payguard.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FraudScoreResponse {
    private boolean flagged;
    private BigDecimal riskScore;
    private String decision; // APPROVED, FLAGGED, BLOCKED
}
