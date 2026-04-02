package com.gradelabs.repository;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.*;

@Component
@Slf4j
public class D1Client {

    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public D1Client(@Value("${cloudflare.d1.api-url}") String apiUrl,
                    @Value("${cloudflare.d1.api-token}") String apiToken) {
        this.webClient = WebClient.builder()
                .baseUrl(apiUrl)
                .defaultHeader("Authorization", "Bearer " + apiToken)
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public List<Map<String, Object>> executeQuery(String sql, Object... params) {
        Map<String, Object> request = new HashMap<>();
        request.put("sql", sql);
        request.put("params", Arrays.asList(params));
        request.put("rowMode", "object");

        String responseBody = webClient.post()
                .bodyValue(request)
                .retrieve()
                .onStatus(status -> status.is4xxClientError(), clientResponse ->
                        clientResponse.bodyToMono(String.class)
                                .flatMap(errorBody -> {
                                    log.error("D1 API error: {}", errorBody);
                                    return Mono.error(new RuntimeException("D1 query failed: " + errorBody));
                                })
                )
                .bodyToMono(String.class)
                .block();

        log.debug("Raw D1 response: {}", responseBody);

        try {
            JsonNode root = objectMapper.readTree(responseBody);
            // Check top-level success flag
            if (!root.path("success").asBoolean()) {
                String errors = root.path("errors").toString();
                throw new RuntimeException("D1 query unsuccessful: " + errors);
            }

            // The actual results are inside result[0].results
            JsonNode resultArray = root.path("result");
            if (!resultArray.isArray() || resultArray.isEmpty()) {
                return Collections.emptyList();
            }
            JsonNode firstResult = resultArray.get(0);
            JsonNode resultsArray = firstResult.path("results");
            if (!resultsArray.isArray()) {
                return Collections.emptyList();
            }

            List<Map<String, Object>> rows = new ArrayList<>();
            for (JsonNode rowNode : resultsArray) {
                Map<String, Object> row = objectMapper.convertValue(rowNode, Map.class);
                // Normalise keys to lower case
                Map<String, Object> lowerCaseRow = new HashMap<>();
                for (Map.Entry<String, Object> entry : row.entrySet()) {
                    lowerCaseRow.put(entry.getKey().toLowerCase(), entry.getValue());
                }
                rows.add(lowerCaseRow);
            }
            return rows;
        } catch (Exception e) {
            log.error("Failed to parse D1 response", e);
            throw new RuntimeException("D1 response parsing error", e);
        }
    }

    public void executeSchemaStatement(String sql) {
        // For DDL statements, we don't need to parse rows
        Map<String, Object> request = new HashMap<>();
        request.put("sql", sql);
        request.put("params", Collections.emptyList());
        request.put("rowMode", "object");

        String responseBody = webClient.post()
                .bodyValue(request)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        try {
            JsonNode root = objectMapper.readTree(responseBody);
            if (!root.path("success").asBoolean()) {
                String errors = root.path("errors").toString();
                throw new RuntimeException("Schema statement failed: " + errors);
            }
        } catch (Exception e) {
            throw new RuntimeException("Schema statement error", e);
        }
    }
}