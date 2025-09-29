package com.telusko.springecomai.model;

import com.telusko.springecomai.service.GeminiEmbeddingService;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class GeminiEmbeddingModel implements EmbeddingModel {

    private final GeminiEmbeddingService geminiEmbeddingService;

    public GeminiEmbeddingModel(GeminiEmbeddingService geminiEmbeddingService) {
        this.geminiEmbeddingService = geminiEmbeddingService;
    }

    @Override
    public EmbeddingResponse call(EmbeddingRequest request) {
        List<Embedding> embeddings = new ArrayList<>();

        for (String input : request.getInstructions()) {
            float[] embedding = geminiEmbeddingService.getEmbedding(input);
            embeddings.add(new Embedding(embedding, 0));
        }

        return new EmbeddingResponse(embeddings);
    }

    @Override
    public float[] embed(String text) {
        return EmbeddingModel.super.embed(text);
    }

    @Override
    public float[] embed(Document document) {
        return new float[0];
    }

    @Override
    public List<float[]> embed(List<String> texts) {
        return EmbeddingModel.super.embed(texts);
    }

    @Override
    public List<float[]> embed(List<Document> documents, EmbeddingOptions options, BatchingStrategy batchingStrategy) {
        return EmbeddingModel.super.embed(documents, options, batchingStrategy);
    }

    @Override
    public EmbeddingResponse embedForResponse(List<String> texts) {
        return EmbeddingModel.super.embedForResponse(texts);
    }

    @Override
    public int dimensions() {
        // Gemini text-embedding-004 has 768 dimensions
        return 768;
    }
}