package com.payguard.api.repository;

import com.payguard.api.model.TransactionLedger;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface TransactionLedgerRepository extends JpaRepository<TransactionLedger, Long> {
    Optional<TransactionLedger> findByStripePaymentIntentId(String stripePaymentIntentId);
    
    // Finder for Razorpay Order ID
    Optional<TransactionLedger> findByRazorpayOrderId(String razorpayOrderId);

    // 1. Transaction velocity
    long countByUserIdAndCreatedAtAfter(String userId, LocalDateTime time);

    // 2. Failed transactions
    long countByUserIdAndStatusAndCreatedAtAfter(String userId, String status, LocalDateTime time);

    // 3. User average successful transaction amount
    @Query("SELECT COALESCE(AVG(t.amount), 0) FROM TransactionLedger t WHERE t.userId = :userId AND t.status = 'SUCCESS'")
    BigDecimal getAverageAmountByUserId(@Param("userId") String userId);

    // 4. Count successful transactions with a specific merchant
    long countByUserIdAndMerchantIdAndStatus(String userId, String merchantId, String status);

    // 5. Find first transaction for a user to calculate device age
    @Query("SELECT MIN(t.createdAt) FROM TransactionLedger t WHERE t.userId = :userId")
    Optional<LocalDateTime> getFirstTransactionTime(@Param("userId") String userId);
}
