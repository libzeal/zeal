package io.github.libzeal.zeal.values;

import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.values.core.test.ValueAssertion;
import io.github.libzeal.zeal.values.core.test.Case;
import io.github.libzeal.zeal.values.core.test.ValueTestCaseBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.values.core.test.Described.described;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class BaseValueTest<T, E extends BaseValue<T, E>> {

    private static final String WRAPPED_VALUE = "Cannot compare to a wrapped value. Pass the value itself, such as "
            + "value(name).isEqualTo(\"Frodo\"), instead of value(name).isEqualTo(value(\"Frodo\")). If either one is "
            + "secret, mark the value being checked, such as secret(value(password)).isNotEqualTo(username).";

    protected abstract E expression(T value);

    protected abstract T nonNullValueA();

    protected abstract T nonNullValueB();

    protected String equalHint() {
        return "Subject is equal to expected (using equals)";
    }

    protected String notEqualHint() {
        return "Subject is not equal to expected (using equals)";
    }

    public ValueTestCaseBuilder<T, E> newTestCase() {
        return ValueTestCaseBuilder.forValue(this::expression);
    }

    public ValueTestCaseBuilder<T, E> newTestCase(final Case<T> testCase) {
        return newTestCase()
                .subject(testCase.subject())
                .result(testCase.result())
                .actual(testCase.actual())
                .hint(testCase.hint());
    }

    private static final class UnrelatedClass {
    }

    private Class<?> otherClass() {
        return UnrelatedClass.class;
    }

    private final Comparator<T> equalComparator = (a, b) -> 0;
    private final Comparator<T> lessThanComparator = (a, b) -> -1;
    private final Comparator<T> greaterThanComparator = (a, b) -> 1;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    final void givenNoEvaluations_whenConstruct_thenCorrectEvaluation() {

        final T value = nonNullValueA();
        final E expression = expression(value);
        final Evaluation evaluation = expression.evaluate(defaults());
        final ValueAssertion<?> assertion = new ValueAssertion<>(evaluation);

        assertEquals(value, expression.subject());
        assertion.assertStateIs(true);
        assertion.assertCompoundExpectedValue("all pass");
        assertion.assertCompoundActualValueIs(0, 0, 0);
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    final void givenNotNullFollowsAnotherEvaluation_whenEvaluate_thenNotNullPreemptsOtherEvaluation() {

        final E expression = expression(null);

        expression.isNull().isNotNull();

        final List<SkippableEvaluation> children = expression.evaluate(defaults()).children();

        assertEquals(2, children.size());

        final Evaluated first = assertInstanceOf(Evaluated.class, children.get(0));
        final Skipped second = assertInstanceOf(Skipped.class, children.get(1));
        final ValueAssertion<?> firstAssertion = new ValueAssertion<>(first.evaluation());

        firstAssertion.assertStateIs(false);
        firstAssertion.assertNameIs("isNotNull");
        assertEquals("isNull", second.name().toString());
        assertEquals(List.of(first.evaluation()), second.directCause().decidedBy());
    }

    // -------------------------------------------------------------------------
    // isNull
    // -------------------------------------------------------------------------

    @Test
    void givenNull_whenIsNull_thenTrue() {
        newTestCase()
                .subject(null)
                .expression(BaseValue::isNull)
                .result(true)
                .name("isNull")
                .expected("(null)")
                .actual("(null)")
                .run();
    }

    @Test
    void givenNonNull_whenIsNull_thenFalse() {
        newTestCase()
                .subject(nonNullValueA())
                .expression(BaseValue::isNull)
                .result(false)
                .name("isNull")
                .expected("(null)")
                .actual(described(nonNullValueA()))
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotNull
    // -------------------------------------------------------------------------

    @Test
    void givenNull_whenIsNotNull_thenFalse() {
        newTestCase()
                .subject(null)
                .expression(BaseValue::isNotNull)
                .result(false)
                .name("isNotNull")
                .expected("not (null)")
                .actual("(null)")
                .run();
    }

    @Test
    void givenNonNull_whenIsNotNull_thenTrue() {
        newTestCase()
                .subject(nonNullValueA())
                .expression(BaseValue::isNotNull)
                .result(true)
                .name("isNotNull")
                .expected("not (null)")
                .actual(described(nonNullValueA()))
                .run();
    }

    // -------------------------------------------------------------------------
    // isType
    // -------------------------------------------------------------------------

    @Test
    void givenMatchingClass_whenIsType_thenTrue() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.isType(v.getClass()))
                .result(true)
                .name("isType[" + v.getClass() + "]")
                .expected(v.getClass().toString())
                .actual(v.getClass().toString())
                .hint("Subject is exactly of type " + v.getClass())
                .run();
    }

    @Test
    void givenDifferentClass_whenIsType_thenFalse() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.isType(otherClass()))
                .result(false)
                .name("isType[" + otherClass() + "]")
                .expected(otherClass().toString())
                .actual(v.getClass().toString())
                .hint("Subject is not exactly of type " + otherClass())
                .run();
    }

    @Test
    void givenNullClass_whenIsType_thenFalse() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.isType(null))
                .result(false)
                .name("isType[(null)]")
                .expected("(always fails)")
                .actual(described(v))
                .hint("Cannot compare to a (null) type")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotType
    // -------------------------------------------------------------------------

    @Test
    void givenMatchingClass_whenIsNotType_thenFalse() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.isNotType(v.getClass()))
                .result(false)
                .name("isNotType[" + v.getClass() + "]")
                .expected("not[" + v.getClass() + "]")
                .actual(v.getClass().toString())
                .hint("Subject is exactly of type " + v.getClass())
                .run();
    }

    @Test
    void givenDifferentClass_whenIsNotType_thenTrue() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.isNotType(otherClass()))
                .result(true)
                .name("isNotType[" + otherClass() + "]")
                .expected("not[" + otherClass() + "]")
                .actual(v.getClass().toString())
                .hint("Subject is not exactly of type " + otherClass())
                .run();
    }

    @Test
    void givenNullClass_whenIsNotType_thenFalse() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.isNotType(null))
                .result(false)
                .name("isNotType[(null)]")
                .expected("(always fails)")
                .actual(described(v))
                .hint("Cannot compare to a (null) type")
                .run();
    }

    // -------------------------------------------------------------------------
    // isInstanceOf
    // -------------------------------------------------------------------------

    @Test
    void givenMatchingClass_whenIsInstanceOf_thenTrue() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.isInstanceOf(v.getClass()))
                .result(true)
                .name("isInstanceOf[" + v.getClass() + "]")
                .expected("instanceof[" + v.getClass() + "]")
                .actual(v.getClass().toString())
                .hint("Subject is of type " + v.getClass() + " or a subtype of type " + v.getClass())
                .run();
    }

    @Test
    void givenObjectClass_whenIsInstanceOf_thenTrue() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.isInstanceOf(Object.class))
                .result(true)
                .name("isInstanceOf[" + Object.class + "]")
                .expected("instanceof[" + Object.class + "]")
                .actual(v.getClass().toString())
                .hint("Subject is of type " + Object.class + " or a subtype of type " + Object.class)
                .run();
    }

    @Test
    void givenDifferentClass_whenIsInstanceOf_thenFalse() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.isInstanceOf(otherClass()))
                .result(false)
                .name("isInstanceOf[" + otherClass() + "]")
                .expected("instanceof[" + otherClass() + "]")
                .actual(v.getClass().toString())
                .hint("Subject is not of type " + otherClass() + " or a subtype of type " + otherClass())
                .run();
    }

    @Test
    void givenNullClass_whenIsInstanceOf_thenFalse() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.isInstanceOf(null))
                .result(false)
                .name("isInstanceOf[(null)]")
                .expected("(always fails)")
                .actual(described(v))
                .hint("Cannot compare to a (null) type")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotInstanceOf
    // -------------------------------------------------------------------------

    @Test
    void givenMatchingClass_whenIsNotInstanceOf_thenFalse() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.isNotInstanceOf(v.getClass()))
                .result(false)
                .name("isNotInstanceOf[" + v.getClass() + "]")
                .expected("not[instanceof[" + v.getClass() + "]]")
                .actual(v.getClass().toString())
                .hint("Subject is of type " + v.getClass() + " or a subtype of type " + v.getClass())
                .run();
    }

    @Test
    void givenObjectClass_whenIsNotInstanceOf_thenFalse() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.isNotInstanceOf(Object.class))
                .result(false)
                .name("isNotInstanceOf[" + Object.class + "]")
                .expected("not[instanceof[" + Object.class + "]]")
                .actual(v.getClass().toString())
                .hint("Subject is of type " + Object.class + " or a subtype of type " + Object.class)
                .run();
    }

    @Test
    void givenDifferentClass_whenIsNotInstanceOf_thenTrue() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.isNotInstanceOf(otherClass()))
                .result(true)
                .name("isNotInstanceOf[" + otherClass() + "]")
                .expected("not[instanceof[" + otherClass() + "]]")
                .actual(v.getClass().toString())
                .hint("Subject is not of type " + otherClass() + " or a subtype of type " + otherClass())
                .run();
    }

    @Test
    void givenNullClass_whenIsNotInstanceOf_thenFalse() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.isNotInstanceOf(null))
                .result(false)
                .name("isNotInstanceOf[(null)]")
                .expected("(always fails)")
                .actual(described(v))
                .hint("Cannot compare to a (null) type")
                .run();
    }

    // -------------------------------------------------------------------------
    // isExactly
    // -------------------------------------------------------------------------

    @Test
    void givenSameValue_whenIsExactly_thenTrue() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.isExactly(v))
                .result(true)
                .name("isExactly[" + described(v) + "]")
                .expected(described(v))
                .actual(described(v))
                .hint("Subject is identical to " + described(v) + " (using ==)")
                .run();
    }

    @Test
    void givenDifferentValue_whenIsExactly_thenFalse() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(b)
                .expression(value -> value.isExactly(a))
                .result(false)
                .name("isExactly[" + described(a) + "]")
                .expected(described(a))
                .actual(described(b))
                .hint("Subject is not identical to " + described(a) + " (using ==)")
                .run();
    }

    @Test
    void givenNull_whenIsExactlyNull_thenTrue() {
        newTestCase()
                .subject(null)
                .expression(value -> value.isExactly(null))
                .result(true)
                .name("isExactly[(null)]")
                .expected("(null)")
                .actual("(null)")
                .hint("Subject is identical to (null) (using ==)")
                .run();
    }

    @Test
    void givenWrappedValue_whenIsExactly_thenFalse() {

        final T v = nonNullValueA();
        final E wrapped = expression(v);

        newTestCase()
                .subject(v)
                .expression(value -> value.isExactly(wrapped))
                .result(false)
                .name("isExactly[" + described(wrapped) + "]")
                .expected("(always fails)")
                .actual(described(v))
                .hint(WRAPPED_VALUE)
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotExactly
    // -------------------------------------------------------------------------

    @Test
    void givenSameValue_whenIsNotExactly_thenFalse() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.isNotExactly(v))
                .result(false)
                .name("isNotExactly[" + described(v) + "]")
                .expected("any instance except " + described(v))
                .actual(described(v))
                .hint("Subject is identical to " + described(v) + " (using ==)")
                .run();
    }

    @Test
    void givenDifferentValue_whenIsNotExactly_thenTrue() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(b)
                .expression(value -> value.isNotExactly(a))
                .result(true)
                .name("isNotExactly[" + described(a) + "]")
                .expected("any instance except " + described(a))
                .actual(described(b))
                .hint("Subject is not identical to " + described(a) + " (using ==)")
                .run();
    }

    @Test
    void givenNull_whenIsNotExactlyNull_thenFalse() {
        newTestCase()
                .subject(null)
                .expression(value -> value.isNotExactly(null))
                .result(false)
                .name("isNotExactly[(null)]")
                .expected("not (null)")
                .actual("(null)")
                .hint("Subject is identical to (null) (using ==)")
                .run();
    }

    @Test
    void givenWrappedValue_whenIsNotExactly_thenFalse() {

        final T v = nonNullValueA();
        final E wrapped = expression(v);

        newTestCase()
                .subject(v)
                .expression(value -> value.isNotExactly(wrapped))
                .result(false)
                .name("isNotExactly[" + described(wrapped) + "]")
                .expected("(always fails)")
                .actual(described(v))
                .hint(WRAPPED_VALUE)
                .run();
    }

    // -------------------------------------------------------------------------
    // isEqualTo
    // -------------------------------------------------------------------------

    @Test
    void givenSameValue_whenIsEqualTo_thenTrue() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.isEqualTo(v))
                .result(true)
                .name("isEqualTo[" + described(v) + "]")
                .expected(described(v))
                .actual(described(v))
                .hint(equalHint())
                .run();
    }

    @Test
    void givenDifferentValue_whenIsEqualTo_thenFalse() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(b)
                .expression(value -> value.isEqualTo(a))
                .result(false)
                .name("isEqualTo[" + described(a) + "]")
                .expected(described(a))
                .actual(described(b))
                .hint(notEqualHint())
                .run();
    }

    @Test
    void givenNull_whenIsEqualToNull_thenTrue() {
        newTestCase()
                .subject(null)
                .expression(value -> value.isEqualTo(null))
                .result(true)
                .name("isEqualTo[(null)]")
                .expected("(null)")
                .actual("(null)")
                .hint("Subject is equal to expected (using equals)")
                .run();
    }

    @Test
    void givenNullComparator_whenIsEqualTo_thenFalse() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(b)
                .expression(value -> value.isEqualTo(a, null))
                .result(false)
                .name("isEqualTo[" + described(a) + ", (null)]")
                .expected("(always fails)")
                .actual(described(b))
                .hint("Cannot compare using a (null) comparator")
                .run();
    }

    @Test
    void givenEqualComparator_whenIsEqualTo_thenTrue() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(b)
                .expression(value -> value.isEqualTo(a, equalComparator))
                .result(true)
                .name("isEqualTo[" + described(a) + ", " + described(equalComparator) + "]")
                .expected(described(a))
                .actual(described(b))
                .hint("Subject is equal to expected (using comparator)")
                .run();
    }

    @Test
    void givenLessThanComparator_whenIsEqualTo_thenFalse() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(b)
                .expression(value -> value.isEqualTo(a, lessThanComparator))
                .result(false)
                .name("isEqualTo[" + described(a) + ", " + described(lessThanComparator) + "]")
                .expected(described(a))
                .actual(described(b))
                .hint("Subject is not equal to expected (using comparator)")
                .run();
    }

    @Test
    void givenGreaterThanComparator_whenIsEqualTo_thenFalse() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(b)
                .expression(value -> value.isEqualTo(a, greaterThanComparator))
                .result(false)
                .name("isEqualTo[" + described(a) + ", " + described(greaterThanComparator) + "]")
                .expected(described(a))
                .actual(described(b))
                .hint("Subject is not equal to expected (using comparator)")
                .run();
    }

    @Test
    void givenWrappedValue_whenIsEqualTo_thenFalse() {

        final T v = nonNullValueA();
        final E wrapped = expression(v);

        newTestCase()
                .subject(v)
                .expression(value -> value.isEqualTo(wrapped))
                .result(false)
                .name("isEqualTo[" + described(wrapped) + "]")
                .expected("(always fails)")
                .actual(described(v))
                .hint(WRAPPED_VALUE)
                .run();
    }

    // -------------------------------------------------------------------------
    // is
    // -------------------------------------------------------------------------

    @Test
    void givenNullCondition_whenIs_thenFalse() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.is(null))
                .result(false)
                .name("is[(null)]")
                .expected("(always fails)")
                .actual(described(v))
                .hint("Cannot check using a (null) condition")
                .run();
    }

    @Test
    void givenTautology_whenIs_thenTrue() {
        final T v = nonNullValueA();
        final Condition<T> cond = Condition.tautology();
        newTestCase()
                .subject(v)
                .expression(value -> value.is(cond))
                .result(true)
                .name(cond.bind(v).name().toString())
                .expected("true")
                .actual("true")
                .run();
    }

    @Test
    void givenContradiction_whenIs_thenFalse() {
        final T v = nonNullValueA();
        final Condition<T> cond = Condition.contradiction();
        newTestCase()
                .subject(v)
                .expression(value -> value.is(cond))
                .result(false)
                .name(cond.bind(v).name().toString())
                .expected("false")
                .actual("false")
                .run();
    }

    // -------------------------------------------------------------------------
    // hashCodeIs
    // -------------------------------------------------------------------------

    @Test
    void givenMatchingHash_whenHashCodeIs_thenTrue() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.hashCodeIs(v.hashCode()))
                .result(true)
                .name("hashCodeIs[" + v.hashCode() + "]")
                .expected(String.valueOf(v.hashCode()))
                .actual(String.valueOf(v.hashCode()))
                .run();
    }

    @Test
    void givenDifferentHash_whenHashCodeIs_thenFalse() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(b)
                .expression(value -> value.hashCodeIs(a.hashCode()))
                .result(false)
                .name("hashCodeIs[" + a.hashCode() + "]")
                .expected(String.valueOf(a.hashCode()))
                .actual(String.valueOf(b.hashCode()))
                .run();
    }

    // -------------------------------------------------------------------------
    // hashCodeIsNot
    // -------------------------------------------------------------------------

    @Test
    void givenMatchingHash_whenHashCodeIsNot_thenFalse() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.hashCodeIsNot(v.hashCode()))
                .result(false)
                .name("hashCodeIsNot[" + v.hashCode() + "]")
                .expected("not[" + v.hashCode() + "]")
                .actual(String.valueOf(v.hashCode()))
                .run();
    }

    @Test
    void givenDifferentHash_whenHashCodeIsNot_thenTrue() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(b)
                .expression(value -> value.hashCodeIsNot(a.hashCode()))
                .result(true)
                .name("hashCodeIsNot[" + a.hashCode() + "]")
                .expected("not[" + a.hashCode() + "]")
                .actual(String.valueOf(b.hashCode()))
                .run();
    }

    // -------------------------------------------------------------------------
    // toStringIs
    // -------------------------------------------------------------------------

    @Test
    void givenMatchingToString_whenToStringIs_thenTrue() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.toStringIs(v.toString()))
                .result(true)
                .name("toStringIs[" + described(v.toString()) + "]")
                .expected(v.toString())
                .actual(v.toString())
                .hint("Subject's toString() value equals expected")
                .run();
    }

    @Test
    void givenDifferentToString_whenToStringIs_thenFalse() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        final Diff.Pair diff = Diff.between(a.toString(), b.toString());
        newTestCase()
                .subject(b)
                .expression(value -> value.toStringIs(a.toString()))
                .result(false)
                .name("toStringIs[" + described(a.toString()) + "]")
                .expected(diff.expected().toString())
                .actual(diff.actual().toString())
                .hint("Subject's toString() value does not equal expected (first difference at index "
                        + diff.expected().firstDiffIndex().orElseThrow() + ")")
                .run();
    }

    // -------------------------------------------------------------------------
    // toStringIsNot
    // -------------------------------------------------------------------------

    @Test
    void givenMatchingToString_whenToStringIsNot_thenFalse() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.toStringIsNot(v.toString()))
                .result(false)
                .name("toStringIsNot[" + described(v.toString()) + "]")
                .expected("anything except " + described(v.toString()))
                .actual(v.toString())
                .hint("Subject's toString() value equals expected")
                .run();
    }

    @Test
    void givenDifferentToString_whenToStringIsNot_thenTrue() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        final Diff.Pair diff = Diff.between(a.toString(), b.toString());
        newTestCase()
                .subject(b)
                .expression(value -> value.toStringIsNot(a.toString()))
                .result(true)
                .name("toStringIsNot[" + described(a.toString()) + "]")
                .expected("anything except " + described(a.toString()))
                .actual(diff.actual().toString())
                .hint("Subject's toString() value does not equal expected (first difference at index "
                        + diff.expected().firstDiffIndex().orElseThrow() + ")")
                .run();
    }

    // -------------------------------------------------------------------------
    // satisfies
    // -------------------------------------------------------------------------

    @Test
    void givenAlwaysTrue_whenSatisfies_thenTrue() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.satisfies(o -> true))
                .result(true)
                .name("satisfies")
                .expected("satisfies predicate")
                .actual(described(v))
                .run();
    }

    @Test
    void givenAlwaysFalse_whenSatisfies_thenFalse() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.satisfies(o -> false))
                .result(false)
                .name("satisfies")
                .expected("satisfies predicate")
                .actual(described(v))
                .run();
    }

    @Test
    void givenNameAndAlwaysTrue_whenSatisfies_thenTrueWithName() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.satisfies("a hobbit", o -> true))
                .result(true)
                .name("satisfies[a hobbit]")
                .expected("a hobbit")
                .actual(described(v))
                .run();
    }

    @Test
    void givenNameAndAlwaysFalse_whenSatisfies_thenFalseWithName() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.satisfies("a hobbit", o -> false))
                .result(false)
                .name("satisfies[a hobbit]")
                .expected("a hobbit")
                .actual(described(v))
                .run();
    }

    @Test
    void givenNullName_whenSatisfiesOrDoesNotSatisfy_thenExceptionThrown() {

        final E value = expression(nonNullValueA());

        assertThrows(NullPointerException.class, () -> value.satisfies(null, o -> true));
        assertThrows(NullPointerException.class, () -> value.doesNotSatisfy(null, o -> true));
    }

    // -------------------------------------------------------------------------
    // isNotEqualTo
    // -------------------------------------------------------------------------

    @Test
    void givenSame_whenIsNotEqualTo_thenFalse() {
        T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.isNotEqualTo(v))
                .result(false)
                .name("isNotEqualTo[" + described(v) + "]")
                .expected("anything except " + described(v))
                .actual(described(v))
                .hint("Subject is equal to expected (using equals)")
                .run();
    }

    @Test
    void givenDifferent_whenIsNotEqualTo_thenTrue() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(b)
                .expression(value -> value.isNotEqualTo(a))
                .result(true)
                .name("isNotEqualTo[" + described(a) + "]")
                .expected("anything except " + described(a))
                .actual(described(b))
                .hint("Subject is not equal to expected (using equals)")
                .run();
    }

    @Test
    void givenNullComparator_whenIsNotEqualTo_thenFalse() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(b)
                .expression(value -> value.isNotEqualTo(a, null))
                .result(false)
                .name("isNotEqualTo[" + described(a) + ", (null)]")
                .expected("(always fails)")
                .actual(described(b))
                .hint("Cannot compare using a (null) comparator")
                .run();
    }

    @Test
    void givenEqualComparator_whenIsNotEqualTo_thenFalse() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(b)
                .expression(value -> value.isNotEqualTo(a, equalComparator))
                .result(false)
                .name("isNotEqualTo[" + described(a) + ", " + described(equalComparator) + "]")
                .expected("not[" + described(a) + "]")
                .actual(described(b))
                .hint("Subject is equal to expected (using comparator)")
                .run();
    }

    @Test
    void givenLessThanComparator_whenIsNotEqualTo_thenTrue() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(b)
                .expression(value -> value.isNotEqualTo(a, lessThanComparator))
                .result(true)
                .name("isNotEqualTo[" + described(a) + ", " + described(lessThanComparator) + "]")
                .expected("not[" + described(a) + "]")
                .actual(described(b))
                .hint("Subject is not equal to expected (using comparator)")
                .run();
    }

    @Test
    void givenGreaterThanComparator_whenIsNotEqualTo_thenTrue() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(b)
                .expression(value -> value.isNotEqualTo(a, greaterThanComparator))
                .result(true)
                .name("isNotEqualTo[" + described(a) + ", " + described(greaterThanComparator) + "]")
                .expected("not[" + described(a) + "]")
                .actual(described(b))
                .hint("Subject is not equal to expected (using comparator)")
                .run();
    }

    @Test
    void givenNull_whenIsNotEqualToNull_thenFalse() {
        newTestCase()
                .subject(null)
                .expression(value -> value.isNotEqualTo(null))
                .result(false)
                .name("isNotEqualTo[(null)]")
                .expected("not (null)")
                .actual("(null)")
                .hint("Subject is equal to expected (using equals)")
                .run();
    }

    @Test
    void givenWrappedValue_whenIsNotEqualTo_thenFalse() {

        final T v = nonNullValueA();
        final E wrapped = expression(v);

        newTestCase()
                .subject(v)
                .expression(value -> value.isNotEqualTo(wrapped))
                .result(false)
                .name("isNotEqualTo[" + described(wrapped) + "]")
                .expected("(always fails)")
                .actual(described(v))
                .hint(WRAPPED_VALUE)
                .run();
    }

    // -------------------------------------------------------------------------
    // doesNotSatisfy
    // -------------------------------------------------------------------------

    @Test
    void givenNameAndAlwaysTrue_whenDoesNotSatisfy_thenFalseWithName() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.doesNotSatisfy("a hobbit", o -> true))
                .result(false)
                .name("doesNotSatisfy[a hobbit]")
                .expected("not[a hobbit]")
                .actual(described(v))
                .run();
    }

    @Test
    void givenNameAndAlwaysFalse_whenDoesNotSatisfy_thenTrueWithName() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.doesNotSatisfy("a hobbit", o -> false))
                .result(true)
                .name("doesNotSatisfy[a hobbit]")
                .expected("not[a hobbit]")
                .actual(described(v))
                .run();
    }

    @Test
    void givenAlwaysTrue_whenDoesNotSatisfy_thenFalse() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.doesNotSatisfy(o -> true))
                .result(false)
                .name("doesNotSatisfy")
                .expected("does not satisfy predicate")
                .actual(described(v))
                .run();
    }

    @Test
    void givenAlwaysFalse_whenDoesNotSatisfy_thenTrue() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.doesNotSatisfy(o -> false))
                .result(true)
                .name("doesNotSatisfy")
                .expected("does not satisfy predicate")
                .actual(described(v))
                .run();
    }

    // -------------------------------------------------------------------------
    // markSecret
    // -------------------------------------------------------------------------

    @Test
    void whenMarkSecret_thenNameMasked() {

        final E value = expression(nonNullValueA());

        value.markSecret();

        assertTrue(value.isSecret());
        assertTrue(value.name().toString().contains("(secret)"), value.name().toString());
    }

    @Test
    void givenConditionAdded_whenMarkSecret_thenExceptionThrown() {

        final E value = expression(nonNullValueA()).isNotNull();

        assertThrows(PossibleSecretLeakException.class, value::markSecret);
    }

    @Test
    void givenSecretWithCondition_whenMarkSecretAgain_thenStillSecret() {

        final E value = expression(nonNullValueA());

        value.markSecret();
        value.isNotNull();
        value.markSecret();

        assertTrue(value.isSecret());
    }

    @Test
    void whenMarkSecret_thenParametersOfConditionsMasked() {

        final E value = expression(nonNullValueA());

        value.markSecret();
        value.isEqualTo(nonNullValueB());

        assertEquals("isEqualTo[(secret)]", value.children().getFirst().name().toString());
    }

    // -------------------------------------------------------------------------
    // isOneOf
    // -------------------------------------------------------------------------

    @Test
    final void givenEqualValue_whenIsOneOf_thenTrue() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(a)
                .expression(value -> value.isOneOf(a, b))
                .result(true)
                .name("isOneOf")
                .expected("one of " + described(List.of(a, b)))
                .actual(described(a))
                .hint(described(a) + " is one of " + described(List.of(a, b)))
                .run();
    }

    @Test
    final void givenOtherValue_whenIsOneOf_thenFalse() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(a)
                .expression(value -> value.isOneOf(b))
                .result(false)
                .name("isOneOf")
                .expected("one of " + described(List.of(b)))
                .actual(described(a))
                .hint(described(a) + " is not one of " + described(List.of(b)))
                .run();
    }

    @Test
    final void givenNullSubjectAndNullValue_whenIsOneOf_thenTrue() {
        newTestCase()
                .subject(null)
                .expression(value -> value.isOneOf((T) null))
                .result(true)
                .name("isOneOf")
                .expected("one of [(null)]")
                .actual("(null)")
                .hint("(null) is one of [(null)]")
                .run();
    }

    @Test
    final void givenNullSubject_whenIsOneOf_thenFalse() {
        final T b = nonNullValueB();
        newTestCase()
                .subject(null)
                .expression(value -> value.isOneOf(b))
                .result(false)
                .name("isOneOf")
                .expected("one of " + described(List.of(b)))
                .actual("(null)")
                .hint("(null) is not one of " + described(List.of(b)))
                .run();
    }

    // -------------------------------------------------------------------------
    // isIn
    // -------------------------------------------------------------------------

    @Test
    final void givenEqualValue_whenIsIn_thenTrue() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(a)
                .expression(value -> value.isIn(List.of(a, b)))
                .result(true)
                .name("isIn")
                .expected("one of " + described(List.of(a, b)))
                .actual(described(a))
                .hint(described(a) + " is one of " + described(List.of(a, b)))
                .run();
    }

    @Test
    final void givenOtherValue_whenIsIn_thenFalse() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(a)
                .expression(value -> value.isIn(List.of(b)))
                .result(false)
                .name("isIn")
                .expected("one of " + described(List.of(b)))
                .actual(described(a))
                .hint(described(a) + " is not one of " + described(List.of(b)))
                .run();
    }

    @Test
    final void givenNullSubjectAndNullValue_whenIsIn_thenTrue() {
        newTestCase()
                .subject(null)
                .expression(value -> value.isIn(Collections.singletonList(null)))
                .result(true)
                .name("isIn")
                .expected("one of [(null)]")
                .actual("(null)")
                .hint("(null) is one of [(null)]")
                .run();
    }

    @Test
    final void givenNullSubject_whenIsIn_thenFalse() {
        final T b = nonNullValueB();
        newTestCase()
                .subject(null)
                .expression(value -> value.isIn(List.of(b)))
                .result(false)
                .name("isIn")
                .expected("one of " + described(List.of(b)))
                .actual("(null)")
                .hint("(null) is not one of " + described(List.of(b)))
                .run();
    }

    @Test
    final void givenNullValues_whenIsIn_thenFalse() {
        final T a = nonNullValueA();
        newTestCase()
                .subject(a)
                .expression(value -> value.isIn(null))
                .result(false)
                .name("isIn")
                .expected("(always fails)")
                .actual(described(a))
                .hint("Cannot compare to (null) values")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotOneOf
    // -------------------------------------------------------------------------

    @Test
    final void givenEqualValue_whenIsNotOneOf_thenFalse() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(a)
                .expression(value -> value.isNotOneOf(a, b))
                .result(false)
                .name("isNotOneOf")
                .expected("none of " + described(List.of(a, b)))
                .actual(described(a))
                .hint(described(a) + " is one of " + described(List.of(a, b)))
                .run();
    }

    @Test
    final void givenOtherValue_whenIsNotOneOf_thenTrue() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(a)
                .expression(value -> value.isNotOneOf(b))
                .result(true)
                .name("isNotOneOf")
                .expected("none of " + described(List.of(b)))
                .actual(described(a))
                .hint(described(a) + " is not one of " + described(List.of(b)))
                .run();
    }

    @Test
    final void givenNullSubjectAndNullValue_whenIsNotOneOf_thenFalse() {
        newTestCase()
                .subject(null)
                .expression(value -> value.isNotOneOf((T) null))
                .result(false)
                .name("isNotOneOf")
                .expected("none of [(null)]")
                .actual("(null)")
                .hint("(null) is one of [(null)]")
                .run();
    }

    @Test
    final void givenNullSubject_whenIsNotOneOf_thenTrue() {
        final T b = nonNullValueB();
        newTestCase()
                .subject(null)
                .expression(value -> value.isNotOneOf(b))
                .result(true)
                .name("isNotOneOf")
                .expected("none of " + described(List.of(b)))
                .actual("(null)")
                .hint("(null) is not one of " + described(List.of(b)))
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotIn
    // -------------------------------------------------------------------------

    @Test
    final void givenEqualValue_whenIsNotIn_thenFalse() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(a)
                .expression(value -> value.isNotIn(List.of(a, b)))
                .result(false)
                .name("isNotIn")
                .expected("none of " + described(List.of(a, b)))
                .actual(described(a))
                .hint(described(a) + " is one of " + described(List.of(a, b)))
                .run();
    }

    @Test
    final void givenOtherValue_whenIsNotIn_thenTrue() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(a)
                .expression(value -> value.isNotIn(List.of(b)))
                .result(true)
                .name("isNotIn")
                .expected("none of " + described(List.of(b)))
                .actual(described(a))
                .hint(described(a) + " is not one of " + described(List.of(b)))
                .run();
    }

    @Test
    final void givenNullSubjectAndNullValue_whenIsNotIn_thenFalse() {
        newTestCase()
                .subject(null)
                .expression(value -> value.isNotIn(Collections.singletonList(null)))
                .result(false)
                .name("isNotIn")
                .expected("none of [(null)]")
                .actual("(null)")
                .hint("(null) is one of [(null)]")
                .run();
    }

    @Test
    final void givenNullSubject_whenIsNotIn_thenTrue() {
        final T b = nonNullValueB();
        newTestCase()
                .subject(null)
                .expression(value -> value.isNotIn(List.of(b)))
                .result(true)
                .name("isNotIn")
                .expected("none of " + described(List.of(b)))
                .actual("(null)")
                .hint("(null) is not one of " + described(List.of(b)))
                .run();
    }

    @Test
    final void givenNullValues_whenIsNotIn_thenFalse() {
        final T a = nonNullValueA();
        newTestCase()
                .subject(a)
                .expression(value -> value.isNotIn(null))
                .result(false)
                .name("isNotIn")
                .expected("(always fails)")
                .actual(described(a))
                .hint("Cannot compare to (null) values")
                .run();
    }
}
