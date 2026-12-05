package com.sjec.erims.service;

import com.sjec.erims.domain.RiskLevel;
import com.sjec.erims.exception.ApiException;

/** Pure scoring rules from the SRS: score = probability x impact, mapped to a level. */
public final class RiskScoring {
    private RiskScoring() {}

    public static int calculateScore(int probability, int impact) {
        if (probability < 1 || probability > 5 || impact < 1 || impact > 5)
            throw ApiException.badRequest("Probability and impact must be between 1 and 5");
        return probability * impact;
    }

    public static RiskLevel classify(int score) {
        if (score < 1 || score > 25) throw ApiException.badRequest("Risk score must be between 1 and 25");
        if (score <= 4) return RiskLevel.LOW;
        if (score <= 9) return RiskLevel.MEDIUM;
        if (score <= 15) return RiskLevel.HIGH;
        return RiskLevel.CRITICAL;
    }
}
