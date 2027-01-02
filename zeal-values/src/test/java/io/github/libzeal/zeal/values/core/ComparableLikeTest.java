package io.github.libzeal.zeal.values.core;

import io.github.libzeal.zeal.values.BaseValue;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ComparableLikeTest {

    // -------------------------------------------------------------------------
    // isLessThan
    // -------------------------------------------------------------------------

    @Test
    void whenIsLessThan_thenComparedUsingCompareTo() {
        assertEquals(List.of("Frodo"), passing(value -> value.isLessThan("Merry")));
    }

    @Test
    void givenNull_whenIsLessThan_thenNonePass() {
        assertEquals(List.of(), passing(value -> value.isLessThan(null)));
    }

    // -------------------------------------------------------------------------
    // isLessThanOrEqualTo
    // -------------------------------------------------------------------------

    @Test
    void whenIsLessThanOrEqualTo_thenComparedUsingCompareTo() {
        assertEquals(List.of("Frodo", "Merry"), passing(value -> value.isLessThanOrEqualTo("Merry")));
    }

    @Test
    void givenNull_whenIsLessThanOrEqualTo_thenNonePass() {
        assertEquals(List.of(), passing(value -> value.isLessThanOrEqualTo(null)));
    }

    // -------------------------------------------------------------------------
    // isGreaterThan
    // -------------------------------------------------------------------------

    @Test
    void whenIsGreaterThan_thenComparedUsingCompareTo() {
        assertEquals(List.of("Pippin", "Sam"), passing(value -> value.isGreaterThan("Merry")));
    }

    @Test
    void givenNull_whenIsGreaterThan_thenNonePass() {
        assertEquals(List.of(), passing(value -> value.isGreaterThan(null)));
    }

    // -------------------------------------------------------------------------
    // isGreaterThanOrEqualTo
    // -------------------------------------------------------------------------

    @Test
    void whenIsGreaterThanOrEqualTo_thenComparedUsingCompareTo() {
        assertEquals(List.of("Merry", "Pippin", "Sam"), passing(value -> value.isGreaterThanOrEqualTo("Merry")));
    }

    @Test
    void givenNull_whenIsGreaterThanOrEqualTo_thenNonePass() {
        assertEquals(List.of(), passing(value -> value.isGreaterThanOrEqualTo(null)));
    }

    // -------------------------------------------------------------------------
    // isBetween
    // -------------------------------------------------------------------------

    @Test
    void whenIsBetween_thenComparedUsingCompareTo() {
        assertEquals(List.of("Merry", "Pippin"), passing(value -> value.isBetween("Merry", "Pippin")));
    }

    @Test
    void givenNull_whenIsBetween_thenNonePass() {
        assertEquals(List.of(), passing(value -> value.isBetween(null, null)));
    }

    // -------------------------------------------------------------------------
    // isNotBetween
    // -------------------------------------------------------------------------

    @Test
    void whenIsNotBetween_thenComparedUsingCompareTo() {
        assertEquals(List.of("Frodo", "Sam"), passing(value -> value.isNotBetween("Merry", "Pippin")));
    }

    @Test
    void givenNull_whenIsNotBetween_thenNonePass() {
        assertEquals(List.of(), passing(value -> value.isNotBetween(null, null)));
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static List<String> passing(final UnaryOperator<NameValue> condition) {
        return Stream.of("Frodo", "Merry", "Pippin", "Sam")
                .filter(name -> condition.apply(new NameValue(name)).evaluate(defaults()).isTrue())
                .toList();
    }

    // Only implements the interface, which is all a value has to do
    private static final class NameValue extends BaseValue<String, NameValue>
            implements ComparableLike<String, NameValue> {

        private NameValue(final String subject) {
            super(subject, "Name value");
        }
    }
}
