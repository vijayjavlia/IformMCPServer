package com.mcp.dto;

import lombok.Data;

@Data
public class SearchRequest {
    private String queryText;
    private String collection;
    private int topK = 5;
    private double minScore = 0.0;    // filter results below this score
}
