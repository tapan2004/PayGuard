package com.payguard.api.payment.service.serviceImp;

import com.payguard.api.model.TransactionLedger;
import com.payguard.api.payment.dto.request.FraudScoreRequest;
import com.payguard.api.payment.dto.request.OrderRequest;
import com.payguard.api.payment.dto.response.FraudScoreResponse;
import com.payguard.api.payment.dto.response.OrderResponse;
import com.payguard.api.payment.service.RazorpayPaymentService;
import com.payguard.api.repository.TransactionLedgerRepository;
import com.payguard.api.service.FraudScoringService;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RazorpayPaymentServiceImp implements RazorpayPaymentService {

    private final TransactionLedgerRepository ledgerRepository;
    private final FraudScoringService fraudService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${razorpay.key.id:rzp_test_mockKeyId}")
    private String keyId;

    @Value("${razorpay.key.secret:mockKeySecret}")
    private String keySecret;

    private static final String TOPIC_PAYMENT_SUCCESS = "payment.transaction.completed";
    private static final String TOPIC_PAYMENT_FAILED = "payment.transaction.failed";

    @Override
    public OrderResponse createOrder(OrderRequest request) {
        // 1. Convert to Fraud request and get Risk Score check
        FraudScoreRequest fraudRequest = new FraudScoreRequest();
        fraudRequest.setMerchantId(request.getMerchantId());
        fraudRequest.setUserId(request.getUserId());
        fraudRequest.setAmount(request.getAmount());
        fraudRequest.setCardCountry(request.getCardCountry());
        fraudRequest.setUserCountry(request.getUserCountry());
        fraudRequest.setDeviceFingerprint(request.getDeviceFingerprint());

        FraudScoreResponse fraudResponse = fraudService.evaluateTransaction(fraudRequest);

        // 2. Act on Fraud Score decision
        if ("BLOCKED".equalsIgnoreCase(fraudResponse.getDecision())) {
            // Save immediately as DECLINED
            TransactionLedger ledger = new TransactionLedger();
            ledger.setMerchantId(request.getMerchantId());
            ledger.setUserId(request.getUserId());
            ledger.setAmount(request.getAmount());
            ledger.setCurrency(request.getCurrency());
            ledger.setStatus("DECLINED");
            ledger.setFraudRiskScore(fraudResponse.getRiskScore());
            ledgerRepository.save(ledger);

            // Produce Kafka failure message
            publishToKafka(TOPIC_PAYMENT_FAILED, ledger, null);

            throw new RuntimeException("Transaction blocked by AI Fraud Detection Engine. Risk Score: " + fraudResponse.getRiskScore());
        }

        try {
            // 3. Create Order on Razorpay
            RazorpayClient razorpayClient = new RazorpayClient(keyId, keySecret);
            JSONObject orderParams = new JSONObject();
            // Razorpay expects amount in paisa (Rupees * 100)
            int amountInPaisa = request.getAmount().multiply(new BigDecimal(100)).intValue();
            orderParams.put("amount", amountInPaisa);
            orderParams.put("currency", request.getCurrency());
            orderParams.put("receipt", "rcpt_" + System.currentTimeMillis());

            Order order = razorpayClient.orders.create(orderParams);
            String orderId = order.get("id");

            // 4. Save PENDING transaction to DB
            TransactionLedger ledger = new TransactionLedger();
            ledger.setRazorpayOrderId(orderId);
            ledger.setMerchantId(request.getMerchantId());
            ledger.setUserId(request.getUserId());
            ledger.setAmount(request.getAmount());
            ledger.setCurrency(request.getCurrency());
            ledger.setStatus("PENDING");
            ledger.setFraudRiskScore(fraudResponse.getRiskScore());
            ledgerRepository.save(ledger);

            return new OrderResponse(orderId, request.getAmount(), request.getCurrency(), keyId);

        } catch (Exception e) {
            throw new RuntimeException("Failed to initiate Razorpay order: " + e.getMessage(), e);
        }
    }

    @Override
    public void completePayment(String paymentId, String orderId) {
        // Fetch ledger entry by Razorpay Order ID
        TransactionLedger transactionLedger = ledgerRepository.findByRazorpayOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Transaction not found for Order ID: " + orderId));

        transactionLedger.setRazorpayPaymentId(paymentId);
        transactionLedger.setStatus("SUCCESS");
        ledgerRepository.save(transactionLedger);

        // Publish success event to Kafka
        publishToKafka(TOPIC_PAYMENT_SUCCESS, transactionLedger, paymentId);
    }

    private void publishToKafka(String topic, TransactionLedger ledger, String paymentId) {
        Map<String, Object> event = Map.of(
                "userId", ledger.getUserId(),
                "amount", ledger.getAmount(),
                "stripeId", paymentId != null ? paymentId : "N/A", // Map Razorpay ID to payload schema
                "merchantId", ledger.getMerchantId(),
                "orderId", ledger.getRazorpayOrderId() != null ? ledger.getRazorpayOrderId() : "N/A"
        );
        kafkaTemplate.send(topic, ledger.getUserId(), event);
    }
}
