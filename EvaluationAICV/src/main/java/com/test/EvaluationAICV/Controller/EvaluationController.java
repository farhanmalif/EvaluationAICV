package com.test.EvaluationAICV.Controller;

import com.test.EvaluationAICV.Dto.EvaluateRequest;
import com.test.EvaluationAICV.Dto.EvaluationResponse;
import com.test.EvaluationAICV.Entity.EvaluationJob;
import com.test.EvaluationAICV.Entity.EvaluationResult;
import com.test.EvaluationAICV.Repository.*;
import com.test.EvaluationAICV.Service.EvaluationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/evaluate")
public class EvaluationController {

    private final EvaluationJobRepository jobRepo;
    private final DocumentRepository docRepo;
    private final EvaluationService evalService;

    public EvaluationController(EvaluationJobRepository jobRepo,
                                DocumentRepository docRepo,
                                EvaluationService evalService) {
        this.jobRepo = jobRepo;
        this.docRepo = docRepo;
        this.evalService = evalService;
    }

    // 🔹 Start evaluation
    @PostMapping
    public ResponseEntity<?> startEvaluation(@RequestBody EvaluateRequest req) {
        var cv = docRepo.findById(req.getCvId());
        var report = docRepo.findById(req.getReportId());

        if (cv.isEmpty() || report.isEmpty()) {
            return ResponseEntity.badRequest().body("Invalid document IDs");
        }



        EvaluationJob job = EvaluationJob.builder()
                .status("queued")
                .cvDocument(cv.get())
                .projectReport(report.get())
                .jobTitle(req.getJobTitle())
                .createdAt(LocalDateTime.now())
                .build();


        EvaluationJob savedJob = jobRepo.save(job);
        jobRepo.flush(); // force commit

        evalService.processEvaluation(savedJob);

        return ResponseEntity.ok(
                new EvaluationResponse(savedJob.getId(), savedJob.getStatus(), null)
        );

    }

    // 🔹 Get result
    @GetMapping("/{id}")
    public ResponseEntity<?> getEvaluationResult(@PathVariable String id) {
        Optional<EvaluationJob> jobOpt = jobRepo.findById(id);
        if (jobOpt.isEmpty()) return ResponseEntity.notFound().build();

        EvaluationJob job = jobOpt.get();
        EvaluationResult result = job.getResult();

        // ✅ Map to DTO manually — avoid recursion
        EvaluationResponse dto = new EvaluationResponse(
                job.getId(),
                job.getStatus(),
                result != null ? Map.of(
                        "id", result.getId(),
                        "cvMatchRate", result.getCvMatchRate(),
                        "projectScore", result.getProjectScore(),
                        "cvFeedback", result.getCvFeedback(),
                        "projectFeedback", result.getProjectFeedback(),
                        "overallSummary", result.getOverallSummary()
                ) : null
        );

        return ResponseEntity.ok(dto);
    }

}
