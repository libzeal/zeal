package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.describe.CharacterMatcher;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.*;

class StringEqualityBuilderTest {

    private record Person(String name) {
    }

    // -------------------------------------------------------------------------
    // observing
    // -------------------------------------------------------------------------

    @Test
    void givenNullObservation_whenObserving_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> StringEqualityBuilder.observing(null));
    }

    @Test
    void givenObservedString_whenEvaluate_thenObservedStringCompared() {

        final Condition<Person> condition = StringEqualityBuilder.observing(Person::name)
                .equalTo("Ada Lovelace")
                .name("hasName")
                .hint("Person has the wrong name")
                .explanation("Person has the right name")
                .build();

        final Evaluation failed = condition.bind(new Person("Ada Lovelase")).evaluate(defaults());
        final Evaluation passed = condition.bind(new Person("Ada Lovelace")).evaluate(defaults());

        assertFalse(failed.isTrue());
        assertEquals("hasName", failed.name().toString());
        assertHint("Person has the wrong name (first difference at index 10)", failed);

        assertTrue(passed.isTrue());
        assertHint("Person has the right name", passed);
    }

    @Test
    void givenDifferentStrings_whenEvaluate_thenObservedOnce() {

        final AtomicInteger observations = new AtomicInteger();
        final Function<Person, String> name = person -> {
            observations.incrementAndGet();
            return person.name();
        };

        StringEqualityBuilder.observing(name).equalTo("foo").build().bind(new Person("bar")).evaluate(defaults());

        assertEquals(1, observations.get());
    }

    @Test
    void givenNullObservedString_whenEvaluate_thenFailsWithoutIndex() {

        final Evaluation evaluation = StringEqualityBuilder.observing(Person::name)
                .equalTo("foo")
                .build()
                .bind(new Person(null))
                .evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertPlain("foo", "(null)", evaluation.rationale());
        assertHint("Subject is not equal to expected", evaluation);
    }

    // -------------------------------------------------------------------------
    // Null arguments
    // -------------------------------------------------------------------------

    @Test
    void givenNullText_whenSet_thenExceptionThrown() {

        final StringEqualityBuilder<String> builder = StringEqualityBuilder.equalTo("foo");

        assertThrows(NullPointerException.class, () -> builder.name((String) null));
        assertThrows(NullPointerException.class, () -> builder.name((Description) null));
        assertThrows(NullPointerException.class, () -> builder.negatedExpected((String) null));
        assertThrows(NullPointerException.class, () -> builder.negatedExpected((Statement) null));
        assertThrows(NullPointerException.class, () -> builder.hint(null));
        assertThrows(NullPointerException.class, () -> builder.explanation(null));
    }

    // -------------------------------------------------------------------------
    // equalTo
    // -------------------------------------------------------------------------

    @Test
    void givenEqualStrings_whenEvaluate_thenPassesWithPlainValues() {

        final Evaluation evaluation = StringEqualityBuilder.equalTo("foo").build().bind("foo").evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertEquals("isEqualTo[foo]", evaluation.name().toString());
        assertPlain("foo", "foo", evaluation.rationale());
        assertHint("Subject is equal to expected", evaluation);
    }

    @Test
    void givenDifferentStrings_whenEvaluate_thenFailsWithDiff() {

        final Evaluation evaluation = StringEqualityBuilder.equalTo("Hello, world!")
                .build()
                .bind("Hello, wrld!")
                .evaluate(defaults());

        final Rationale rationale = evaluation.rationale();
        final Diff.Pair diff = Diff.between("Hello, world!", "Hello, wrld!");

        assertFalse(evaluation.isTrue());
        assertEquals(diff.expected(), rationale.expected());
        assertEquals(diff.actual(), rationale.actual());
        assertTrue(Diff.isPair((Diff) rationale.expected(), (Diff) rationale.actual()));
        assertHint("Subject is not equal to expected (first difference at index 8)", evaluation);
    }

    @Test
    void givenNullExpected_whenEvaluate_thenOnlyNullPasses() {

        final Condition<String> condition = StringEqualityBuilder.equalTo(null).nullable().build();
        final Evaluation failed = condition.bind("foo").evaluate(defaults());

        assertTrue(condition.bind(null).evaluate(defaults()).isTrue());
        assertFalse(failed.isTrue());
        assertPlain("(null)", "foo", failed.rationale());
        assertHint("Subject is not equal to expected", failed);
    }

    @Test
    void givenEqualStrings_whenNegated_thenFailsWithPlainValues() {

        final Evaluation evaluation = StringEqualityBuilder.equalTo("foo")
                .build()
                .negated("isNot")
                .bind("foo")
                .evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertEquals("isNot", evaluation.name().toString());
        assertPlain("anything except foo", "foo", evaluation.rationale());
        assertHint("Subject is equal to expected", evaluation);
    }

    // -------------------------------------------------------------------------
    // nullable
    // -------------------------------------------------------------------------

    @Test
    void givenNullSubjectAndNotNullable_whenEvaluate_thenFailsWithoutHint() {

        final Evaluation evaluation = StringEqualityBuilder.equalTo("foo").build().bind(null).evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertPlain("foo", "(null)", evaluation.rationale());
        assertTrue(evaluation.rationale().hint().isEmpty());
    }

    @Test
    void givenNullSubjectAndNullable_whenEvaluate_thenFailsWithoutIndex() {

        final Evaluation evaluation = StringEqualityBuilder.equalTo("foo").nullable().build().bind(null).evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertPlain("foo", "(null)", evaluation.rationale());
        assertHint("Subject is not equal to expected", evaluation);
    }

    // -------------------------------------------------------------------------
    // negatedExpected
    // -------------------------------------------------------------------------

    @Test
    void givenNegatedExpectedDescription_whenNegated_thenNegatedExpectedUsed() {

        final Description negatedExpected = Description.of(List.of("Sam", "Merry"));
        final Evaluation evaluation = StringEqualityBuilder.equalTo("Frodo")
                .negatedExpected(Statement.of(negatedExpected))
                .build()
                .negated("isNot")
                .bind("Frodo")
                .evaluate(defaults());

        assertEquals(negatedExpected, evaluation.rationale().expected());
    }

    @Test
    void givenDifferentStrings_whenNegated_thenPassesWithNegatedExpected() {

        final Evaluation evaluation = StringEqualityBuilder.equalTo("foo")
                .negatedExpected("another name")
                .build()
                .negated("isNot")
                .bind("fob")
                .evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertEquals("another name", evaluation.rationale().expected().toString());
        assertEquals("fob", evaluation.rationale().actual().toString());
        assertHint("Subject is not equal to expected (first difference at index 2)", evaluation);
    }

    // -------------------------------------------------------------------------
    // build
    // -------------------------------------------------------------------------

    @Test
    void givenBuiltCondition_whenBuilderChanged_thenConditionUnchanged() {

        final StringEqualityBuilder<String> builder = StringEqualityBuilder.equalTo("foo").name("before").hint("before");
        final Condition<String> condition = builder.build();

        builder.name("after").hint("after");

        final Evaluation evaluation = condition.bind("bar").evaluate(defaults());

        assertEquals("before", evaluation.name().toString());
        assertHint("before (first difference at index 0)", evaluation);
    }

    @Test
    void givenBuiltCondition_whenBuilderIgnoresCaseLater_thenConditionUnchanged() {

        final StringEqualityBuilder<String> builder = StringEqualityBuilder.equalTo("foo");
        final Condition<String> condition = builder.build();

        builder.ignoringCase();

        assertFalse(condition.bind("FOO").evaluate(defaults()).isTrue());
    }

    // -------------------------------------------------------------------------
    // ignoringCase
    // -------------------------------------------------------------------------

    @Test
    void givenDifferentCase_whenIgnoringCase_thenPasses() {

        final Evaluation evaluation = StringEqualityBuilder.equalTo("Foo").ignoringCase().build().bind("foo").evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertEquals("isEqualToIgnoringCase[Foo]", evaluation.name().toString());
        assertPlain("Foo", "foo", evaluation.rationale());
        assertHint("Subject is equal to expected, ignoring case", evaluation);
    }

    @Test
    void givenDifferentStrings_whenIgnoringCase_thenOnlyRealDifferenceShown() {

        final Evaluation evaluation = StringEqualityBuilder.equalTo("Hello World")
                .ignoringCase()
                .build()
                .bind("hello Worl")
                .evaluate(defaults());

        final Diff.Pair diff = Diff.between("Hello World", "hello Worl", CharacterMatcher.IGNORING_CASE);

        assertFalse(evaluation.isTrue());
        assertEquals(diff.expected(), evaluation.rationale().expected());
        assertEquals(diff.actual(), evaluation.rationale().actual());
        assertHint("Subject is not equal to expected, ignoring case (first difference at index 10)", evaluation);
    }

    @Test
    void givenDifferentCase_whenIgnoringCaseNegated_thenFails() {

        final Evaluation evaluation = StringEqualityBuilder.equalTo("Foo")
                .ignoringCase()
                .build()
                .negated("isNot")
                .bind("foo")
                .evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertPlain("anything except Foo, ignoring case", "foo", evaluation.rationale());
    }

    @Test
    void givenNulls_whenIgnoringCase_thenOnlyNullEqualsNull() {

        final Condition<String> isNull = StringEqualityBuilder.equalTo(null).ignoringCase().nullable().build();
        final Condition<String> isFoo = StringEqualityBuilder.equalTo("foo").ignoringCase().nullable().build();

        assertTrue(isNull.bind(null).evaluate(defaults()).isTrue());
        assertFalse(isNull.bind("foo").evaluate(defaults()).isTrue());
        assertFalse(isFoo.bind(null).evaluate(defaults()).isTrue());
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static void assertPlain(final String expected, final String actual, final Rationale rationale) {
        assertEquals(expected, rationale.expected().toString());
        assertEquals(actual, rationale.actual().toString());
        assertFalse(rationale.expected() instanceof Diff);
        assertFalse(rationale.actual() instanceof Diff);
    }

    private static void assertHint(final String hint, final Evaluation evaluation) {
        assertEquals(hint, evaluation.rationale().hint().map(Description::toString).orElse(null));
    }
}
