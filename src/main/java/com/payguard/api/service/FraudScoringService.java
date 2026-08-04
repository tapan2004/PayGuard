package com.payguard.api.service;

import com.payguard.api.payment.dto.request.FraudScoreRequest;
import com.payguard.api.payment.dto.response.FraudScoreResponse;

public interface FraudScoringService {
    /**
     * Evaluates a transaction for fraud risk by gathering behavioral
     * statistics, running ONNX model inference, persisting the result,
     * and publishing an alert if the transaction is flagged/blocked.
     *
     * @param request the incoming fraud score request
     * @return the fraud score response containing decision and risk score
     */

    public FraudScoreResponse evaluateTransaction(FraudScoreRequest request);
}
