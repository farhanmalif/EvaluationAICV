package com.test.EvaluationAICV.Controller;

import com.test.EvaluationAICV.Dto.UploadResponse;
import com.test.EvaluationAICV.Entity.Document;
import com.test.EvaluationAICV.Service.StorageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/upload")
public class UploadController {

    private final StorageService storageService;

    public UploadController(StorageService storageService) {
        this.storageService = storageService;
    }

    @PostMapping
    public ResponseEntity<UploadResponse> uploadFiles(
            @RequestParam("cv") MultipartFile cvFile,
            @RequestParam("report") MultipartFile reportFile) throws Exception {

        Document cv = storageService.storeFile(cvFile, "CV");
        Document report = storageService.storeFile(reportFile, "REPORT");

        return ResponseEntity.ok(new UploadResponse(cv.getId(), report.getId()));
    }
}
