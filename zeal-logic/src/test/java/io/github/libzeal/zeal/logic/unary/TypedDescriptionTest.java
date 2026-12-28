package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.evaluation.Rationale;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.AbstractCollection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class TypedDescriptionTest {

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

    private static Rationale compare(final Object actual, final Object expected) {
        return Conditions.equalTo(expected).bind(actual).evaluate(defaults()).rationale();
    }

    @ParameterizedTest
    @MethodSource("lookalikes")
    void givenValuesThatLookTheSame_whenNotEqual_thenDifferingTypesShown(
            final Object actual,
            final Object expected,
            final String actualText,
            final String expectedText
    ) {

        final Rationale rationale = compare(actual, expected);

        assertEquals(actualText, rationale.actual().text());
        assertEquals(expectedText, rationale.expected().text());
    }

    @Test
    void givenAnonymousType_whenNotEqual_thenFullNameOfTypeShown() {

        final Object ring = new Object() {
            @Override
            public String toString() {
                return "One Ring";
            }
        };

        assertEquals("One Ring (" + ring.getClass().getName() + ")", compare(ring, "One Ring").actual().text());
    }

    @Test
    void givenValuesOfSameTypeThatLookTheSame_whenNotEqual_thenNoTypeShown() {

        final Rationale rationale = compare(new Shire.Ring(), new Shire.Ring());

        assertEquals("One Ring", rationale.actual().text());
        assertEquals("One Ring", rationale.expected().text());
    }

    @Test
    void givenEqualPrimitiveArrays_whenNotIdentical_thenNoTypeShown() {

        final Rationale rationale = Conditions.exactly(new int[]{1}).bind(new int[]{1}).evaluate(defaults()).rationale();

        assertEquals("[1]", rationale.actual().text());
        assertEquals("[1]", rationale.expected().text());
    }

    @Test
    void givenValuesThatLookDifferent_whenNotEqual_thenNoTypeShown() {

        final Rationale rationale = compare(1, 2L);

        assertEquals("1", rationale.actual().text());
        assertEquals("2", rationale.expected().text());
    }

    @Test
    void givenListsOfDifferentSizesThatLookTheSame_whenNotEqual_thenElementsDescribed() {

        final Rationale rationale = compare(List.of("a, b"), List.of("a", "b"));

        assertEquals("[a, b]", rationale.actual().text());
        assertEquals("[a, b]", rationale.expected().text());
    }

    @Test
    void givenMoreElementsThanCaptured_whenNotEqual_thenOmittedElementsStillCounted() {

        final List<Integer> integers = IntStream.range(0, 2_000).boxed().toList();
        final List<Object> longFirst = new ArrayList<>(integers);
        longFirst.set(0, 0L);

        final String text = compare(integers, longFirst).actual().text();

        assertTrue(text.startsWith("[0 (Integer), 1, 2, "));
        assertTrue(text.endsWith("...] (+1000 more)"));
    }

    @Test
    void givenChecksThatPassOrAreNegated_whenEvaluate_thenNoTypeShown() {

        final Condition<Object> equalToLong = Conditions.equalTo(1L);

        assertEquals("1", equalToLong.bind(1L).evaluate(defaults()).rationale().actual().text());
        assertEquals("1", equalToLong.negated("isNotEqualTo").bind(1).evaluate(defaults()).rationale().actual().text());
    }

    @Test
    void givenStatementsWithValues_whenLookTheSame_thenOnlyDifferingTypesShown() {

        final Rationale rationale = ConditionBuilder.<Integer>of(i -> false)
                .expected(Statement.of("ring = ").value("One").literal(" of ").value(1L))
                .actual(context -> Statement.of("ring = ").value("One").literal(" of ").value(context.subject()))
                .build()
                .bind(1)
                .evaluate(defaults())
                .rationale();

        assertEquals("ring = One of 1 (Long)", rationale.expected().text());
        assertEquals("ring = One of 1 (Integer)", rationale.actual().text());
    }

    @Test
    void givenStatementsWithDifferentParts_whenLookTheSame_thenNoTypeShown() {

        final Statement value = Statement.of("ring = ").value(1);
        final Statement text = Statement.of("ring = ").literal("1");
        final Statement alone = Statement.of("ring = 1");

        assertEquals("ring = 1", value.withTypesUnlike(text).describe(Capture.FULL).text());
        assertSame(value, value.withTypesUnlike(alone));
    }

    @Test
    void givenElementsOnlyReadableOnce_whenNotEqual_thenDescribedWithoutTypes() {
        assertEquals("[1]", TypedDescription.of(new ReadableOnce(), new ReadableOnce()).text());
    }

    @Test
    void givenFewerElementsReadThanDescribed_whenOf_thenRemainingElementsKept() {
        assertEquals("[1 (Integer), 2]", TypedDescription.of(List.of(1, 2), List.of(1L)).text());
        assertEquals("{}", TypedDescription.of(Map.of(), Map.of(1, 2)).text());
        assertEquals("{a=1}", TypedDescription.of(Map.of("a", 1), Map.of()).text());
    }

    private static final class ReadableOnce extends AbstractCollection<Object> {

        private boolean isRead = false;

        @Override
        public Iterator<Object> iterator() {

            if (isRead) {
                throw new IllegalStateException("Already read");
            }

            isRead = true;

            return Collections.<Object>singleton(1).iterator();
        }

        @Override
        public int size() {
            return 1;
        }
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
    void givenDifferentTypes_whenMasked_thenTypeHidden() {
        assertEquals("(secret)", TypedDescription.of(1, 1L).masked().text());
    }
}
