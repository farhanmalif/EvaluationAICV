package com.test.EvaluationAICV.Service;

import org.springframework.stereotype.Service;

@Service
public interface LlmService {
    String evaluateCV(String cvText, String jobDescription);
    String evaluateProject(String projectText, String caseStudyBrief);
    String summarizeResult(String cvFeedback, String projectFeedback);
}
