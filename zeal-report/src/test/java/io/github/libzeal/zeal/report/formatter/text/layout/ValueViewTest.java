package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.describe.Description.Negated;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.report.describe.DescriptionText;
import io.github.libzeal.zeal.report.formatter.text.block.Space;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ValueViewTest {

    private static Stream<Description> descriptions() {
        return Stream.of(
                Description.of(null),
                new Description.Secret(),
                Description.of("Frodo"),
                Diff.between("Frodo", "Fredo").expected(),
                Description.of(List.of("Frodo", "Sam")),
                Description.of(Map.of("ring", "Frodo")),
                Phrase.of("Key ").value("ring"),
                ConditionName.of("includes", "Frodo"),
                new Negated(Description.of("Frodo")),
                new Negated(new Negated(Description.of(List.of("Frodo"))))
        );
    }

    @ParameterizedTest
    @MethodSource("descriptions")
    void givenDescription_whenOf_thenViewShowsItsText(final Description description) {
        assertEquals(
                DescriptionText.of(description),
                ValueView.of(description).block(1).render(Space.of(200)).toString()
        );
    }
}
