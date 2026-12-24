package io.github.libzeal.zeal.values.sequence;

import io.github.libzeal.zeal.values.sdk.Observed;
import io.github.libzeal.zeal.values.sdk.SequenceOperations;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SequenceValueConstructorTest {

    @Test
    void givenNullOperations_whenConstruct_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new TestSequenceValue(List.of("a"), "Test", null));
    }

    @Test
    void givenNullName_whenConstruct_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new TestSequenceValue(List.of("a"), null, new TestOperations()));
    }

    @Test
    void givenNullSubject_whenConstruct_thenNoExceptionThrown() {
        assertDoesNotThrow(() -> new TestSequenceValue(null, "Test", new TestOperations()));
    }

    @Test
    void givenNonNullArguments_whenConstruct_thenNoExceptionThrown() {
        assertDoesNotThrow(() -> new TestSequenceValue(List.of("a"), "Test", new TestOperations()));
    }

    private static final class TestSequenceValue extends SequenceValue<List<String>, String, TestSequenceValue> {

        private TestSequenceValue(
                final List<String> subject, final String name,
                final SequenceOperations<String, List<String>> operations
        ) {
            super(subject, name, operations);
        }
    }

    // Construction never uses the operations, so the operations do not need to be functional
    @NullMarked
    private static final class TestOperations implements SequenceOperations<String, List<String>> {

        @Override
        public int size(final List<String> haystack) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean includes(final List<String> haystack, final @Nullable String needle) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int occurrences(final List<String> haystack, final @Nullable String needle) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Observed<String> findFirstSatisfying(final List<String> haystack, final Predicate<? super String> predicate) {
            throw new UnsupportedOperationException();
        }
    }
}
