package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.describe.ValueDescriber;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NamesTest {

    @Test
    void givenMethodOnly_whenOf_thenMethodReturned() {
        assertEquals("isNull", Names.of("isNull"));
    }

    @Test
    void givenOneArgument_whenOf_thenArgumentInBrackets() {
        assertEquals("isEqualTo[5]", Names.of("isEqualTo", 5));
    }

    @Test
    void givenTwoArguments_whenOf_thenArgumentsJoinedInBrackets() {
        assertEquals("hasAtIndex[foo, 2]", Names.of("hasAtIndex", "foo", 2));
    }

    @Test
    void givenNullArgument_whenOf_thenNullDescribed() {
        assertEquals("isEqualTo[(null)]", Names.of("isEqualTo", null));
    }

    @Test
    void givenNullArguments_whenOf_thenEachNullDescribed() {
        assertEquals("hasAtIndex[(null), (null)]", Names.of("hasAtIndex", null, null));
    }

    @Test
    void givenCollectionArgument_whenOf_thenArgumentDescribedInline() {
        assertEquals("includesAll[[a, b]]", Names.of("includesAll", List.of("a", "b")));
    }

    @Test
    void givenLongArgument_whenOf_thenArgumentAbbreviatedInline() {

        final String argument = "x".repeat(10_000);

        assertEquals("isEqualTo[" + ValueDescriber.inline(argument) + "]", Names.of("isEqualTo", argument));
    }

    @Test
    void givenNullMethod_whenOf_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Names.of(null));
    }

    @Test
    void givenNullMethodAndArgument_whenOf_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Names.of(null, 5));
    }

    @Test
    void givenNullMethodAndArguments_whenOf_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Names.of(null, 5, 6));
    }
}
