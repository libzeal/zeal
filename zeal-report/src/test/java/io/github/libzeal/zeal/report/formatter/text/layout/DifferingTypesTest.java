package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.Conditions;
import io.github.libzeal.zeal.logic.unary.Statement;
import io.github.libzeal.zeal.report.describe.DescriptionText;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class DifferingTypesTest {

    static Stream<Arguments> lookalikes() {
        return Stream.of(
                arguments(1, 1L, "1 (Integer)", "1 (Long)"),
                arguments(1, "1", "1 (Integer)", "1 (String)"),
                arguments(null, "(null)", "(null)", "(null) (String)"),
                arguments(List.of(1), Set.of(1), "[1] (List)", "[1] (Set)"),
                arguments(List.of(1), "[1]", "[1] (List)", "[1] (String)"),
                arguments(List.of(1), new Integer[]{1}, "[1] (List)", "[1] (Integer[])"),
                arguments(Map.of("a", 1), "{a=1}", "{a=1} (Map)", "{a=1} (String)"),
                arguments(new int[]{1}, new long[]{1}, "[1] (int[])", "[1] (long[])"),
                arguments(new Object[]{1, "2"}, new Object[]{1, 2}, "[1, 2 (String)]", "[1, 2 (Integer)]"),
                arguments(List.of(1, 2), new ArrayList<>(List.of(1, 2L)), "[1, 2 (Integer)]", "[1, 2 (Long)]"),
                arguments(Arrays.asList(1, null), Arrays.asList(1L, null), "[1 (Integer), (null)]", "[1 (Long), (null)]"),
                arguments(List.of(List.of(1)), List.of(List.of(1L)), "[[1 (Integer)]]", "[[1 (Long)]]"),
                arguments(Map.of("a", 1), Map.of("a", 1L), "{a=1 (Integer)}", "{a=1 (Long)}"),
                arguments(Map.of(1, "a"), Map.of(1L, "a"), "{1 (Integer)=a}", "{1 (Long)=a}"),
                arguments(
                        new Shire.Ring(), new Mordor.Ring(),
                        "One Ring (" + Shire.Ring.class.getName() + ")", "One Ring (" + Mordor.Ring.class.getName() + ")"
                )
        );
    }

    private static RootCause compare(final Object actual, final Object expected) {
        return rootCause(Conditions.equalTo(expected).bind(actual));
    }

    private static RootCause rootCause(final Expression expression) {
        return RootCause.of(expression.evaluate(defaults()).cause().traces().getFirst());
    }

    private static void assertShown(final String actual, final String expected, final RootCause rootCause) {
        assertEquals(actual, DescriptionText.of(rootCause.actual()));
        assertEquals(expected, DescriptionText.of(rootCause.expected()));
    }

    @ParameterizedTest
    @MethodSource("lookalikes")
    void givenValuesThatLookTheSame_whenNotEqual_thenDifferingTypesShown(
            final Object actual,
            final Object expected,
            final String actualText,
            final String expectedText
    ) {
        assertShown(actualText, expectedText, compare(actual, expected));
    }

    @Test
    void givenAnonymousType_whenNotEqual_thenFullNameOfTypeShown() {

        final Object ring = new Object() {
            @Override
            public String toString() {
                return "One Ring";
            }
        };

        assertShown("One Ring (" + ring.getClass().getName() + ")", "One Ring (String)", compare(ring, "One Ring"));
    }

    @Test
    void givenValuesOfSameTypeThatLookTheSame_whenNotEqual_thenNoTypeShown() {
        assertShown("One Ring", "One Ring", compare(new Shire.Ring(), new Shire.Ring()));
    }

    @Test
    void givenEqualPrimitiveArrays_whenNotIdentical_thenNoTypeShown() {
        assertShown("[1]", "[1]", rootCause(Conditions.exactly(new int[]{1}).bind(new int[]{1})));
    }

    @Test
    void givenValuesThatLookDifferent_whenNotEqual_thenNoTypeShown() {
        assertShown("1", "2", compare(1, 2L));
    }

    @Test
    void givenListsOfDifferentSizesThatLookTheSame_whenNotEqual_thenNoTypeShown() {
        assertShown("[a, b]", "[a, b]", compare(List.of("a, b"), List.of("a", "b")));
    }

    @Test
    void givenMoreElementsThanCaptured_whenNotEqual_thenOmittedElementsStillCounted() {

        final List<Integer> integers = IntStream.range(0, 2_000).boxed().toList();
        final List<Object> longFirst = new ArrayList<>(integers);
        longFirst.set(0, 0L);

        final String text = DescriptionText.of(compare(integers, longFirst).actual());

        assertTrue(text.startsWith("[0 (Integer), 1, 2, "), text);
        assertTrue(text.endsWith("...] (+1000 more)"), text);
    }

    @Test
    void givenNegatedCheckThatFails_whenRootCause_thenNoTypeShown() {
        assertShown("1", "anything except 1", rootCause(Conditions.equalTo(1).negated("isNotEqualTo").bind(1)));
    }

    @Test
    void givenStatementsWithValues_whenLookTheSame_thenOnlyDifferingTypesShown() {

        final Condition<Integer> condition = ConditionBuilder.<Integer>of(i -> false)
                .expected(Statement.of("ring = ").value("One").literal(" of ").value(1L))
                .actual(context -> Statement.of("ring = ").value("One").literal(" of ").value(context.subject()))
                .build();

        assertShown("ring = One of 1 (Integer)", "ring = One of 1 (Long)", rootCause(condition.bind(1)));
    }

    @Test
    void givenPhrasesWithDifferentParts_whenAddedTo_thenNoTypeAdded() {

        final Description value = Phrase.of("ring = ").append(Description.of(1));
        final Description text = Phrase.of("ring = ").literal("1");
        final Description alone = Phrase.of("ring = 1");

        assertEquals("ring = 1", DescriptionText.of(DifferingTypes.addedTo(value, text)));
        assertEquals("ring = 1", DescriptionText.of(DifferingTypes.addedTo(value, alone)));
        assertEquals("ring = 1", DescriptionText.of(DifferingTypes.addedTo(value, Description.of("ring = 1"))));
    }

    @Test
    void givenFewerElementsInOther_whenAddedTo_thenRemainingElementsKept() {
        assertEquals("[1 (Integer), 2]", typed(List.of(1, 2), List.of(1L)));
        assertEquals("{}", typed(Map.of(), Map.of(1, 2)));
        assertEquals("{a=1}", typed(Map.of("a", 1), Map.of()));
    }

    @Test
    void givenSecret_whenAddedTo_thenNoTypeAdded() {

        final Description secret = Description.of(1).masked();

        assertEquals("(secret)", DescriptionText.of(DifferingTypes.addedTo(secret, Description.of(1L))));
        assertEquals("1", DescriptionText.of(DifferingTypes.addedTo(Description.of(1), secret)));
    }

    @Test
    void givenConditionNames_whenAddedTo_thenOnlyDifferingTypesOfArgumentsShown() {

        final Description name = ConditionName.of("hasAtIndex", 1, 2);
        final Description other = ConditionName.of("hasAtIndex", 1L, 2);

        assertEquals("hasAtIndex[1 (Integer), 2]", DescriptionText.of(DifferingTypes.addedTo(name, other)));
        assertEquals("hasAtIndex[1 (Long), 2]", DescriptionText.of(DifferingTypes.addedTo(other, name)));
    }

    @Test
    void givenConditionNameAndValue_whenAddedTo_thenNoTypeAdded() {

        final Description name = ConditionName.of("isNull");

        assertEquals("isNull", DescriptionText.of(DifferingTypes.addedTo(name, Description.of("isNull"))));
        assertEquals("isNull", DescriptionText.of(DifferingTypes.addedTo(Description.of("isNull"), name)));
    }

    private static String typed(final Object value, final Object other) {
        return DescriptionText.of(DifferingTypes.addedTo(Description.of(value), Description.of(other)));
    }

    private static final class Shire {
        private static final class Ring {
            @Override
            public String toString() {
                return "One Ring";
            }
        }
    }

    private static final class Mordor {
        private static final class Ring {
            @Override
            public String toString() {
                return "One Ring";
            }
        }
    }

    @Test
    void givenTextOfSameTypeAsSequence_whenAddedTo_thenNoTypeAdded() {

        final Description list = new Description.Sequence(List.of(Description.of(1)), 0, List.class);
        final Description text = new Description.Text("[1]", 0, List.class);

        assertEquals(list, DifferingTypes.addedTo(list, text));
        assertEquals(text, DifferingTypes.addedTo(text, list));
    }

    @Test
    void givenTextOfSameTypeAsMap_whenAddedTo_thenNoTypeAdded() {

        final Description map = new Description.Map(List.of(), 1, Map.class);
        final Description text = new Description.Text("{...}", 0, Map.class);

        assertEquals(map, DifferingTypes.addedTo(map, text));
        assertEquals(text, DifferingTypes.addedTo(text, map));
    }

    @Test
    void givenNegated_whenAddedTo_thenNoTypeAdded() {

        final Description negated = new Description.Negated(Description.of(1));

        assertEquals(negated, DifferingTypes.addedTo(negated, Description.of(1L)));
        assertEquals(Description.of(1L), DifferingTypes.addedTo(Description.of(1L), negated));
    }
}
