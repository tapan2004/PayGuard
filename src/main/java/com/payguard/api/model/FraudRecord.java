package com.payguard.api.model;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "fraud_records")
public class FraudRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String merchantId;
    private String userId;
    private BigDecimal totalAmount;
    private String decision;
    private LocalDateTime createdAt;

    @PrePersist
    protected void oncreate(){
        createdAt=LocalDateTime.now();
    }
}
