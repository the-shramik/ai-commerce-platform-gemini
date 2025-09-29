package com.telusko.springecomai.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class GeminiEmbeddingService {

    @Value("${spring.ai.openai.api-key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public float[] getEmbedding(String text) {
        String url = "https://generativelanguage.googleapis.com/v1beta/models/text-embedding-004:embedContent?key=" + apiKey;

        String requestBody = String.format("""
            {
                "model": "models/text-embedding-004",
                "content": {
                    "parts": [{
                        "text": "%s"
                    }]
                }
            }
            """, escapeJson(text));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> request = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);
            return extractEmbedding(response.getBody());
        } catch (Exception e) {
            throw new RuntimeException("Failed to get embedding from Gemini: " + e.getMessage(), e);
        }
    }

    @SuppressWarnings("unchecked")
    private float[] extractEmbedding(Map<String, Object> responseBody) {
        try {
            Map<String, Object> embedding = (Map<String, Object>) responseBody.get("embedding");
            List<Double> values = (List<Double>) embedding.get("values");

            float[] result = new float[values.size()];
            for (int i = 0; i < values.size(); i++) {
                result[i] = values.get(i).floatValue();
            }
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Failed to extract embedding from response: " + e.getMessage(), e);
        }
    }

    private String escapeJson(String text) {
        return text.replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}