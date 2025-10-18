package com.test.EvaluationAICV.Service;

import com.test.EvaluationAICV.Entity.Document;
import com.test.EvaluationAICV.Entity.EvaluationJob;
import com.test.EvaluationAICV.Entity.EvaluationResult;
import com.test.EvaluationAICV.Repository.EvaluationJobRepository;
import com.test.EvaluationAICV.Repository.EvaluationResultRepository;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class EvaluationService {

    private static final Logger logger = LoggerFactory.getLogger(EvaluationService.class);

    private final EvaluationJobRepository jobRepo;
    private final EvaluationResultRepository resultRepo;
    private final RagService ragService;
    private final LlmService llmService;

    public EvaluationService(EvaluationJobRepository jobRepo,
                             EvaluationResultRepository resultRepo,
                             RagService ragService,
                             LlmService llmService) {
        this.jobRepo = jobRepo;
        this.resultRepo = resultRepo;
        this.ragService = ragService;
        this.llmService = llmService;
    }

    @Async
    public void processEvaluation(EvaluationJob job) {
        try {
            job.setStatus("processing");
            job.setUpdatedAt(LocalDateTime.now());
            jobRepo.save(job);

            // Get RAG contexts
            String jobDesc = ragService.retrieveJobDescriptionContext(job.getJobTitle());
            String caseBrief = ragService.retrieveCaseStudyBriefContext(job.getJobTitle());

            // Extract text from PDF
            String cvText = extractPdfText(job.getCvDocument());
            String projectText = extractPdfText(job.getProjectReport());

            logger.info("🧾 Extracted CV text preview:");
            logger.info(cvText.substring(0, Math.min(300, cvText.length())));

            logger.info("🧾 Extracted Project text preview:");
            logger.info(projectText.substring(0, Math.min(300, projectText.length())));

            // Call Gemini and parsing
            String cvResponse = llmService.evaluateCV(cvText, jobDesc);
            String projectResponse = llmService.evaluateProject(projectText, caseBrief);

            logger.info("🧠 CV Raw Response => " + cvResponse);
            logger.info("🧠 Project Raw Response => " + projectResponse);

            BigDecimal cvScore = BigDecimal.ZERO;
            BigDecimal projectScore = BigDecimal.ZERO;
            String cvFeedback = "";
            String projectFeedback = "";

            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();

            // Parsing
            try {
                String cvJsonText = extractGeminiText(cvResponse);
                var cvNode = mapper.readTree(extractJsonPart(cvJsonText));

                cvScore = new BigDecimal(cvNode.path("match_rate").asDouble(0));
                cvFeedback = cvNode.path("feedback").asText();

                // fallback numeric detection if JSON key missing
                if (cvScore.compareTo(BigDecimal.ZERO) == 0) {
                    java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(\\d\\.\\d{1,2})").matcher(cvJsonText);
                    if (matcher.find()) {
                        cvScore = new BigDecimal(matcher.group(1));
                    }
                }
            } catch (Exception e) {
                cvFeedback = "Error parsing CV JSON: " + e.getMessage() + " | Raw: " + cvResponse;
            }

            // Parse Response
            try {
                String projectJsonText = extractGeminiText(projectResponse);
                var projectNode = mapper.readTree(extractJsonPart(projectJsonText));

                projectScore = new BigDecimal(projectNode.path("project_score").asDouble(0));
                projectFeedback = projectNode.path("feedback").asText();

                if (projectScore.compareTo(BigDecimal.ZERO) == 0) {
                    java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(\\d\\.\\d{1,2})").matcher(projectJsonText);
                    if (matcher.find()) {
                        projectScore = new BigDecimal(matcher.group(1));
                    }
                }
            } catch (Exception e) {
                projectFeedback = "Error parsing Project JSON: " + e.getMessage() + " | Raw: " + projectResponse;
            }

            // Summary
            String rawSummary = llmService.summarizeResult(cvFeedback, projectFeedback);
            String summaryText = extractGeminiText(rawSummary);

            if (summaryText.startsWith("\"") && summaryText.endsWith("\"")) {
                summaryText = summaryText.substring(1, summaryText.length() - 1);
            }

            summaryText = summaryText
                    .replace("\\\"", "\"")
                    .replace("\\n", " ")
                    .replaceAll("\\s+", " ")
                    .trim();

            logger.info("🧾 Cleaned summary text => " + summaryText);


            logger.info("🧾 Cleaned summary text => " + summaryText);

            //Save
            EvaluationResult result = EvaluationResult.builder()
                    .evaluationJob(job)
                    .cvMatchRate(cvScore)
                    .projectScore(projectScore)
                    .cvFeedback(cvFeedback)
                    .projectFeedback(projectFeedback)
                    .overallSummary(summaryText)
                    .build();

            resultRepo.save(result);

            job.setResult(result);     // ✅ link back
            job.setStatus("completed");
            job.setUpdatedAt(LocalDateTime.now());
            jobRepo.save(job);

        } catch (Exception e) {
            e.printStackTrace();
            job.setStatus("failed");
            job.setUpdatedAt(LocalDateTime.now());
            jobRepo.save(job);
        }
    }

    // Logging and save PDF text extraction
    private String extractPdfText(Document doc) {
        try {

            logger.info("📂 CV Document Debug Info:");
            if (doc == null) {
                logger.info("❌ Document is null!");
                return "Error: no document provided";
            }



            if (doc == null || doc.getPath() == null) {
                return "Error: no document or path provided";
            }

            logger.info("🧾 Document path: " + doc.getPath());
            File file = new File(doc.getPath());
            logger.info("📄 Absolute path: " + file.getAbsolutePath());
            logger.info("📁 Exists? " + file.exists());
            logger.info("🔑 Can read? " + file.canRead());
            logger.info("📏 Size: " + (file.exists() ? file.length() + " bytes" : "N/A"));

            if (!file.exists() || !file.canRead()) {
                return "Error: file not found or unreadable at " + doc.getPath();
            }

            logger.info("📄 Reading PDF: " + doc.getPath());
            try (PDDocument pdf = PDDocument.load(file)) {
                PDFTextStripper stripper = new PDFTextStripper();
                return stripper.getText(pdf).trim();
            }
        } catch (Exception e) {
            return "Error reading PDF: " + e.getMessage();
        }
    }

    // Extract JSON substring from Gemini
    private String extractJsonPart(String response) {
        if (response == null) return "{}";
        response = response.replaceAll("```json|```", "").trim();
        int start = response.indexOf('{');
        int end = response.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return response.substring(start, end + 1);
        }
        return "{}";
    }

    // Text extractor
    private String extractGeminiText(String response) {
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            var root = mapper.readTree(response);

            var candidates = root.path("candidates");
            if (candidates.isArray() && candidates.size() > 0) {
                var first = candidates.get(0);
                var content = first.path("content");

                // ✅ Handle both object and array structure
                if (content.isArray()) {
                    if (content.size() > 0) {
                        var parts = content.get(0).path("parts");
                        if (parts.isArray() && parts.size() > 0) {
                            return parts.get(0).path("text").asText("{}");
                        }
                    }
                } else if (content.isObject()) {
                    var parts = content.path("parts");
                    if (parts.isArray() && parts.size() > 0) {
                        return parts.get(0).path("text").asText("{}");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "{}";
    }


    public EvaluationResult getResultByJob(EvaluationJob job) {
        return resultRepo.findByEvaluationJob(job);
    }

}
