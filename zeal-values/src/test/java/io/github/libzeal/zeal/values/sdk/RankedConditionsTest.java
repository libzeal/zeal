package io.github.libzeal.zeal.values.sdk;

import io.github.libzeal.zeal.logic.unary.Condition;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.values.core.test.ConditionAssertions.assertFails;
import static io.github.libzeal.zeal.values.core.test.ConditionAssertions.assertPasses;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class RankedConditionsTest {

    private static final String CANNOT_COMPARE_TO_NULL = "Cannot compare to (null)";
    private static final RankOperations<String> ORDER = RankOperations.natural();

    // -------------------------------------------------------------------------
    // isLessThan
    // -------------------------------------------------------------------------

    @Test
    void whenIsLessThan_thenOnlyMatchingPass() {
        assertEquals(List.of("Frodo"), passing(RankedConditions.isLessThan("Merry", ORDER)));
    }

    @Test
    void givenNull_whenIsLessThan_thenFails() {
        assertFails(RankedConditions.isLessThan(null, ORDER), "Merry", "isLessThan[(null)]", CANNOT_COMPARE_TO_NULL);
    }

    // -------------------------------------------------------------------------
    // isLessThanOrEqualTo
    // -------------------------------------------------------------------------

    @Test
    void whenIsLessThanOrEqualTo_thenOnlyMatchingPass() {
        assertEquals(List.of("Frodo", "Merry"), passing(RankedConditions.isLessThanOrEqualTo("Merry", ORDER)));
    }

    @Test
    void givenNull_whenIsLessThanOrEqualTo_thenFails() {
        assertFails(RankedConditions.isLessThanOrEqualTo(null, ORDER), "Merry", "isLessThanOrEqualTo[(null)]", CANNOT_COMPARE_TO_NULL);
    }

    // -------------------------------------------------------------------------
    // isGreaterThan
    // -------------------------------------------------------------------------

    @Test
    void whenIsGreaterThan_thenOnlyMatchingPass() {
        assertEquals(List.of("Pippin"), passing(RankedConditions.isGreaterThan("Merry", ORDER)));
    }

    @Test
    void givenNull_whenIsGreaterThan_thenFails() {
        assertFails(RankedConditions.isGreaterThan(null, ORDER), "Merry", "isGreaterThan[(null)]", CANNOT_COMPARE_TO_NULL);
    }

    // -------------------------------------------------------------------------
    // isGreaterThanOrEqualTo
    // -------------------------------------------------------------------------

    @Test
    void whenIsGreaterThanOrEqualTo_thenOnlyMatchingPass() {
        assertEquals(List.of("Merry", "Pippin"), passing(RankedConditions.isGreaterThanOrEqualTo("Merry", ORDER)));
    }

    @Test
    void givenNull_whenIsGreaterThanOrEqualTo_thenFails() {
        assertFails(RankedConditions.isGreaterThanOrEqualTo(null, ORDER), "Merry", "isGreaterThanOrEqualTo[(null)]", CANNOT_COMPARE_TO_NULL);
    }

    // -------------------------------------------------------------------------
    // isBetween
    // -------------------------------------------------------------------------

    private static Stream<Arguments> withinBounds() {
        return Stream.of(
                arguments("Frodo", "Frodo is between the lower bound of Frodo and the upper bound of Merry"),
                arguments("Legolas", "Legolas is between the lower bound of Frodo and the upper bound of Merry"),
                arguments("Merry", "Merry is between the lower bound of Frodo and the upper bound of Merry")
        );
    }

    private static Stream<Arguments> outOfBounds() {
        return Stream.of(
                arguments("Aragorn", "Aragorn is less than the lower bound of Frodo"),
                arguments("Pippin", "Pippin is greater than the upper bound of Merry")
        );
    }

    private static Stream<Arguments> nullBounds() {
        return Stream.of(
                arguments(null, "Merry", "[(null), Merry]"),
                arguments("Frodo", null, "[Frodo, (null)]"),
                arguments(null, null, "[(null), (null)]")
        );
    }

    @ParameterizedTest
    @MethodSource("withinBounds")
    void givenWithinBounds_whenIsBetween_thenPasses(final String subject, final String hint) {
        assertPasses(RankedConditions.isBetween("Frodo", "Merry", ORDER), subject, "isBetween[Frodo, Merry]", hint);
    }

    @ParameterizedTest
    @MethodSource("outOfBounds")
    void givenOutOfBounds_whenIsBetween_thenFailsWithClosestBound(final String subject, final String hint) {
        assertFails(RankedConditions.isBetween("Frodo", "Merry", ORDER), subject, "isBetween[Frodo, Merry]", hint);
    }

    @Test
    void givenSubjectWithoutOrder_whenIsBetween_thenFails() {
        assertFails(
                RankedConditions.isBetween(1.0, 2.0, new PrimitiveOrder()),
                Double.NaN,
                "isBetween[1.0, 2.0]",
                "NaN is not between any bounds"
        );
    }

    @Test
    void givenEqualBounds_whenIsBetween_thenOnlyThatValuePasses() {
        assertEquals(List.of("Merry"), passing(RankedConditions.isBetween("Merry", "Merry", ORDER)));
    }

    @Test
    void givenNullSubject_whenIsBetween_thenFails() {
        assertFails(RankedConditions.isBetween("Frodo", "Merry", ORDER), null, "isBetween[Frodo, Merry]", null);
    }

    @ParameterizedTest
    @MethodSource("nullBounds")
    void givenNullBound_whenIsBetween_thenFails(
            final @Nullable String lower,
            final @Nullable String upper,
            final String arguments
    ) {
        assertFails(
                RankedConditions.isBetween(lower, upper, ORDER),
                "Legolas",
                "isBetween" + arguments,
                CANNOT_COMPARE_TO_NULL
        );
    }

    @Test
    void givenReversedBounds_whenIsBetween_thenThrowsWithoutShowingBounds() {

        final IllegalArgumentException thrown = assertThrows(
                IllegalArgumentException.class,
                () -> RankedConditions.isBetween("Merry", "Frodo", ORDER)
        );

        assertEquals("The lower bound must be less than or equal to the upper bound", thrown.getMessage());
    }

    @Test
    void givenBoundWithoutOrder_whenIsBetween_thenThrows() {

        final RankOperations<Double> order = new PrimitiveOrder();

        assertThrows(IllegalArgumentException.class, () -> RankedConditions.isBetween(Double.NaN, 1.0, order));
        assertThrows(IllegalArgumentException.class, () -> RankedConditions.isBetween(1.0, Double.NaN, order));
    }

    // -------------------------------------------------------------------------
    // isNotBetween
    // -------------------------------------------------------------------------

    @ParameterizedTest
    @MethodSource("withinBounds")
    void givenWithinBounds_whenIsNotBetween_thenFails(final String subject, final String hint) {
        assertFails(RankedConditions.isNotBetween("Frodo", "Merry", ORDER), subject, "isNotBetween[Frodo, Merry]", hint);
    }

    @ParameterizedTest
    @MethodSource("outOfBounds")
    void givenOutOfBounds_whenIsNotBetween_thenPasses(final String subject, final String hint) {
        assertPasses(RankedConditions.isNotBetween("Frodo", "Merry", ORDER), subject, "isNotBetween[Frodo, Merry]", hint);
    }

    @Test
    void givenNullSubject_whenIsNotBetween_thenFails() {
        assertFails(RankedConditions.isNotBetween("Frodo", "Merry", ORDER), null, "isNotBetween[Frodo, Merry]", null);
    }

    @ParameterizedTest
    @MethodSource("nullBounds")
    void givenNullBound_whenIsNotBetween_thenFails(
            final @Nullable String lower,
            final @Nullable String upper,
            final String arguments
    ) {
        assertFails(
                RankedConditions.isNotBetween(lower, upper, ORDER),
                "Legolas",
                "isNotBetween" + arguments,
                CANNOT_COMPARE_TO_NULL
        );
    }

    @Test
    void givenReversedBounds_whenIsNotBetween_thenThrows() {
        assertThrows(IllegalArgumentException.class, () -> RankedConditions.isNotBetween("Merry", "Frodo", ORDER));
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static List<String> passing(final Condition<String> condition) {
        return Stream.of("Frodo", "Merry", "Pippin")
                .filter(subject -> condition.bind(subject).evaluate(defaults()).isTrue())
                .toList();
    }

    // NaN is neither less than, equal to, nor greater than any value
    private record PrimitiveOrder() implements RankOperations<Double> {

        @Override
        public boolean lt(final Double a, final Double b) {
            return a.doubleValue() < b.doubleValue();
        }

        @Override
        public boolean lte(final Double a, final Double b) {
            return a.doubleValue() <= b.doubleValue();
        }
    }
}
