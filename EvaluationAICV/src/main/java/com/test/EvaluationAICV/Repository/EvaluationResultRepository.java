package com.test.EvaluationAICV.Repository;

import com.test.EvaluationAICV.Entity.EvaluationJob;
import com.test.EvaluationAICV.Entity.EvaluationResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EvaluationResultRepository extends JpaRepository<EvaluationResult, String> {
    EvaluationResult findByEvaluationJob_Id(String jobId);
    EvaluationResult findByEvaluationJob(EvaluationJob job);
}
