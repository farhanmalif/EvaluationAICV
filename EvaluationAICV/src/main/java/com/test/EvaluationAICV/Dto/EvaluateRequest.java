package com.test.EvaluationAICV.Dto;


import lombok.Data;

@Data
public class EvaluateRequest {
    private String jobTitle;
    private String cvId;
    private String reportId;
}
