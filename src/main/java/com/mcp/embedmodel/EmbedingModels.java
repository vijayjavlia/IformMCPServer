package com.mcp.embedmodel;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;

public class EmbedingModels implements EmbeddingModel {

    @Override
    public float[] embed(String text) {
        // TODO Auto-generated method stub
        return null;
    }

	@Override
	public EmbeddingResponse call(EmbeddingRequest request) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public float[] embed(Document document) {
		// TODO Auto-generated method stub
		return null;
	}
    
}
