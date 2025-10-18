package com.test.EvaluationAICV.Service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class ScoringService {

    public BigDecimal calculateCvMatchRate(double tech, double exp, double achievements, double culture) {
        double score = (tech * 0.4) + (exp * 0.25) + (achievements * 0.2) + (culture * 0.15);
        return BigDecimal.valueOf(score / 5).setScale(2, RoundingMode.HALF_UP); // normalized to 0-1
    }

    public BigDecimal calculateProjectScore(double correctness, double quality, double resilience, double docs, double creativity) {
        double score = (correctness * 0.3) + (quality * 0.25) + (resilience * 0.2) + (docs * 0.15) + (creativity * 0.1);
        return BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP);
    }
}
