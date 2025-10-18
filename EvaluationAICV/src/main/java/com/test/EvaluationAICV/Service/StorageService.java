package com.test.EvaluationAICV.Service;

import com.test.EvaluationAICV.Entity.Document;
import com.test.EvaluationAICV.Repository.DocumentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class StorageService {

    private final DocumentRepository documentRepository;

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    public StorageService(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    public Document storeFile(MultipartFile file, String type) throws IOException {

        File dir = new File(System.getProperty("user.dir"), uploadDir);
        if (!dir.exists()) dir.mkdirs();


        String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();


        File dest = new File(dir, filename);
        file.transferTo(dest);

        
        Document doc = Document.builder()
                .filename(filename)
                .path(dest.getAbsolutePath())
                .type(type)
                .uploadedAt(LocalDateTime.now())
                .build();

        return documentRepository.save(doc);
    }

}
