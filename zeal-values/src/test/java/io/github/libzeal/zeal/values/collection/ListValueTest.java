package io.github.libzeal.zeal.values.collection;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.values.ObjectValueTest;
import org.junit.jupiter.api.Test;

import java.util.AbstractList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.IntStream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ListValueTest extends ObjectValueTest<List<String>, ListValue<String>>
    implements OrderedSequenceValueContract<List<String>, ListValue<String>> {

    @Override
    protected ListValue<String> expression(final List<String> value) {
        return new ListValue<>(value);
    }

    @Override
    protected List<String> nonNullValueA() {
        return List.of("foo");
    }

    @Override
    protected List<String> nonNullValueB() {
        return List.of("bar");
    }

    @Override
    public List<String> subjectOf(final String... elements) {
        return List.of(elements);
    }

    // -------------------------------------------------------------------------
    // includesAll
    // -------------------------------------------------------------------------

    @Test
    void givenAllDesiredPresentAndDuplicateSubjectElements_whenIncludesAll_thenTrue() {
        newTestCase()
            .subject(List.of("a", "a", "b"))
            .expression(value -> value.includesAll(List.of("a", "b")))
            .result(true)
            .name("includesAll")
            .expected("All desired elements found in subject")
            .actual("All desired elements found in subject")
            .hint("All desired elements found in subject")
            .run();
    }

    @Test
    void givenOneDesiredMissingAndDuplicateSubjectElements_whenIncludesAll_thenFalse() {
        newTestCase()
            .subject(List.of("a", "a", "b"))
            .expression(value -> value.includesAll(List.of("a", "c")))
            .result(false)
            .name("includesAll")
            .expected("All desired elements found in subject")
            .actual("At least one desired element not found in subject")
            .hint("The following desired elements were not found: [c]")
            .run();
    }

    @Test
    void givenManyDesiredAndOneMissing_whenIncludesAll_thenOnlyMissingElementReported() {

        final List<String> desired = IntStream.range(0, 25)
            .mapToObj(String::valueOf)
            .toList();

        newTestCase()
            .subject(desired.subList(0, 24))
            .expression(value -> value.includesAll(desired))
            .result(false)
            .name("includesAll")
            .expected("All desired elements found in subject")
            .actual("At least one desired element not found in subject")
            .hint("The following desired elements were not found: [24]")
            .run();
    }

    @Test
    void givenCollectionOfSubtype_whenIncludesAll_thenAccepted() {

        final List<Integer> integers = List.of(1, 2);
        final ListValue<Number> value = new ListValue<Number>(List.of(1, 2, 3)).includesAll(integers);

        assertTrue(value.evaluate(defaults()).isTrue());
    }

    // -------------------------------------------------------------------------
    // excludesAny
    // -------------------------------------------------------------------------

    @Test
    void givenOneDesiredMissingAndDuplicateSubjectElements_whenExcludesAny_thenTrue() {
        newTestCase()
            .subject(List.of("a", "a", "b"))
            .expression(value -> value.excludesAny(List.of("a", "c")))
            .result(true)
            .name("excludesAny")
            .expected("At least one desired element not found in subject")
            .actual("At least one desired element not found in subject")
            .hint("The following desired elements were not found: [c]")
            .run();
    }

    @Test
    void givenCollectionOfSubtype_whenExcludesAny_thenAccepted() {

        final List<Integer> integers = List.of(1, 4);
        final ListValue<Number> value = new ListValue<Number>(List.of(1, 2, 3)).excludesAny(integers);

        assertTrue(value.evaluate(defaults()).isTrue());
    }

    // -------------------------------------------------------------------------
    // includesExactly
    // -------------------------------------------------------------------------

    @Test
    void givenTwoOccurrences_whenIncludesExactlyTwice_thenTrue() {
        newTestCase()
            .subject(List.of("a", "a", "b"))
            .expression(value -> value.includesExactly("a", 2))
            .result(true)
            .name("includesExactly[a, 2]")
            .expected("found 'a' 2 times")
            .actual("found 'a' 2 times")
            .run();
    }

    // -------------------------------------------------------------------------
    // includes
    // -------------------------------------------------------------------------

    @Test
    void givenListNotPermittingNull_whenIncludesNull_thenFalse() {
        newTestCase()
            .subject(List.of("a", "b"))
            .expression(value -> value.includes(null))
            .result(false)
            .name("includes[(null)]")
            .expected("includes[(null)]")
            .actual("excludes[(null)]")
            .hint("Subject does not include '(null)'")
            .run();
    }

    @Test
    void givenListThrowingForNonNullNeedle_whenIncludes_thenExceptionPropagated() {

        final ListValue<String> value = new ListValue<>(listThrowingOnSearch("a", "b")).includes("a");

        assertThrows(NullPointerException.class, () -> value.evaluate(defaults()));
    }

    // -------------------------------------------------------------------------
    // excludes
    // -------------------------------------------------------------------------

    @Test
    void givenListNotPermittingNull_whenExcludesNull_thenTrue() {
        newTestCase()
            .subject(List.of("a", "b"))
            .expression(value -> value.excludes(null))
            .result(true)
            .name("excludes[(null)]")
            .expected("excludes[(null)]")
            .actual("excludes[(null)]")
            .hint("Subject does not include '(null)'")
            .run();
    }

    // -------------------------------------------------------------------------
    // lastIndexOfIs
    // -------------------------------------------------------------------------

    @Test
    void givenListNotPermittingNull_whenLastIndexOfNullIsMinusOne_thenTrue() {
        newTestCase()
            .subject(List.of("a", "b"))
            .expression(value -> value.lastIndexOfIs(null, -1))
            .result(true)
            .name("lastIndexOfIs[(null), -1]")
            .expected("-1")
            .actual("not found")
            .hint("Desired element last found at index -1")
            .run();
    }

    @Test
    void givenListThrowingForNonNullNeedle_whenLastIndexOfIs_thenExceptionPropagated() {

        final ListValue<String> value = new ListValue<>(listThrowingOnSearch("a", "b")).lastIndexOfIs("a", 0);

        assertThrows(NullPointerException.class, () -> value.evaluate(defaults()));
    }

    // -------------------------------------------------------------------------
    // includesAllOf
    // -------------------------------------------------------------------------

    @Test
    void givenListNotPermittingNull_whenIncludesAllOfWithNull_thenFalse() {
        newTestCase()
            .subject(List.of("a", "b"))
            .expression(value -> value.includesAllOf("a", null))
            .result(false)
            .name("includesAll")
            .expected("All desired elements found in subject")
            .actual("At least one desired element not found in subject")
            .hint("The following desired elements were not found: [(null)]")
            .run();
    }

    // -------------------------------------------------------------------------
    // Several checks
    // -------------------------------------------------------------------------

    @Test
    void givenNullSubject_whenSequenceChecks_thenFalseWithNullActual() {

        final List<Function<ListValue<String>, ListValue<String>>> checks = List.of(
            value -> value.isEmpty(),
            value -> value.isNotEmpty(),
            value -> value.hasSizeOf(0),
            value -> value.doesNotHaveSizeOf(0),
            value -> value.isLongerThan(0),
            value -> value.isLongerThanOrEqualTo(0),
            value -> value.isShorterThan(1),
            value -> value.isShorterThanOrEqualTo(1),
            value -> value.includes("a"),
            value -> value.includesAll(List.of("a")),
            value -> value.includesAllOf("a"),
            value -> value.includesAny(List.of("a")),
            value -> value.includesAnyOf("a"),
            value -> value.excludes("a"),
            value -> value.excludesAll(List.of("a")),
            value -> value.excludesAllOf("a"),
            value -> value.excludesAny(List.of("a")),
            value -> value.excludesAnyOf("a"),
            value -> value.includesExactly("a", 1),
            value -> value.includesOnce("a"),
            value -> value.includesMoreThan("a", 0),
            value -> value.includesMoreThanOrEqualTo("a", 1),
            value -> value.includesLessThan("a", 1),
            value -> value.includesLessThanOrEqualTo("a", 1),
            value -> value.hasAtIndex("a", 0),
            value -> value.doesNotHaveAtIndex("a", 0),
            value -> value.lastIndexOfIs("a", 0),
            value -> value.lastIndexOfIsNot("a", 0),
            value -> value.startsWith("a"),
            value -> value.doesNotStartWith("a"),
            value -> value.endsWith("a"),
            value -> value.doesNotEndWith("a"),
            value -> value.allSatisfy(e -> true),
            value -> value.anySatisfies(e -> true),
            value -> value.noneSatisfies(e -> false)
        );

        for (final Function<ListValue<String>, ListValue<String>> check : checks) {

            final Evaluation evaluation = check.apply(new ListValue<>(null)).evaluate(defaults()).evaluated().get(0);

            assertFalse(evaluation.isTrue(), evaluation.name().toString());
            assertEquals("(null)", evaluation.rationale().actual().toString(), evaluation.name().toString());
            assertFalse(evaluation.rationale().hint().isPresent(), evaluation.name().toString());
        }
    }

    // -------------------------------------------------------------------------
    // allSatisfy, anySatisfies, and noneSatisfies
    // -------------------------------------------------------------------------

    @Test
    void givenNullPredicate_whenSatisfy_thenExceptionThrown() {

        final ListValue<String> value = new ListValue<>(List.of("a"));

        assertThrows(NullPointerException.class, () -> value.allSatisfy(null));
        assertThrows(NullPointerException.class, () -> value.anySatisfies(null));
        assertThrows(NullPointerException.class, () -> value.noneSatisfies(null));
    }

    // -------------------------------------------------------------------------
    // allSatisfy
    // -------------------------------------------------------------------------

    @Test
    void givenNullElement_whenAllSatisfy_thenNullElementReported() {
        newTestCase()
            .subject(Arrays.asList("a", null))
            .expression(value -> value.allSatisfy(Objects::nonNull))
            .result(false)
            .name("allSatisfy")
            .expected("All elements satisfy condition")
            .actual("At least one element does not satisfy condition")
            .hint("The first element that does not satisfy condition: (null)")
            .run();
    }

    @Test
    void givenManyElementsDoNotSatisfy_whenAllSatisfy_thenFirstElementReported() {

        final List<String> subject = IntStream.range(0, 25)
            .mapToObj(String::valueOf)
            .toList();

        newTestCase()
            .subject(subject)
            .expression(value -> value.allSatisfy(e -> false))
            .result(false)
            .name("allSatisfy")
            .expected("All elements satisfy condition")
            .actual("At least one element does not satisfy condition")
            .hint("The first element that does not satisfy condition: 0")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesAny
    // -------------------------------------------------------------------------

    @Test
    void givenCollectionOfSubtype_whenIncludesAny_thenAccepted() {

        final List<Integer> integers = List.of(1, 4);
        final ListValue<Number> value = new ListValue<Number>(List.of(1, 2, 3)).includesAny(integers);

        assertTrue(value.evaluate(defaults()).isTrue());
    }

    // -------------------------------------------------------------------------
    // excludesAll
    // -------------------------------------------------------------------------

    @Test
    void givenCollectionOfSubtype_whenExcludesAll_thenAccepted() {

        final List<Integer> integers = List.of(4, 5);
        final ListValue<Number> value = new ListValue<Number>(List.of(1, 2, 3)).excludesAll(integers);

        assertTrue(value.evaluate(defaults()).isTrue());
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    // A list that fails when searched, which ensures that only a null needle is treated as not found
    private static List<String> listThrowingOnSearch(final String... elements) {

        final List<String> list = List.of(elements);

        return new AbstractList<>() {

            @Override
            public String get(final int index) {
                return list.get(index);
            }

            @Override
            public int size() {
                return list.size();
            }

            @Override
            public int indexOf(final Object o) {
                throw new NullPointerException("Searched");
            }

            @Override
            public int lastIndexOf(final Object o) {
                throw new NullPointerException("Searched");
            }
        };
    }
}
