package io.github.libzeal.zeal.report.text.layout;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class DescriptionTextTest {

    static Stream<Arguments> descriptions() {
        return Stream.of(
                arguments("(null)", Description.of(null)),
                arguments("(secret)", Description.of("mellon").masked()),
                arguments("Frodo", Description.of("Frodo")),
                arguments("Fro...", new Description.Text("Fro", 2, String.class)),
                arguments("[]", Description.of(List.of())),
                arguments("[Frodo, (null)]", Description.of(Arrays.asList("Frodo", null))),
                arguments("[Frodo, ...] (+3 more)", new Description.Sequence(List.of(Description.of("Frodo")), 3, List.class)),
                arguments("{Frodo=[1, 2]}", Description.of(Map.of("Frodo", List.of(1, 2)))),
                arguments("{...} (+4 more)", new Description.Map(List.of(), 4, Map.class)),
                arguments("Sam", Diff.between("Sam", "Pam").expected()),
                arguments("Bearer: Frodo", Phrase.of("Bearer: ").append(Description.of("Frodo"))),
                arguments("not[[Mordor]]", new Description.Negated(Description.of(List.of("Mordor"))))
        );
    }

    @ParameterizedTest
    @MethodSource("descriptions")
    void givenDescription_whenOf_thenTextCreated(final String expected, final Description description) {
        assertEquals(expected, DescriptionText.of(description));
    }

    @Test
    void givenDiffWithOmittedStretch_whenOf_thenEllipsisInItsPlace() {

        final String same = "a".repeat(20_000);
        final String text = DescriptionText.of(Diff.between(same + "Sam", same + "Pam").expected());

        assertTrue(text.contains("..."), text);
        assertTrue(text.endsWith("Sam"), text);
    }

    @Test
    void givenManyLongElements_whenOf_thenTextCut() {

        final Description element = Description.of("a".repeat(9_000));
        final String text = DescriptionText.of(
                new Description.Sequence(Collections.nCopies(3, element), 2, List.class)
        );

        assertEquals(10_000 + "... (+2 more)".length(), text.length());
        assertTrue(text.endsWith("a... (+2 more)"), text);
    }
}
