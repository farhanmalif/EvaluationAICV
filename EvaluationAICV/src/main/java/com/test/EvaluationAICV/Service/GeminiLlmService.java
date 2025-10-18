package com.test.EvaluationAICV.Service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

/**
 * LLM service using Google Gemini 1.5 Flash (v1beta) API — verified 2025-10.
 */
@Service
public class GeminiLlmService implements LlmService {

    @Value("${gemini.api.key}")
    private String geminiApiKey;


    private static final String ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=";


    private final HttpClient client = HttpClient.newHttpClient();

    @Override
    public String evaluateCV(String cvText, String jobDescription) {
        String prompt = """
        You are an automated CV evaluator. Evaluate how well this CV fits the given job description.

        Respond **only** in pure JSON format — do not include any explanations or text outside of JSON.
        Example output:
        {
          "match_rate": 0.83,
          "feedback": "Candidate demonstrates solid Java backend experience and relevant project history."
        }

        Required JSON keys:
        - "match_rate": a decimal number between 0.0 and 1.0
        - "feedback": a short 1–3 sentence evaluation

        Job Description:
        %s

        CV:
        %s
        """.formatted(jobDescription, cvText);
        return callGemini(prompt);
    }

    @Override
    public String evaluateProject(String projectText, String caseStudyBrief) {
        String prompt = """
        You are an automated project evaluator. Evaluate the following project report based on the case study.

        Respond **only** in pure JSON format — do not include any explanations or text outside of JSON.
        Example output:
        {
          "project_score": 4.6,
          "feedback": "The project demonstrates clear methodology and technical execution with minor improvement areas."
        }

        Required JSON keys:
        - "project_score": a decimal number between 0.0 and 5.0
        - "feedback": a concise evaluation paragraph

        Case Study Brief:
        %s

        Project Report:
        %s
        """.formatted(caseStudyBrief, projectText);
        return callGemini(prompt);
    }

    @Override
    public String summarizeResult(String cvFeedback, String projectFeedback) {
        String prompt = """
                Summarize the following evaluation results into 3–5 sentences.

                CV Feedback:
                %s

                Project Feedback:
                %s
                """.formatted(cvFeedback, projectFeedback);
        return callGemini(prompt);
    }

private String callGemini(String prompt) {
    try {
        String safePrompt = prompt
                .replace("\\", "\\\\")   // ✅ escape backslashes (Windows paths)
                .replace("\"", "'");      // avoid breaking JSON strings

        String body = """
        {
          "contents": [{
            "role": "user",
            "parts": [{"text": "%s"}]
          }],
          "generationConfig": {
            "response_mime_type": "application/json",
            "temperature": 0.4
          }
        }
        """.formatted(safePrompt);


        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(ENDPOINT + geminiApiKey))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body();

    } catch (Exception e) {
        return "Error calling Gemini API: " + e.getMessage();
    }
}


}
