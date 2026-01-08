package com.meharfatma.smarttextclassifier.dto;

public class TextResponse {

    private String category;
    private double confidence;

    public TextResponse() {}

    public TextResponse(String category, double confidence) {
        this.category = category;
        this.confidence = confidence;
    }

    public String getCategory() {
        return category;
    }

    public double getConfidence() {
        return confidence;
    }
}