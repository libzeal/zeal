package io.github.libzeal.zeal.values.core;

import io.github.libzeal.zeal.values.core.test.Case;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Comparator;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.values.core.test.Case.fails;
import static io.github.libzeal.zeal.values.core.test.Case.passes;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IntegerValueTest extends BaseWholeNumberValueTest<Integer, IntegerValue> {

    @Override
    protected IntegerValue expression(final Integer value) {
        return new IntegerValue(value);
    }

    @Override
    protected Integer exampleNegativeValue() {
        return -1;
    }

    @Override
    protected Integer exampleZeroValue() {
        return 0;
    }

    @Override
    protected Integer examplePositiveValue() {
        return 1;
    }

    @Override
    protected Integer exampleMaximumValue() {
        return Integer.MAX_VALUE;
    }

    @Override
    protected Integer exampleMinimumValue() {
        return Integer.MIN_VALUE;
    }

    @Override
    protected Integer add(final Integer a, final short b) {
        return a + b;
    }

    @Override
    protected Integer subtract(final Integer a, final short b) {
        return a - b;
    }

    // -------------------------------------------------------------------------
    // satisfies
    // -------------------------------------------------------------------------

    @Test
    void givenPredicateOfSupertype_whenSatisfies_thenAccepted() {

        final Predicate<Object> nonNull = Objects::nonNull;

        assertTrue(new IntegerValue(1).satisfies(nonNull).evaluate(defaults()).isTrue());
    }

    // -------------------------------------------------------------------------
    // isEqualTo
    // -------------------------------------------------------------------------

    @Test
    void givenComparatorOfSupertype_whenIsEqualTo_thenAccepted() {

        final Comparator<Number> byValue = Comparator.comparingDouble(Number::doubleValue);

        assertTrue(new IntegerValue(1).isEqualTo(1, byValue).evaluate(defaults()).isTrue());
    }

    // -------------------------------------------------------------------------
    // doesNotSatisfy
    // -------------------------------------------------------------------------

    @Test
    void givenPredicateOfSupertype_whenDoesNotSatisfy_thenAccepted() {

        final Predicate<Number> negative = number -> number.doubleValue() < 0;

        assertTrue(new IntegerValue(1).doesNotSatisfy(negative).evaluate(defaults()).isTrue());
    }

    // -------------------------------------------------------------------------
    // isNotEqualTo
    // -------------------------------------------------------------------------

    @Test
    void givenComparatorOfSupertype_whenIsNotEqualTo_thenAccepted() {

        final Comparator<Number> byValue = Comparator.comparingDouble(Number::doubleValue);

        assertTrue(new IntegerValue(1).isNotEqualTo(2, byValue).evaluate(defaults()).isTrue());
    }

    // -------------------------------------------------------------------------
    // isPowerOfTwo
    // -------------------------------------------------------------------------

    private static Stream<Case<Integer>> isPowerOfTwoCases() {
        return Stream.of(
                passes(1, "1"),
                passes(2, "2"),
                passes(1024, "1024"),
                fails(0, "0"),
                fails(3, "3"),
                fails(-2, "-2"),
                fails(Integer.MIN_VALUE, "-2147483648"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isPowerOfTwoCases")
    void whenIsPowerOfTwo_thenOutcomeIsCorrect(final Case<Integer> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isPowerOfTwo())
                .name("isPowerOfTwo")
                .expected("a power of two")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotPowerOfTwo
    // -------------------------------------------------------------------------

    private static Stream<Case<Integer>> isNotPowerOfTwoCases() {
        return Stream.of(
                fails(1, "1"),
                fails(2, "2"),
                fails(1024, "1024"),
                passes(0, "0"),
                passes(3, "3"),
                passes(-2, "-2"),
                passes(Integer.MIN_VALUE, "-2147483648"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotPowerOfTwoCases")
    void whenIsNotPowerOfTwo_thenOutcomeIsCorrect(final Case<Integer> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotPowerOfTwo())
                .name("isNotPowerOfTwo")
                .expected("not a power of two")
                .run();
    }

    // -------------------------------------------------------------------------
    // isMultipleOf
    // -------------------------------------------------------------------------

    private static Stream<Case<Integer>> isMultipleOfCases() {
        return Stream.of(
                passes(10, "10", "10 is a multiple of 5"),
                passes(0, "0", "0 is a multiple of 5"),
                passes(-5, "-5", "-5 is a multiple of 5"),
                fails(7, "7", "7 divided by 5 has a remainder of 2"),
                fails(-7, "-7", "-7 divided by 5 has a remainder of -2"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isMultipleOfCases")
    void whenIsMultipleOf_thenOutcomeIsCorrect(final Case<Integer> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isMultipleOf(5))
                .name("isMultipleOf[5]")
                .expected("a multiple of 5")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotMultipleOf
    // -------------------------------------------------------------------------

    private static Stream<Case<Integer>> isNotMultipleOfCases() {
        return Stream.of(
                fails(10, "10", "10 is a multiple of 5"),
                fails(0, "0", "0 is a multiple of 5"),
                fails(-5, "-5", "-5 is a multiple of 5"),
                passes(7, "7", "7 divided by 5 has a remainder of 2"),
                passes(-7, "-7", "-7 divided by 5 has a remainder of -2"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotMultipleOfCases")
    void whenIsNotMultipleOf_thenOutcomeIsCorrect(final Case<Integer> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotMultipleOf(5))
                .name("isNotMultipleOf[5]")
                .expected("not a multiple of 5")
                .run();
    }
}
