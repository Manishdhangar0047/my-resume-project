package com.example.airesumepro.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import org.json.JSONObject;
import org.json.JSONArray;

@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    // MARCH 2026 STABLE URL: Using Gemini 2.5 Flash
    private final String API_URL = "https://generativelanguage.googleapis.com/v1/models/gemini-2.5-flash:generateContent?key=";

    public String analyzeResume(String resumeText, String jobDescription) {
        try {
            RestTemplate restTemplate = new RestTemplate();

            // Strictly formatted prompt
            String prompt = "Act as an HR Bot. Score this resume 0-100 against the JD. " +
                    "Output Format: [Score] | [Feedback]. " +
                    "JD: " + jobDescription + "\n" +
                    "Resume: " + resumeText;

            JSONObject requestBody = new JSONObject();
            JSONArray contents = new JSONArray();
            JSONObject parts = new JSONObject();
            parts.put("text", prompt);
            JSONArray partsArray = new JSONArray();
            partsArray.put(parts);
            JSONObject contentObj = new JSONObject();
            contentObj.put("parts", partsArray);
            contents.put(contentObj);
            requestBody.put("contents", contents);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(requestBody.toString(), headers);

            // Execute Call
            ResponseEntity<String> response = restTemplate.postForEntity(API_URL + apiKey, entity, String.class);

            JSONObject jsonResponse = new JSONObject(response.getBody());

            // Navigating the nested JSON structure safely
            return jsonResponse.getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text");

        } catch (Exception e) {
            System.err.println("API CONNECTION FAILED: " + e.getMessage());
            // Return a default error string that the controller can still parse
            return "0 | AI Error: " + e.getMessage();
        }
    }
}