package io.github.vmetlxor.mindshelf.ai.configuration;

import io.github.vmetlxor.mindshelf.ai.api.EmbeddingModel;
import java.net.URI;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("mindshelf.embedding")
record EmbeddingProperties(
        EmbeddingModel model,
        URI baseUrl,
        String path,
        Duration connectTimeout,
        Duration readTimeout,
        String apiKey) {

    @Override
    public String toString() {
        return "EmbeddingProperties[model=" + model + "]";
    }
}
