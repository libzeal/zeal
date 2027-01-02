package io.github.libzeal.zeal.values.core.boxed;

import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.Objects;
import java.util.function.Predicate;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoxedIntegerValueTest extends BaseBoxedWholeNumberValueTest<Integer, BoxedIntegerValue> {

    @Override
    protected BoxedIntegerValue expression(final Integer value) {
        return new BoxedIntegerValue(value);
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

        assertTrue(new BoxedIntegerValue(1).satisfies(nonNull).evaluate(defaults()).isTrue());
    }

    // -------------------------------------------------------------------------
    // isEqualTo
    // -------------------------------------------------------------------------

    @Test
    void givenComparatorOfSupertype_whenIsEqualTo_thenAccepted() {

        final Comparator<Number> byValue = Comparator.comparingDouble(Number::doubleValue);

        assertTrue(new BoxedIntegerValue(1).isEqualTo(1, byValue).evaluate(defaults()).isTrue());
    }

    // -------------------------------------------------------------------------
    // doesNotSatisfy
    // -------------------------------------------------------------------------

    @Test
    void givenPredicateOfSupertype_whenDoesNotSatisfy_thenAccepted() {

        final Predicate<Number> negative = number -> number.doubleValue() < 0;

        assertTrue(new BoxedIntegerValue(1).doesNotSatisfy(negative).evaluate(defaults()).isTrue());
    }

    // -------------------------------------------------------------------------
    // isNotEqualTo
    // -------------------------------------------------------------------------

    @Test
    void givenComparatorOfSupertype_whenIsNotEqualTo_thenAccepted() {

        final Comparator<Number> byValue = Comparator.comparingDouble(Number::doubleValue);

        assertTrue(new BoxedIntegerValue(1).isNotEqualTo(2, byValue).evaluate(defaults()).isTrue());
    }
}
