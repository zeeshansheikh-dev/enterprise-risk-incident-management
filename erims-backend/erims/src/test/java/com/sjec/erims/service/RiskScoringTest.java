package com.sjec.erims.service;

import com.sjec.erims.domain.RiskLevel;
import com.sjec.erims.exception.ApiException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

/** Covers test table 7.3.5 (risk scoring and classification). */
class RiskScoringTest {

    @Test
    void scoreIsProbabilityTimesImpact() {
        assertEquals(12, RiskScoring.calculateScore(3, 4));
        assertEquals(20, RiskScoring.calculateScore(4, 5));
    }

    @ParameterizedTest
    @CsvSource({"1,LOW", "4,LOW", "5,MEDIUM", "9,MEDIUM", "10,HIGH", "15,HIGH", "16,CRITICAL", "25,CRITICAL"})
    void classifiesBoundaries(int score, RiskLevel expected) {
        assertEquals(expected, RiskScoring.classify(score));
    }

    @ParameterizedTest
    @CsvSource({"0,3", "6,3", "3,0", "3,6"})
    void rejectsOutOfRangeInputs(int p, int i) {
        ApiException e = assertThrows(ApiException.class, () -> RiskScoring.calculateScore(p, i));
        assertEquals("Probability and impact must be between 1 and 5", e.getMessage());
    }
}
