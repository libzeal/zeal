package io.github.libzeal.zeal.values.core;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.values.ObjectValueTest;
import io.github.libzeal.zeal.values.Values;
import org.junit.jupiter.api.Test;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SuppressWarnings("java:S2187")
class SimpleObjectValueTest extends ObjectValueTest<Object, SimpleObjectValue<Object>> {

    @Override
    protected SimpleObjectValue<Object> expression(Object value) {
        return new SimpleObjectValue<>(value);
    }

    @Override
    protected Object nonNullValueA() {
        return "foo";
    }

    @Override
    protected Object nonNullValueB() {
        return "bar";
    }

    // -------------------------------------------------------------------------
    // isEqualTo
    // -------------------------------------------------------------------------

    @Test
    void givenPrimitiveArrayWithSameElements_whenIsEqualTo_thenTrue() {
        newTestCase()
            .subject(new int[]{1, 2})
            .expression(value -> value.isEqualTo(new int[]{1, 2}))
            .result(true)
            .name("isEqualTo[[1, 2]]")
            .expected("[1, 2]")
            .actual("[1, 2]")
            .hint("Subject is equal to expected (using equals)")
            .run();
    }

    @Test
    void givenPrimitiveArrayWithDifferentElements_whenIsEqualTo_thenFalse() {
        newTestCase()
            .subject(new int[]{1, 2})
            .expression(value -> value.isEqualTo(new int[]{2, 1}))
            .result(false)
            .name("isEqualTo[[2, 1]]")
            .expected("[2, 1]")
            .actual("[1, 2]")
            .hint("Subject is not equal to expected (using equals)")
            .run();
    }

    @Test
    void givenPrimitiveArraysOfDifferentTypes_whenIsEqualTo_thenFalse() {
        newTestCase()
            .subject(new int[]{1, 2})
            .expression(value -> value.isEqualTo(new long[]{1, 2}))
            .result(false)
            .name("isEqualTo[[1, 2]]")
            .expected("[1, 2]")
            .actual("[1, 2]")
            .hint("Subject is not equal to expected (using equals)")
            .run();
    }

    @Test
    void givenNestedArrayWithSameElements_whenIsEqualTo_thenTrue() {
        newTestCase()
            .subject(new int[][]{{1}, {2, 3}})
            .expression(value -> value.isEqualTo(new int[][]{{1}, {2, 3}}))
            .result(true)
            .name("isEqualTo[[[1], [2, 3]]]")
            .expected("[[1], [2, 3]]")
            .actual("[[1], [2, 3]]")
            .hint("Subject is equal to expected (using equals)")
            .run();
    }

    // -------------------------------------------------------------------------
    // isNotEqualTo
    // -------------------------------------------------------------------------

    @Test
    void givenPrimitiveArrayWithSameElements_whenIsNotEqualTo_thenFalse() {
        newTestCase()
            .subject(new int[]{1, 2})
            .expression(value -> value.isNotEqualTo(new int[]{1, 2}))
            .result(false)
            .name("isNotEqualTo[[1, 2]]")
            .expected("anything except [1, 2]")
            .actual("[1, 2]")
            .hint("Subject is equal to expected (using equals)")
            .run();
    }

    // -------------------------------------------------------------------------
    // toStringIs
    // -------------------------------------------------------------------------

    @Test
    void givenArraySubject_whenToStringIs_thenActualIsSubjectToString() {
        final int[] subject = {1, 2};
        newTestCase()
            .subject(subject)
            .expression(value -> value.toStringIs("[1, 2]"))
            .result(false)
            .name("toStringIs[[1, 2]]")
            .expected("[1, 2]")
            .actual(subject.toString())
            .hint("Subject's toString() value does not equal expected (first difference at index 1)")
            .run();
    }

    // -------------------------------------------------------------------------
    // isNotNull
    // -------------------------------------------------------------------------

    @Test
    void givenToStringThrows_whenIsNotNull_thenCheckPasses() {

        final Object subject = new Object() {
            @Override
            public String toString() {
                throw new IllegalStateException("lazy load failed");
            }
        };

        final Evaluation evaluation = Values.value(subject).isNotNull().evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertEquals("Object value: (toString() failed: IllegalStateException)", evaluation.name().toString());
    }
}
