package com.mcp.service;

import ai.djl.translate.TranslateException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mcp.dto.AddRequest;
import com.mcp.dto.SearchResult;
import com.mcp.entity.VectorEntry;
import com.mcp.repository.VectorRepository;
import com.mcp.util.VectorUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class VectorDBService {

    private final VectorRepository vectorRepository;
    private final EmbeddingService embeddingService;
    private final ObjectMapper objectMapper;

    /**
     * Add a document with auto-generated embedding
     */
    @Transactional
    public String add(AddRequest request) throws TranslateException {
        String id = (request.getId() != null && !request.getId().isBlank())
                ? request.getId()
                : UUID.randomUUID().toString();

        String collection = resolveCollection(request.getCollection());

        log.info("Generating embedding for id={} collection={}", id, collection);
        float[] vector = embeddingService.embed(request.getText());

        String metaJson = serializeMetadata(request.getMetadata());

        VectorEntry entry = VectorEntry.builder()
                .id(id)
                .text(request.getText())
                .vector(VectorUtils.toBytes(vector))
                .metadata(metaJson)
                .collectionName(collection)
                .build();

        vectorRepository.save(entry);
        log.info("Saved vector id={} dim={}", id, vector.length);
        return id;
    }

    /**
     * Batch add multiple documents
     */
    @Transactional
    public List<String> addBatch(List<AddRequest> requests) throws TranslateException {
        return requests.stream()
                .map(req -> {
                    try {
                        return add(req);
                    } catch (TranslateException e) {
                        throw new RuntimeException("Batch embedding failed for: " + req.getText(), e);
                    }
                })
                .collect(Collectors.toList());
    }

    /**
     * Semantic search — returns top-K similar documents
     */
    public List<SearchResult> search(String queryText, String collection, int topK, double minScore)
            throws TranslateException {

        String col = resolveCollection(collection);
        float[] queryVec = embeddingService.embed(queryText);

        List<VectorEntry> entries = vectorRepository.findByCollectionName(col);
        log.info("Searching {} vectors in collection={}", entries.size(), col);

        return entries.stream()
                .map(entry -> {
                    float[] vec = VectorUtils.fromBytes(entry.getVector());
                    double score = VectorUtils.cosineSimilarity(queryVec, vec);
                    return SearchResult.builder()
                            .id(entry.getId())
                            .text(entry.getText())
                            .score(score)
                            .metadata(entry.getMetadata())
                            .collection(entry.getCollectionName())
                            .build();
                })
                .filter(r -> r.getScore() >= minScore)
                .sorted(Comparator.comparingDouble(SearchResult::getScore).reversed())
                .limit(topK)
                .collect(Collectors.toList());
    }

    /**
     * Delete a single document by ID
     */
    @Transactional
    public void delete(String id) {
        vectorRepository.deleteById(id);
        log.info("Deleted vector id={}", id);
    }

    /**
     * Drop all documents in a collection
     */
    @Transactional
    public void deleteCollection(String collection) {
        vectorRepository.deleteByCollectionName(resolveCollection(collection));
        log.info("Dropped collection={}", collection);
    }

    /**
     * Count documents in a collection
     */
    public long count(String collection) {
        return vectorRepository.countByCollectionName(resolveCollection(collection));
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private String resolveCollection(String collection) {
        return (collection != null && !collection.isBlank()) ? collection : "default";
    }

    private String serializeMetadata(Object metadata) {
        if (metadata == null) return "{}";
        try {
            return objectMapper.writeValueAsString(metadata);
        } catch (Exception e) {
            return "{}";
        }
    }
}
