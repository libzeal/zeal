package io.github.libzeal.zeal.values.sdk;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.values.core.ObjectValue;
import io.github.libzeal.zeal.values.core.test.ValueAssertion;
import io.github.libzeal.zeal.values.core.test.ValueTestCaseBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.Comparator;
import java.util.List;

import static io.github.libzeal.zeal.logic.format.ObjectFormatter.abbreviate;
import static io.github.libzeal.zeal.logic.format.ObjectFormatter.stringify;
import static io.github.libzeal.zeal.values.sdk.StandardMessages.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class BaseValueTest<T, E extends ObjectValue<T, E>> {

    protected abstract E expression(T value);

    protected abstract T nonNullValueA();

    protected abstract T nonNullValueB();

    public ValueTestCaseBuilder<T, E> newTestCase() {
        return ValueTestCaseBuilder.forValue(this::expression);
    }

    private static final class UnrelatedClass {
    }

    private Class<?> otherClass() {
        return UnrelatedClass.class;
    }

    private final Comparator<T> equalComparator = (a, b) -> 0;
    private final Comparator<T> lessThanComparator = (a, b) -> -1;
    private final Comparator<T> greaterThanComparator = (a, b) -> 1;

    @Test
    final void givenNoEvaluations_whenConstruct_thenCorrectEvaluation() {

        final T value = nonNullValueA();
        final E expression = expression(value);
        final Evaluation evaluation = expression.evaluate();
        final ValueAssertion<?> assertion = new ValueAssertion<>(evaluation);

        assertEquals(value, expression.subject());
        assertion.assertStateIs(true);
        assertion.assertCompoundExpectedValue("all pass");
        assertion.assertCompoundActualValueIs(0, 0, 0);
    }

    @Test
    final void givenNotNullFollowsAnotherEvaluation_whenEvaluate_thenNotNullPreemptsOtherEvaluation() {

        final E expression = expression(null);

        expression.isNull().isNotNull();

        final List<SkippableEvaluation> children = expression.evaluate().children();

        assertEquals(2, children.size());

        final Evaluated first = assertInstanceOf(Evaluated.class, children.get(0));
        final Skipped second = assertInstanceOf(Skipped.class, children.get(1));
        final ValueAssertion<?> firstAssertion = new ValueAssertion<>(first.evaluation());

        firstAssertion.assertStateIs(false);
        firstAssertion.assertNameIs("isNotNull");
        assertEquals("isNull", second.name());
        assertEquals(List.of(first.evaluation()), second.directCause().evaluations());
    }

    // ---- nullity ----

    @Test
    void givenNull_whenIsNull_thenTrue() {
        newTestCase()
                .subject(null)
                .expression(ObjectValue::isNull)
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
                .expression(ObjectValue::isNull)
                .result(false)
                .name("isNull")
                .expected("(null)")
                .actual(stringify(nonNullValueA()))
                .run();
    }

    @Test
    void givenNull_whenIsNotNull_thenFalse() {
        newTestCase()
                .subject(null)
                .expression(ObjectValue::isNotNull)
                .result(false)
                .name("isNotNull")
                .expected("not[(null)]")
                .actual("(null)")
                .run();
    }

    @Test
    void givenNonNull_whenIsNotNull_thenTrue() {
        newTestCase()
                .subject(nonNullValueA())
                .expression(ObjectValue::isNotNull)
                .result(true)
                .name("isNotNull")
                .expected("not[(null)]")
                .actual(stringify(nonNullValueA()))
                .run();
    }

    // ---- type ----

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
                .hint("Actual is exactly of type " + v.getClass())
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
                .expected("Always fail: cannot compare to (null) type")
                .actual(v.getClass().toString())
                .run();
    }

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
                .hint("Actual is a type other than " + otherClass())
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
                .expected("Always fail: cannot compare to (null) type")
                .actual(v.getClass().toString())
                .run();
    }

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
                .hint("Actual is exactly of type " + v.getClass() + " or a subtype of type " + v.getClass())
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
                .expected("Always fail: cannot compare to (null) type")
                .actual(v.getClass().toString())
                .run();
    }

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
                .hint("Actual is a type other than " + otherClass() + " and not a subtype of type " + otherClass())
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
                .expected("Always fail: cannot compare to (null) type")
                .actual(v.getClass().toString())
                .run();
    }

    // ---- exactly / equal ----

    @Test
    void givenSameValue_whenIsExactly_thenTrue() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.isExactly(v))
                .result(true)
                .name("isExactly[" + abbreviate(v) + "]")
                .expected(stringify(v))
                .actual(stringify(v))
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
                .name("isExactly[" + abbreviate(a) + "]")
                .expected(stringify(a))
                .actual(stringify(b))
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
                .run();
    }

    @Test
    void givenSameValue_whenIsNotExactly_thenFalse() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.isNotExactly(v))
                .result(false)
                .name("isNotExactly[" + abbreviate(v) + "]")
                .expected("not[" + stringify(v) + "]")
                .actual(stringify(v))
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
                .name("isNotExactly[" + abbreviate(a) + "]")
                .expected("not[" + stringify(a) + "]")
                .actual(stringify(b))
                .hint("Actual is not identical to " + a + " (using !=)")
                .run();
    }

    @Test
    void givenNull_whenIsNotExactlyNull_thenFalse() {
        newTestCase()
                .subject(null)
                .expression(value -> value.isNotExactly(null))
                .result(false)
                .name("isNotExactly[(null)]")
                .expected("not[(null)]")
                .actual("(null)")
                .run();
    }

    @Test
    void givenSameValue_whenIsEqualTo_thenTrue() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.isEqualTo(v))
                .result(true)
                .name("isEqualTo[" + abbreviate(v) + "]")
                .expected(stringify(v))
                .actual(stringify(v))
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
                .name("isEqualTo[" + abbreviate(a) + "]")
                .expected(stringify(a))
                .actual(stringify(b))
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
                .run();
    }

    // ---- condition ----

    @Test
    void givenNullCondition_whenIs_thenFalse() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.is(null))
                .result(false)
                .name("is[condition: (null)]")
                .expected(ALWAYS_FAIL_CANNOT_CHECK_TO_NULL_CONDITION)
                .actual(stringify(v))
                .hint(CANNOT_CHECK_USING_NULL_CONDITION)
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
                .name(cond.bind(v).name())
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
                .name(cond.bind(v).name())
                .expected("false")
                .actual("false")
                .run();
    }

    // ---- hashCode ----

    @Test
    void givenMatchingHash_whenHashCodeIs_thenTrue() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.hashCodeIs(v.hashCode()))
                .result(true)
                .name("hashCode == " + v.hashCode())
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
                .name("hashCode == " + a.hashCode())
                .expected(String.valueOf(a.hashCode()))
                .actual(String.valueOf(b.hashCode()))
                .run();
    }

    @Test
    void givenMatchingHash_whenHashCodeIsNot_thenFalse() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.hashCodeIsNot(v.hashCode()))
                .result(false)
                .name("hashCode != " + v.hashCode())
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
                .name("hashCode != " + a.hashCode())
                .expected("not[" + a.hashCode() + "]")
                .actual(String.valueOf(b.hashCode()))
                .run();
    }

    // ---- toString ----

    @Test
    void givenMatchingToString_whenToStringIs_thenTrue() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.toStringIs(v.toString()))
                .result(true)
                .name("toString().equals(" + abbreviate(v.toString()) + ")")
                .expected(v.toString())
                .actual(v.toString())
                .hint("Subject's toString() value equals " + abbreviate(v.toString()) + " (using subject.toString().equals(" + abbreviate(v.toString()) + "))")
                .run();
    }

    @Test
    void givenDifferentToString_whenToStringIs_thenFalse() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(b)
                .expression(value -> value.toStringIs(a.toString()))
                .result(false)
                .name("toString().equals(" + abbreviate(a.toString()) + ")")
                .expected(a.toString())
                .actual(b.toString())
                .run();
    }

    @Test
    void givenMatchingToString_whenToStringIsNot_thenFalse() {
        final T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.toStringIsNot(v.toString()))
                .result(false)
                .name("not[toString().equals(" + abbreviate(v.toString()) + ")]")
                .expected("not[" + v + "]")
                .actual(v.toString())
                .run();
    }

    @Test
    void givenDifferentToString_whenToStringIsNot_thenTrue() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(b)
                .expression(value -> value.toStringIsNot(a.toString()))
                .result(true)
                .name("not[toString().equals(" + abbreviate(a.toString()) + ")]")
                .expected("not[" + a + "]")
                .actual(b.toString())
                .hint("Subject's toString() value does not equal " + abbreviate(a.toString()) + " (using !subject.toString().equals(" + abbreviate(a.toString()) + "))")
                .run();
    }

    // ---- condition ----

    @Test
    void givenAlwaysTrue_whenSatisfies_thenTrue() {
        newTestCase()
                .subject(nonNullValueA())
                .expression(value -> value.satisfies(o -> true))
                .result(true)
                .name("condition")
                .expected("Condition satisfied")
                .actual("Condition satisfied")
                .run();
    }

    @Test
    void givenAlwaysFalse_whenSatisfies_thenFalse() {
        newTestCase()
                .subject(nonNullValueA())
                .expression(value -> value.satisfies(o -> false))
                .result(false)
                .name("condition")
                .expected("Condition satisfied")
                .actual("Condition unsatisfied")
                .run();
    }

    // ---- comparator ----

    @Test
    void givenNullComparator_whenIsEqualTo_thenFalse() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(b)
                .expression(value -> value.isEqualTo(a, null))
                .result(false)
                .name("isEqualTo[" + abbreviate(a) + ", comparator: (null)]")
                .expected(stringify(a))
                .actual(stringify(b))
                .hint(CANNOT_COMPARE_USING_NULL_COMPARATOR)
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
                .name("isEqualTo[" + abbreviate(a) + ", comparator: " + abbreviate(equalComparator) + "]")
                .expected(stringify(a))
                .actual(stringify(b))
                .run();
    }

// ---- isNotEqualTo ----

    @Test
    void givenSame_whenIsNotEqualTo_thenFalse() {
        T v = nonNullValueA();
        newTestCase()
                .subject(v)
                .expression(value -> value.isNotEqualTo(v))
                .result(false)
                .name("isNotEqualTo[" + abbreviate(v) + "]")
                .expected("not[" + stringify(v) + "]")
                .actual(stringify(v))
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
                .name("isNotEqualTo[" + abbreviate(a) + "]")
                .expected("not[" + stringify(a) + "]")
                .actual(stringify(b))
                .hint("Actual is not equal to " + abbreviate(a) + " (using !subject.equals(" + abbreviate(a) + "))")
                .run();
    }

    // ---- comparator not-equal ----

    @Test
    void givenNullComparator_whenIsNotEqualTo_thenFalse() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(b)
                .expression(value -> value.isNotEqualTo(a, null))
                .result(false)
                .name("isNotEqualTo[" + abbreviate(a) + ", comparator: (null)]")
                .expected(stringify(a))
                .actual(stringify(b))
                .hint(CANNOT_COMPARE_USING_NULL_COMPARATOR)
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
                .name("isNotEqualTo[" + abbreviate(a) + ", comparator: " + abbreviate(equalComparator) + "]")
                .expected(stringify(a))
                .actual(stringify(b))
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
                .name("isNotEqualTo[" + abbreviate(a) + ", comparator: " + abbreviate(lessThanComparator) + "]")
                .expected(stringify(a))
                .actual(stringify(b))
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
                .name("isNotEqualTo[" + abbreviate(a) + ", comparator: " + abbreviate(greaterThanComparator) + "]")
                .expected(stringify(a))
                .actual(stringify(b))
                .run();
    }

    // ---- doesNotSatisfy ----

    @Test
    void givenAlwaysTrue_whenDoesNotSatisfy_thenFalse() {
        newTestCase()
                .subject(nonNullValueA())
                .expression(value -> value.doesNotSatisfy(o -> true))
                .result(false)
                .name("not[condition]")
                .expected("Condition unsatisfied")
                .actual("Condition satisfied")
                .run();
    }

    @Test
    void givenAlwaysFalse_whenDoesNotSatisfy_thenTrue() {
        newTestCase()
                .subject(nonNullValueA())
                .expression(value -> value.doesNotSatisfy(o -> false))
                .result(true)
                .name("not[condition]")
                .expected("Condition unsatisfied")
                .actual("Condition unsatisfied")
                .run();
    }

    @Test
    void givenNull_whenIsNotEqualToNull_thenFalse() {
        newTestCase()
                .subject(null)
                .expression(value -> value.isNotEqualTo(null))
                .result(false)
                .name("isNotEqualTo[(null)]")
                .expected("not[(null)]")
                .actual("(null)")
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
                .name("isEqualTo[" + abbreviate(a) + ", comparator: " + abbreviate(lessThanComparator) + "]")
                .expected(stringify(a))
                .actual(stringify(b))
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
                .name("isEqualTo[" + abbreviate(a) + ", comparator: " + abbreviate(greaterThanComparator) + "]")
                .expected(stringify(a))
                .actual(stringify(b))
                .run();
    }
}
