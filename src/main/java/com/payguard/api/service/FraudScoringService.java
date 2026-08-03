package com.payguard.api.service;

import com.payguard.api.dto.requet.FraudScoreRequest;
import com.payguard.api.dto.response.FraudScoreResponse;

public interface FraudScoringService {
    /**
     * Evaluates a transaction for fraud risk by gathering behavioral
     * statistics, running ONNX model inference, persisting the result,
     * and publishing an alert if the transaction is flagged/blocked.
     *
     * @param request the incoming fraud score request
     * @return the fraud score response containing decision and risk score
     */

    FraudScoreResponse evaluateTransaction(FraudScoreRequest request);
}
