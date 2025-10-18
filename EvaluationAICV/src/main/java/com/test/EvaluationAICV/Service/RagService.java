package com.test.EvaluationAICV.Service;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class RagService {

    private static final Map<String, String> JOB_DESCRIPTIONS = new HashMap<>();
    private static final Map<String, String> CASE_STUDY_BRIEFS = new HashMap<>();

    static {
        // Dummy roles
        JOB_DESCRIPTIONS.put("backend engineer",
                "Backend engineer role requiring experience in Java or Python, RESTful APIs, database design, and cloud deployment (GCP/AWS). Knowledge of AI model integration or distributed systems is a plus.");

        JOB_DESCRIPTIONS.put("frontend engineer",
                "Frontend engineer role focusing on building responsive web applications using React, Next.js, or Vue. Requires strong understanding of UI/UX principles and API integration.");

        JOB_DESCRIPTIONS.put("data scientist",
                "Data scientist role responsible for data preprocessing, exploratory analysis, feature engineering, and building predictive or generative AI models. Familiarity with Python, TensorFlow, and data visualization tools preferred.");

        JOB_DESCRIPTIONS.put("ai engineer",
                "AI engineer role focusing on LLM-based application development, prompt engineering, model fine-tuning, and RAG pipeline design. Requires familiarity with Python, LangChain, or Vertex AI.");

        JOB_DESCRIPTIONS.put("mobile developer",
                "Mobile developer role responsible for building and maintaining Android or iOS applications using Flutter, Kotlin, or Swift. Experience with REST APIs, Firebase, and cloud integration preferred.");

        JOB_DESCRIPTIONS.put("devops engineer",
                "DevOps engineer role focused on CI/CD pipelines, container orchestration with Docker/Kubernetes, and infrastructure monitoring. Cloud experience with AWS, GCP, or Azure is essential.");

        // Current case
        CASE_STUDY_BRIEFS.put("backend engineer",
                "Develop a scalable backend system capable of handling AI evaluation requests asynchronously. Include integration with document parsing and LLM evaluation pipelines.");

        CASE_STUDY_BRIEFS.put("frontend engineer",
                "Build an interactive dashboard for visualizing AI evaluation metrics in real-time, emphasizing clean UI/UX and efficient data binding.");

        CASE_STUDY_BRIEFS.put("data scientist",
                "Analyze candidate evaluation data to identify skill trends using machine learning models. Produce insights and automated scoring metrics.");

        CASE_STUDY_BRIEFS.put("ai engineer",
                "Design an AI evaluation pipeline combining RAG, LLMs, and contextual scoring logic. Demonstrate prompt chaining and evaluation feedback generation.");

        CASE_STUDY_BRIEFS.put("mobile developer",
                "Create a mobile application for submitting and tracking AI evaluation jobs, supporting file uploads, and showing feedback summaries.");

        CASE_STUDY_BRIEFS.put("devops engineer",
                "Deploy the AI evaluation system using container orchestration and CI/CD automation. Ensure monitoring, scalability, and reliability under concurrent workloads.");
    }

    // Get context for job
    public String retrieveJobDescriptionContext(String jobTitle) {
        if (jobTitle == null || jobTitle.isBlank()) {
            return "General technical role requiring a mix of problem-solving, software engineering, and collaboration skills.";
        }
        String key = jobTitle.trim().toLowerCase();
        return JOB_DESCRIPTIONS.getOrDefault(key,
                "Role: " + jobTitle + " — requires strong analytical thinking, communication, and relevant technical expertise.");
    }

    // Get context for case study
    public String retrieveCaseStudyBriefContext(String jobTitle) {
        if (jobTitle == null || jobTitle.isBlank()) {
            return "This project requires demonstrating practical application of AI or software engineering concepts to a real-world scenario.";
        }
        String key = jobTitle.trim().toLowerCase();
        return CASE_STUDY_BRIEFS.getOrDefault(key,
                "The project involves designing or evaluating a solution related to " + jobTitle + ", emphasizing innovation, scalability, and effective implementation.");
    }
}
