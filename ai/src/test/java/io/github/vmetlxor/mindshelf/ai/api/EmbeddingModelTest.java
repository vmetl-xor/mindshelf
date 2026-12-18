package io.github.vmetlxor.mindshelf.ai.api;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class EmbeddingModelTest {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void requiresModelIdentity(String id) {
        assertThrows(IllegalArgumentException.class, () -> new EmbeddingModel(id, 3));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void requiresPositiveDimensions(int dimensions) {
        assertThrows(IllegalArgumentException.class, () -> new EmbeddingModel("test", dimensions));
    }
}
