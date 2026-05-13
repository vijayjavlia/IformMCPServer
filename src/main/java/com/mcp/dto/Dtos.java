package com.mcp.dto;

import lombok.*;
import java.util.List;
import java.util.Map;

// ─────────────────────────────────────────────
// Add single document request
// ─────────────────────────────────────────────
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class AddRequest {
    private String id;
    private String text;
    private String collection;
    private Map<String, Object> metadata;
}

// ─────────────────────────────────────────────
// Add batch of documents request
// ─────────────────────────────────────────────
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class BatchAddRequest {
    private String collection;
    private List<DocumentItem> documents;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DocumentItem {
        private String id;
        private String text;
        private Map<String, Object> metadata;
    }
}

// ─────────────────────────────────────────────
// Search request
// ─────────────────────────────────────────────
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class SearchRequest {
    private String query;
    private String collection;
    @Builder.Default
    private int topK = 5;
    @Builder.Default
    private double minScore = 0.0;   // filter results below this score
}

// ─────────────────────────────────────────────
// Search result item
// ─────────────────────────────────────────────
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class SearchResult {
    private String id;
    private String text;
    private double score;
    private String metadata;
    private String collection;
}

// ─────────────────────────────────────────────
// Generic API response wrapper
// ─────────────────────────────────────────────
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;

    public static <T> ApiResponse<T> ok(String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .build();
    }
}
