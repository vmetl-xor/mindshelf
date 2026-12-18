package io.github.vmetlxor.mindshelf.ai.api;

/** Document and query vectors share a model, but may require different preprocessing. */
public interface EmbeddingService {

    EmbeddingModel model();

    float[] embedDocument(String text);

    float[] embedQuery(String query);
}
