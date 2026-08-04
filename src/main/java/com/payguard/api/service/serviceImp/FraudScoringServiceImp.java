package com.payguard.api.service.serviceImp;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtException;
import ai.onnxruntime.OrtSession;
import com.payguard.api.payment.dto.request.FraudScoreRequest;
import com.payguard.api.payment.dto.response.FraudScoreResponse;
import com.payguard.api.model.FraudRecord;
import com.payguard.api.repository.FraudRecordRepository;
import com.payguard.api.repository.TransactionLedgerRepository;
import com.payguard.api.service.FraudScoringService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.FloatBuffer;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FraudScoringServiceImp implements FraudScoringService {

    private final FraudRecordRepository fraudRecordRepository;
    private final TransactionLedgerRepository ledgerRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    private static final String TOPIC_FRAUD_ALERTS = "fraud.alert.high";

    private OrtEnvironment env;
    private OrtSession session;

    @Value("${model.path:model/fraud_model.onnx}")
    private String modelPath;

    @PostConstruct
    public void init() throws Exception {
        this.env = OrtEnvironment.getEnvironment();
        ClassPathResource resource = new ClassPathResource(modelPath);
        try (InputStream is = resource.getInputStream()) {
            byte[] modelBytes = is.readAllBytes();
            this.session = env.createSession(modelBytes);
        }
        System.out.println("ONNX Fraud Model successfully loaded into memory!");
    }

    @Override
    public FraudScoreResponse evaluateTransaction(FraudScoreRequest request) {
        try {
            String userId = request.getUserId();
            float amountInCents = request.getAmount().multiply(new BigDecimal(100)).floatValue();
            LocalDateTime now = LocalDateTime.now();

            // 1. Calculate features from Postgres ledger history
            BigDecimal avgAmount = ledgerRepository.getAverageAmountByUserId(userId);
            float userAvgAmount = avgAmount.compareTo(BigDecimal.ZERO) > 0 
                ? avgAmount.multiply(new BigDecimal(100)).floatValue() 
                : amountInCents;

            float amountDeviation = amountInCents - userAvgAmount;
            
            float txVelocity1h = (float) ledgerRepository.countByUserIdAndCreatedAtAfter(userId, now.minusHours(1));
            float txVelocity24h = (float) ledgerRepository.countByUserIdAndCreatedAtAfter(userId, now.minusDays(1));
            
            long successfulTxWithMerchant = ledgerRepository.countByUserIdAndMerchantIdAndStatus(userId, request.getMerchantId(), "SUCCESS");
            float isNewMerchant = successfulTxWithMerchant > 0 ? 0.0f : 1.0f;

            float countryMismatch = request.getCardCountry().equalsIgnoreCase(request.getUserCountry()) ? 0.0f : 1.0f;

            Optional<LocalDateTime> firstTxTime = ledgerRepository.getFirstTransactionTime(userId);
            float deviceFingerprintAge = firstTxTime.map(time -> (float) ChronoUnit.DAYS.between(time, now)).orElse(30.0f);

            float failedAttempts24h = (float) ledgerRepository.countByUserIdAndStatusAndCreatedAtAfter(userId, "FAILED", now.minusDays(1));

            // Time features
            float hourOfDay = (float) now.getHour();
            float dayOfWeek = (float) now.getDayOfWeek().getValue() - 1;
            float merchantCategory = 0.0f;

            // 2. Assemble 12 float features in ONNX input order
            float[] features = new float[] {
                amountInCents,
                hourOfDay,
                dayOfWeek,
                merchantCategory,
                userAvgAmount,
                amountDeviation,
                txVelocity1h,
                txVelocity24h,
                isNewMerchant,
                countryMismatch,
                deviceFingerprintAge,
                failedAttempts24h
            };

            // 3. Run ONNX Inference
            long[] shape = new long[]{1, 12};
            FloatBuffer buffer = FloatBuffer.wrap(features);
            float riskScoreValue = 0.0f;

            try (OnnxTensor inputTensor = OnnxTensor.createTensor(env, buffer, shape)) {
                try (OrtSession.Result results = session.run(Collections.singletonMap("float_input", inputTensor))) {
                    Object outputObj = results.get(1).getValue();
                    if (outputObj instanceof float[][]) {
                        float[][] outputProbas = (float[][]) outputObj;
                        riskScoreValue = outputProbas[0][1];
                    } else if (outputObj instanceof java.util.List) {
                        java.util.List<?> list = (java.util.List<?>) outputObj;
                        if (!list.isEmpty() && list.get(0) instanceof Map) {
                            Map<?, ?> probaMap = (Map<?, ?>) list.get(0);
                            riskScoreValue = ((Number) probaMap.get(1L)).floatValue();
                        }
                    } else {
                        float[][] outputProbas = (float[][]) results.get(0).getValue();
                        riskScoreValue = outputProbas[0][0];
                    }
                }
            }

            BigDecimal riskScore = BigDecimal.valueOf(riskScoreValue).setScale(4, RoundingMode.HALF_UP);
            String decision = riskScore.compareTo(new BigDecimal("0.75")) >= 0 ? "BLOCKED" : "APPROVED";

            // 4. Save transaction check records to PostgreSQL
            FraudRecord fraudRecord = new FraudRecord();
            fraudRecord.setMerchantId(request.getMerchantId());
            fraudRecord.setUserId(request.getUserId());
            fraudRecord.setTotalAmount(request.getAmount());
            fraudRecord.setDecision(decision);
            fraudRecordRepository.save(fraudRecord);

            // 5. Produce Kafka alert if blocked
            if ("BLOCKED".equals(decision)) {
                Map<String, Object> payload = Map.of(
                    "userId", request.getUserId(),
                    "totalAmount", request.getAmount(),
                    "riskScore", riskScore
                );
                kafkaTemplate.send(TOPIC_FRAUD_ALERTS, request.getUserId(), payload);
            }

            return new FraudScoreResponse(riskScore, decision);

        } catch (Exception e) {
            e.printStackTrace();
            return new FraudScoreResponse(BigDecimal.ZERO, "APPROVED");
        }
    }

    @PreDestroy
    public void tearDown() throws OrtException {
        if (session != null) {
            session.close();
        }
        if (env != null) {
            env.close();
        }
    }
}
