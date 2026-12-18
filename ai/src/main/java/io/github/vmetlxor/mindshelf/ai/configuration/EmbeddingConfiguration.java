package io.github.vmetlxor.mindshelf.ai.configuration;

import io.github.vmetlxor.mindshelf.ai.api.EmbeddingModel;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(EmbeddingProperties.class)
class EmbeddingConfiguration {

    @Bean
    EmbeddingModel embeddingModel(EmbeddingProperties properties) {
        return properties.model();
    }
}
