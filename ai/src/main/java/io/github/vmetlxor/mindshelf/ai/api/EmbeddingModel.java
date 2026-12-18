package io.github.vmetlxor.mindshelf.ai.api;

public record EmbeddingModel(String id, int dimensions) {

    public EmbeddingModel {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Embedding model ID is required");
        }
        if (dimensions <= 0) {
            throw new IllegalArgumentException("Embedding dimensions must be positive");
        }
    }
}
