package com.meharfatma.smarttextclassifier.service;

import com.meharfatma.smarttextclassifier.dto.TextResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class TextClassificationService {

    private static final String OPENAI_URL =
            "https://api.openai.com/v1/chat/completions";

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${openai.api.key}")
    private String apiKey;

    @Value("${openai.model:gpt-4o-mini}")
    private String model;

    public TextResponse classifyText(String text) {

        //  Prompt
        String prompt = """
                Classify the following text into ONE category:
                Complaint, Query, Feedback, Other.
                Respond ONLY with the category name.

                Text: "%s"
                """.formatted(text);

        try {
            //  Headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            //  Request body
            Map<String, Object> requestBody = Map.of(
                    "model", model,
                    "messages", List.of(
                            Map.of("role", "user", "content", prompt)
                    ),
                    "temperature", 0
            );

            HttpEntity<Map<String, Object>> entity =
                    new HttpEntity<>(requestBody, headers);

            //  OpenAI API call
            ResponseEntity<Map> response = restTemplate.exchange(
                    OPENAI_URL,
                    HttpMethod.POST,
                    entity,
                    Map.class
            );

            //   LOG
            System.out.println("OpenAI Raw Response: " + response.getBody());

            //  Extract category
            String category = extractCategory(response.getBody());

            //  Confidence mapping
            double confidence = mapConfidence(category);

            return new TextResponse(category, confidence);

        } catch (Exception ex) {

            // ERROR LOG (Quota / Billing / Network)
            System.out.println(" OpenAI API ERROR: " + ex.getMessage());

            //  Fallback logic
            String fallbackCategory = fallbackClassification(text);

            return new TextResponse(fallbackCategory, 0.50);
        }
    }

    //  Extract category from OpenAI response
    private String extractCategory(Map response) {
        try {
            List choices = (List) response.get("choices");
            Map firstChoice = (Map) choices.get(0);
            Map message = (Map) firstChoice.get("message");
            return message.get("content").toString().trim();
        } catch (Exception e) {
            return "Other";
        }
    }

    //  Fallback classification (when OpenAI fails)
    private String fallbackClassification(String text) {
        text = text.toLowerCase();

        if (text.contains("refund") || text.contains("problem"))
            return "Complaint";
        if (text.contains("how") || text.contains("what"))
            return "Query";
        if (text.contains("good") || text.contains("love"))
            return "Feedback";

        return "Other";
    }

    //  Confidence mapping
    private double mapConfidence(String category) {
        return switch (category) {
            case "Complaint" -> 0.90;
            case "Query" -> 0.85;
            case "Feedback" -> 0.80;
            default -> 0.60;
        };
    }
}
