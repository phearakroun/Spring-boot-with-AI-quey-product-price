package com.devxample.aiinposapp.service;

import com.devxample.aiinposapp.model.dto.FilterCondition;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class AiFilterService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AiFilterService(RestTemplate rest) {
        this.restTemplate = rest;
    }

    // Base URL of the Ollama server. Change in application.properties if it
    // runs on a different host/port (e.g. a separate machine on your LAN).
    @Value("${ollama.url}")
    private String ollamaBaseUrl;

    @Value("${ollama.model}")
    private String model;

    // A JSON array, optionally preceded/followed by other text/whitespace.
    private static final Pattern JSON_ARRAY_PATTERN = Pattern.compile("\\[.*]", Pattern.DOTALL);

    // The fields the AI is allowed to filter on. Keep this in sync with Product.
    private static final String SYSTEM_PROMPT = """
            You convert a user's natural-language product search into a JSON filter.

            Available product fields and their types:
            - name (string)
            - category (string)
            - price (number, in dollars)
            - description (string)
            - stock (integer)

            Allowed operators: "=", "!=", ">", ">=", "<", "<=", "contains"

            Rules:
            - Respond with ONLY a raw JSON array of condition objects, nothing else.
            - No markdown code fences, no explanation, no preamble, no <think> tags.
            - Each object has exactly these keys: "field", "operator", "value".
            - "value" is always a string (e.g. "80", "electronics").
            - If the user gives a price/number bound like "more than 80 dollars", use field "price".
            - If the user mentions a category or product type, use field "category" with operator "contains" unless an exact match is clearly intended.
            - If the user wants a text/keyword search on the name or description, use operator "contains".
            - If no meaningful filter can be derived, respond with an empty array: []
            - Never invent fields that are not in the list above.

            Example:
            User: "show me products more than 80 dollars"
            Response: [{"field":"price","operator":">","value":"80"}]
            
            Example:
            User: "show me chair more than 80 dollars"
            Response: [{"field":"price","operator":">","value":"80"}]

            Example:
            User: "cheap electronics under 50 dollars"
            Response: [{"field":"category","operator":"contains","value":"electronics"},{"field":"price","operator":"<","value":"50"}]
            """;


    public List<FilterCondition> parsePrompt(String userPrompt) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = Map.of(
                "model", model,
                "stream", false,
                "options", Map.of("temperature", 0), // deterministic output for structured filtering
                "messages", List.of(
                        Map.of("role", "system", "content", SYSTEM_PROMPT),
                        Map.of("role", "user", "content", userPrompt)
                )
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
        String url = ollamaBaseUrl + "/api/chat";

        ResponseEntity<String> response;
        try {
            response = restTemplate.postForEntity(url, request, String.class);
        } catch (Exception e) {
            throw new AiFilterException(
                    "Could not reach local Ollama server at " + url +
                            ". Is it running? (ollama serve). Cause: " + e.getMessage(), e);
        }

        return extractConditions(response.getBody());
    }

    private List<FilterCondition> extractConditions(String rawResponseBody) {
        try {
            JsonNode root = objectMapper.readTree(rawResponseBody);

            String text = root.path("message").path("content").asText("");

            String jsonText = extractJsonArray(text);
            if (jsonText.isBlank()) {
                return new ArrayList<>();
            }

            FilterCondition[] conditions = objectMapper.readValue(jsonText, FilterCondition[].class);
            return List.of(conditions);

        } catch (Exception e) {
            throw new AiFilterException("Could not parse AI filter response", e);
        }
    }

    private String extractJsonArray(String text) {
        if (text == null) return "";
        Matcher matcher = JSON_ARRAY_PATTERN.matcher(text);
        return matcher.find() ? matcher.group().trim() : "";
    }

    public static class AiFilterException extends RuntimeException {
        public AiFilterException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
