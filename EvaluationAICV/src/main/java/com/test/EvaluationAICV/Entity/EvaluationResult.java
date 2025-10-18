package com.test.EvaluationAICV.Entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class EvaluationResult {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id")
    @JsonBackReference
    private EvaluationJob evaluationJob;

    @Column(precision = 38, scale = 2)
    private BigDecimal cvMatchRate;

    @Column(precision = 38, scale = 2)
    private BigDecimal projectScore;

    @Column(columnDefinition = "TEXT")
    private String cvFeedback;

    @Column(columnDefinition = "TEXT")
    private String projectFeedback;

    @Column(columnDefinition = "TEXT")
    private String overallSummary;
}
