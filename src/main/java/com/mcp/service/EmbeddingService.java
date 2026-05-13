package com.mcp.service;

import ai.djl.MalformedModelException;
import ai.djl.huggingface.translator.TextEmbeddingTranslatorFactory;
import ai.djl.inference.Predictor;
import ai.djl.repository.zoo.Criteria;
import ai.djl.repository.zoo.ModelNotFoundException;
import ai.djl.repository.zoo.ZooModel;
import ai.djl.training.util.ProgressBar;
import ai.djl.translate.TranslateException;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Slf4j
@Service
public class EmbeddingService {

    @Value("${djl.model.name:BAAI/bge-small-en-v1.5}")
    private String modelName;

    @Value("${djl.model.engine:OnnxRuntime}")
    private String engine;

    private ZooModel<String[], float[][]> model;
    private Predictor<String[], float[][]> predictor;

    @PostConstruct
    public void init() throws ModelNotFoundException, MalformedModelException, IOException {
        log.info("Loading embedding model: {} via {}", modelName, engine);

        Criteria<String[], float[][]> criteria = Criteria.builder()
                .setTypes(String[].class, float[][].class)
                .optModelUrls("djl://ai.djl.huggingface.onnxruntime/" + modelName)
                .optEngine(engine)
                .optTranslatorFactory(new TextEmbeddingTranslatorFactory())
                .optProgress(new ProgressBar())
                .build();

        model = criteria.loadModel();
        predictor = model.newPredictor();

        log.info("Embedding model loaded successfully");
    }

    /**
     * Generate embedding vector for a single text
     */
    public float[] embed(String text) throws TranslateException {
        float[][] result = predictor.predict(new String[] { text });
        return result[0];
    }

    /**
     * Generate embedding vectors for multiple texts (batch)
     */
    public float[][] embedBatch(String[] texts) throws TranslateException {
        return predictor.predict(texts);
    }

    /**
     * Returns the vector dimension size of the loaded model
     * bge-small-en-v1.5 = 384 dimensions
     */
    public int getDimension() throws TranslateException {
        float[] sample = embed("dimension check");
        return sample.length;
    }

    @PreDestroy
    public void cleanup() {
        log.info("Closing embedding model resources");
        if (predictor != null)
            predictor.close();
        if (model != null)
            model.close();
    }
}
