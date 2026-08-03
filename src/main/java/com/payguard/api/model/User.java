package com.payguard.api.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.UUID;

@Entity
@Table(name = "users")
@Data
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;
    @Column(nullable = false)
    private String password; // Will be stored encrypted
    private String email;
    private String merchantId;
    private String role; // e.g., ROLE_MERCHANT, ROLE_ADMIN

    public void generateMerchantId() {
        if (this.merchantId == null) {
            this.merchantId = "mct_" + UUID.randomUUID().toString().substring(0, 8);
        }
    }
}
