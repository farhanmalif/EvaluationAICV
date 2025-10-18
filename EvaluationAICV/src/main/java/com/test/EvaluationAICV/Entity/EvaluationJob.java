package com.test.EvaluationAICV.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class EvaluationJob {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String jobTitle;

    @Column(nullable = false)
    private String status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    private Document cvDocument;

    @ManyToOne(fetch = FetchType.LAZY)
    private Document projectReport;

    @OneToOne(mappedBy = "evaluationJob", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference
    private EvaluationResult result;
}
