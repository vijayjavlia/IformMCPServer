package com.mcp.dto;

import lombok.Data;

import java.util.Map;

@Data
public class AddRequest {
    private String id;
    private String text;
    private String collection;           // logical collection name
    private Map<String, Object> metadata;
}
