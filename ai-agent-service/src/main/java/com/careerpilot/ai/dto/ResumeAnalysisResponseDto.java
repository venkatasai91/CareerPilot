package com.careerpilot.ai.dto;

public class ResumeAnalysisResponseDto {

    private String analysis;

    public ResumeAnalysisResponseDto(String analysis) {
        this.analysis = analysis;
    }

    public String getAnalysis() {
        return analysis;
    }

    public void setAnalysis(String analysis) {
        this.analysis = analysis;
    }
}