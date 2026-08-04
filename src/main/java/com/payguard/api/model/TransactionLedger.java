package com.payguard.api.model;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "transaction_ledger")
public class TransactionLedger {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String stripePaymentIntentId;
    
    // Razorpay Fields
    private String razorpayOrderId;
    private String razorpayPaymentId;
    
    private String merchantId;
    private String userId;
    private BigDecimal amount;
    private String currency;

    private String status; // PENDING, SUCCESS, DECLINED, FAILED, REFUNDED
    private BigDecimal fraudRiskScore;
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
