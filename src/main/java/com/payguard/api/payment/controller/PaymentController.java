package com.payguard.api.payment.controller;

import com.payguard.api.model.TransactionLedger;
import com.payguard.api.payment.dto.request.OrderRequest;
import com.payguard.api.payment.dto.request.PaymentVerificationRequest;
import com.payguard.api.payment.dto.response.OrderResponse;
import com.payguard.api.payment.dto.response.PaymentVerificationResponse;
import com.payguard.api.payment.service.RazorpayPaymentService;
import com.payguard.api.repository.TransactionLedgerRepository;
import com.razorpay.Utils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Allows connection from React Frontend
public class PaymentController {

    private final RazorpayPaymentService paymentService;
    private final TransactionLedgerRepository ledgerRepository;

    @Value("${razorpay.key.secret:mockKeySecret}")
    private String keySecret;

    // 1. Create a Razorpay Order
    @PostMapping("/order")
    public ResponseEntity<?> createOrder(@RequestBody OrderRequest request) {
        try {
            OrderResponse response = paymentService.createOrder(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // 2. Verify Razorpay Payment Signature
    @PostMapping("/verify")
    public ResponseEntity<PaymentVerificationResponse> verifyPayment(@RequestBody PaymentVerificationRequest request) {
        try {
            // Verify signature using Razorpay utility
            String signatureData = request.getRazorpayOrderId() + "|" + request.getRazorpayPaymentId();
            boolean isValid = Utils.verifySignature(signatureData, request.getRazorpaySignature(), keySecret);

            if (isValid) {
                paymentService.completePayment(request.getRazorpayPaymentId(), request.getRazorpayOrderId());
                
                // Get risk score audits
                TransactionLedger ledger = ledgerRepository.findByRazorpayOrderId(request.getRazorpayOrderId())
                        .orElseThrow(() -> new RuntimeException("Ledger transaction not found"));

                return ResponseEntity.ok(new PaymentVerificationResponse(
                        "SUCCESS",
                        ledger.getFraudRiskScore(),
                        "Payment verified and marked successful."
                ));
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new PaymentVerificationResponse("FAILED", BigDecimal.ZERO, "Invalid signature."));
            }

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new PaymentVerificationResponse("FAILED", BigDecimal.ZERO, "Verification failed: " + e.getMessage()));
        }
    }
}
