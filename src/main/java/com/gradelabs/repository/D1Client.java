package com.gradelabs.repository;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class D1Client {

    private final WebClient webClient;

    public D1Client(@Value("${cloudflare.d1.api-url}") String apiUrl,
                    @Value("${cloudflare.d1.api-token}") String apiToken) {
        this.webClient = WebClient.builder()
                .baseUrl(apiUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiToken)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    /**
     * Execute a query with optional parameters (for SELECT, INSERT, UPDATE, DELETE).
     */
//    public List<Map<String, Object>> executeQuery(String sql, Object... params) {
//        D1Request request = new D1Request();
//        request.setSql(sql);
//        request.setParams(params != null ? Arrays.asList(params) : List.of());
//
//        log.info("Sending to D1: sql={}, params={}", sql, request.getParams());
//
//        D1Response response = webClient.post()
//                .bodyValue(request)
//                .retrieve()
//                .bodyToMono(D1Response.class)
//                .block();
//
//        if (response != null && response.isSuccess()) {
//            return response.getResult();
//        } else {
//            String errorMsg = response != null ? response.getErrors().toString() : "Unknown error";
//            log.error("D1 query failed: {}", errorMsg);
//            throw new RuntimeException("D1 query failed: " + errorMsg);
//        }
//    }

    public List<Map<String, Object>> executeQuery(String sql, Object... params) {
        D1Request request = new D1Request();
        request.setSql(sql);
        request.setParams(Arrays.asList(params));
        request.setRowMode("object"); // <-- add this

        D1Response response = webClient.post()
                .bodyValue(request)
                .retrieve()
                .bodyToMono(D1Response.class)
                .block();

        if (response != null && response.isSuccess()) {
            return response.getResult();
        } else {
            String errorMsg = response != null ? response.getErrors().toString() : "Unknown error";
            log.error("D1 query failed: {}", errorMsg);
            throw new RuntimeException("D1 query failed: " + errorMsg);
        }
    }

    @Data
    private static class D1Request {
        private String sql;
        private List<Object> params;
        private String rowMode;
    }

    /**
     * Execute a schema statement (DDL) without parameters.
     */
    public void executeSchemaStatement(String sql) {
        if (sql == null || sql.trim().isEmpty()) return;

        Map<String, Object> request = Map.of("sql", sql);

        String response = webClient.post()
                .bodyValue(request)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        log.info("Executed schema: {} → {}", sql, response);
    }

//    @Data
//    private static class D1Request {
//        private String sql;
//        private List<Object> params = List.of(); // default empty list
//    }

    @Data
    private static class D1Response {
        private boolean success;
        private List<Map<String, Object>> result;
        private List<Object> errors;
    }
}
