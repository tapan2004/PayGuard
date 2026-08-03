package com.payguard.api.service.serviceImp;

import com.payguard.api.dto.requet.FraudScoreRequest;
import com.payguard.api.dto.response.FraudScoreResponse;
import com.payguard.api.service.FraudScoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FraudScoringServiceImp implements FraudScoringService {
    @Override
    public FraudScoreResponse evaluateTransaction(FraudScoreRequest request) {
        return null;
    }
}
