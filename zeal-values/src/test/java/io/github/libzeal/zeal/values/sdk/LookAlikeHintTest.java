package io.github.libzeal.zeal.values.sdk;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

import static io.github.libzeal.zeal.values.core.test.ConditionAssertions.assertFails;
import static org.junit.jupiter.api.Assertions.assertEquals;

class LookAlikeHintTest {

    private static final ObjectListOperations OPERATIONS = new ObjectListOperations();

    // -------------------------------------------------------------------------
    // of
    // -------------------------------------------------------------------------

    @Test
    void givenSameTextWithOtherType_whenOf_thenHintShowsTypes() {

        final Condition<List<Object>> condition = ConditionBuilder.<List<Object>>of(subject -> false)
                .name(ConditionName.of("fails"))
                .hint(context -> LookAlikeHint.of(List.of(1L), context.subject(), OPERATIONS).orElseThrow())
                .build();

        assertFails(
                condition,
                List.of("ring", 1),
                "fails",
                "Subject does not include 1 (Long), but it includes 1 (Integer)"
        );
    }

    @Test
    void givenNothingSimilar_whenOf_thenEmpty() {
        assertEquals(Optional.empty(), LookAlikeHint.of(List.of(2L), List.of("ring", 1), OPERATIONS));
    }

    @Test
    void givenNullSubject_whenOf_thenEmpty() {
        assertEquals(Optional.empty(), LookAlikeHint.of(List.of(1L), null, OPERATIONS));
    }

    @Test
    void givenLookAlikeBeyondMaximum_whenOf_thenEmpty() {

        final List<Object> subject = new ArrayList<>(Collections.nCopies(1_000, "ring"));

        subject.add(1);

        assertEquals(Optional.empty(), LookAlikeHint.of(List.of(1L), subject, OPERATIONS));
    }

    @Test
    void givenIterableThatIsNotCollection_whenOf_thenNeverRead() {

        final Iterable<Object> subject = () -> {
            throw new AssertionError("Must not be read");
        };

        assertEquals(Optional.empty(), LookAlikeHint.of(List.of(1L), subject, new IterableOperations()));
    }

    // -------------------------------------------------------------------------
    // among
    // -------------------------------------------------------------------------

    @Test
    void givenLookAlike_whenAmong_thenHintShowsTypes() {

        final Condition<String> condition = ConditionBuilder.<String>of(subject -> false)
                .name(ConditionName.of("fails"))
                .hint(context -> LookAlikeHint.among(List.of(1L), List.of(2, 1)).orElseThrow())
                .build();

        assertFails(
                condition,
                "ring",
                "fails",
                "Subject does not include 1 (Long), but it includes 1 (Integer)"
        );
    }

    @Test
    void givenNoLookAlike_whenAmong_thenEmpty() {
        assertEquals(Optional.empty(), LookAlikeHint.among(List.of(1L), List.of(2, 3)));
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static final class IterableOperations implements SequenceOperations<Object, Iterable<Object>> {

        @Override
        public int size(final Iterable<Object> haystack) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean includes(final Iterable<Object> haystack, final @Nullable Object needle) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int occurrences(final Iterable<Object> haystack, final @Nullable Object needle) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Observed<Object> findFirstSatisfying(
                final Iterable<Object> haystack,
                final Predicate<? super Object> predicate
        ) {
            throw new UnsupportedOperationException();
        }
    }
}
