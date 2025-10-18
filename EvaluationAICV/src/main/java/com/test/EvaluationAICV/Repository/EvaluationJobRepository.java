package com.test.EvaluationAICV.Repository;

import com.test.EvaluationAICV.Entity.EvaluationJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EvaluationJobRepository extends JpaRepository<EvaluationJob, String> {
    List<EvaluationJob> findByStatus(String status);
}
