package com.mcp.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "vector_store")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VectorEntry {

    @Id
    private String id;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String text;

    @Lob
    @Column(name = "vector", columnDefinition = "BLOB", nullable = false)
    private byte[] vector;           // float[] serialized to bytes

    @Column(columnDefinition = "TEXT")
    private String metadata;         // JSON string for extra fields

    @Column(name = "collection_name", nullable = false)
    private String collectionName;   // logical grouping like Qdrant collections
}
