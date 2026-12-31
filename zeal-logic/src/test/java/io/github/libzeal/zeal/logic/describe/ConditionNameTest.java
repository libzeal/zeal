package io.github.libzeal.zeal.logic.describe;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConditionNameTest {

    // -------------------------------------------------------------------------
    // of
    // -------------------------------------------------------------------------

    @Test
    void givenConditionOnly_whenOf_thenNoArguments() {

        final ConditionName name = ConditionName.of("isNull");

        assertEquals("isNull", name.condition());
        assertEquals(List.of(), name.arguments());
        assertEquals("isNull", name.toString());
    }

    @Test
    void givenOneArgument_whenOf_thenArgumentInBrackets() {

        final ConditionName name = ConditionName.of("isEqualTo", 5);

        assertEquals("isEqualTo", name.condition());
        assertEquals(List.of(Description.of(5)), name.arguments());
        assertEquals("isEqualTo[5]", name.toString());
    }

    @Test
    void givenTwoArguments_whenOf_thenArgumentsJoinedInBrackets() {

        final ConditionName name = ConditionName.of("hasAtIndex", "foo", 2);

        assertEquals(List.of(Description.of("foo"), Description.of(2)), name.arguments());
        assertEquals("hasAtIndex[foo, 2]", name.toString());
    }

    @Test
    void givenNullArgument_whenOf_thenNullDescribed() {
        assertEquals("isEqualTo[(null)]", ConditionName.of("isEqualTo", null).toString());
    }

    @Test
    void givenNullArguments_whenOf_thenEachNullDescribed() {
        assertEquals("hasAtIndex[(null), (null)]", ConditionName.of("hasAtIndex", null, null).toString());
    }

    @Test
    void givenCollectionArgument_whenOf_thenElementsDescribed() {
        assertEquals("includesAll[[a, b]]", ConditionName.of("includesAll", List.of("a", "b")).toString());
    }

    @Test
    void givenLongArgument_whenOf_thenArgumentDescribedInFull() {

        final String argument = "x".repeat(10_000);

        assertEquals("isEqualTo[" + argument + "]", ConditionName.of("isEqualTo", argument).toString());
    }

    @Test
    void givenNullCondition_whenOf_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> ConditionName.of(null));
        assertThrows(NullPointerException.class, () -> ConditionName.of(null, 5));
        assertThrows(NullPointerException.class, () -> ConditionName.of(null, 5, 6));
    }

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullArgumentDescriptions_whenCreate_thenExceptionThrown() {

        final List<Description> containsNull = Arrays.asList(Description.of(1), null);

        assertThrows(NullPointerException.class, () -> new ConditionName("isEqualTo", null));
        assertThrows(NullPointerException.class, () -> new ConditionName("isEqualTo", containsNull));
    }

    // -------------------------------------------------------------------------
    // arguments
    // -------------------------------------------------------------------------

    @Test
    void givenListChangedLater_whenArguments_thenUnchanged() {

        final List<Description> arguments = new ArrayList<>(List.of(Description.of("Frodo")));
        final ConditionName name = new ConditionName("isEqualTo", arguments);

        arguments.clear();

        assertEquals("isEqualTo[Frodo]", name.toString());
    }

    // -------------------------------------------------------------------------
    // phrase
    // -------------------------------------------------------------------------

    @Test
    void givenMoreThanTwoArguments_whenPhrase_thenAllArgumentsIncluded() {

        final ConditionName name = new ConditionName(
                "isBetween",
                List.of(Description.of(1), Description.of(2), Description.of(3))
        );

        assertEquals("isBetween[1, 2, 3]", name.toString());
    }

    @Test
    void givenNoArguments_whenPhrase_thenOnlyCondition() {
        assertEquals(Phrase.of("isNull"), ConditionName.of("isNull").phrase());
    }

    @Test
    void givenArguments_whenPhrase_thenArgumentsKeptAsValues() {
        assertEquals(
                Phrase.of("hasAtIndex[").value("Frodo").literal(", ").value(2).literal("]"),
                ConditionName.of("hasAtIndex", "Frodo", 2).phrase()
        );
    }

    // -------------------------------------------------------------------------
    // masked
    // -------------------------------------------------------------------------

    @Test
    void givenArguments_whenMasked_thenOnlyArgumentsHidden() {
        assertEquals(
                new ConditionName("hasAtIndex", List.of(new Description.Secret(), new Description.Null())),
                ConditionName.of("hasAtIndex", "mellon", null).masked()
        );
    }

    // -------------------------------------------------------------------------
    // append
    // -------------------------------------------------------------------------

    @Test
    void givenName_whenAppendToPhrase_thenFragmentsAddedIndividually() {
        assertEquals(
                Phrase.of("not ").literal("isEqualTo[").value(5).literal("]"),
                Phrase.of("not ").append(ConditionName.of("isEqualTo", 5))
        );
    }

    // -------------------------------------------------------------------------
    // equals
    // -------------------------------------------------------------------------

    @Test
    void givenEqualConditionAndArguments_whenEquals_thenEqual() {
        assertEquals(ConditionName.of("isEqualTo", 5), ConditionName.of("isEqualTo", 5));
    }
}
