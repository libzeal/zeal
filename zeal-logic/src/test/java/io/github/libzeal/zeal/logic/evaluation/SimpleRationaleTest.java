package io.github.libzeal.zeal.logic.evaluation;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Text;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.github.libzeal.zeal.logic.test.Rationales.rationale;
import static org.junit.jupiter.api.Assertions.*;

class SimpleRationaleTest {

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenExpectedAndActualValues_whenConstruct_thenFieldsAreAllCorrect() {

        final String expected = "foo";
        final String actual = "bar";

        Rationale rationale = new SimpleRationale(expected, actual);

        assertEquals(expected, rationale.expected().toString());
        assertEquals(actual, rationale.actual().toString());
        assertFalse(rationale.hint().isPresent());
    }

    @Test
    void givenExpectedActualAndHint_whenConstruct_thenFieldsAreAllCorrect() {

        final String expected = "foo";
        final String actual = "bar";
        final String hint = "baz";

        Rationale rationale = rationale(expected, actual, hint);

        assertEquals(expected, rationale.expected().toString());
        assertEquals(actual, rationale.actual().toString());
        assertTrue(rationale.hint().isPresent());
        assertEquals(hint, rationale.hint().get().toString());
    }

    @Test
    void givenNegatedExpectedAndNegatedHint_whenConstruct_thenNegatedFieldsUsed() {

        final Rationale rationale = rationale("foo", "notFoo", "bar", "baz", "notBaz");

        assertEquals("foo", rationale.expected().toString());
        assertEquals("bar", rationale.actual().toString());
        assertEquals("baz", rationale.hint().orElseThrow().toString());
        assertEquals("notFoo", rationale.negatedExpected().toString());
        assertEquals("notBaz", rationale.negatedHint().orElseThrow().toString());
    }

    @Test
    void givenNullExpectedDescription_whenConstruct_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> new SimpleRationale(null, null, Text.of("bar"), null, null)
        );
    }

    @Test
    void givenNullActualDescription_whenConstruct_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> new SimpleRationale(Text.of("foo"), null, null, null, null)
        );
    }

    // -------------------------------------------------------------------------
    // equals
    // -------------------------------------------------------------------------

    @Test
    void givenSameExpectedActualAndHint_whenEquals_thenEquals() {

        final String expected = "foo";
        final String actual = "bar";
        final String hint = "baz";

        Rationale a = rationale(expected, actual, hint);
        Rationale b = rationale(expected, actual, hint);

        assertEquals(a, b);
    }

    @Test
    void givenSameObject_whenEquals_thenEquals() {

        final String expected = "foo";
        final String actual = "bar";
        final String hint = "baz";

        Rationale a = rationale(expected, actual, hint);

        assertEquals(a, a);
    }

    @Test
    void givenDifferentTypes_whenEquals_thenNotEquals() {

        final String expected = "foo";
        final String actual = "bar";
        final String hint = "baz";

        Rationale a = rationale(expected, actual, hint);

        assertNotEquals(a, new Object());
    }

    @Test
    void givenDifferentExpected_whenEquals_thenNotEquals() {

        final String expected1 = "foo1";
        final String expected2 = "foo2";
        final String actual = "bar";
        final String hint = "baz";

        Rationale a = rationale(expected1, actual, hint);
        Rationale b = rationale(expected2, actual, hint);

        assertNotEquals(a, b);
    }

    @Test
    void givenDifferentActual_whenEquals_thenNotEquals() {

        final String expected = "foo";
        final String actual1 = "bar1";
        final String actual2 = "bar2";
        final String hint = "baz";

        Rationale a = rationale(expected, actual1, hint);
        Rationale b = rationale(expected, actual2, hint);

        assertNotEquals(a, b);
    }

    @Test
    void givenDifferentHint_whenEquals_thenNotEquals() {

        final String expected = "foo";
        final String actual = "bar";
        final String hint1 = "baz1";
        final String hint2 = "baz2";

        Rationale a = rationale(expected, actual, hint1);
        Rationale b = rationale(expected, actual, hint2);

        assertNotEquals(a, b);
    }

    @Test
    void givenSameNegatedFields_whenEquals_thenEqual() {

        final Rationale a = rationale("foo", "notFoo", "bar", "baz", "notBaz");
        final Rationale b = rationale("foo", "notFoo", "bar", "baz", "notBaz");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void givenDifferentNegatedExpected_whenEquals_thenNotEqual() {

        final Rationale a = rationale("foo", "notFoo1", "bar", "baz", "notBaz");
        final Rationale b = rationale("foo", "notFoo2", "bar", "baz", "notBaz");

        assertNotEquals(a, b);
    }

    @Test
    void givenDifferentNegatedHint_whenEquals_thenNotEqual() {

        final Rationale a = rationale("foo", "notFoo", "bar", "baz", "notBaz1");
        final Rationale b = rationale("foo", "notFoo", "bar", "baz", "notBaz2");

        assertNotEquals(a, b);
    }

    // -------------------------------------------------------------------------
    // hashCode
    // -------------------------------------------------------------------------

    @Test
    void givenSameExpectedActualAndHint_whenHashCode_thenEquals() {

        final String expected = "foo";
        final String actual = "bar";
        final String hint = "baz";

        Rationale a = rationale(expected, actual, hint);
        Rationale b = rationale(expected, actual, hint);

        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void givenSameObject_whenHashCode_thenEquals() {

        final String expected = "foo";
        final String actual = "bar";
        final String hint = "baz";

        Rationale a = rationale(expected, actual, hint);

        assertEquals(a.hashCode(), a.hashCode());
    }

    @Test
    void givenDifferentExpected_whenHashCode_thenNotEquals() {

        final String expected1 = "foo1";
        final String expected2 = "foo2";
        final String actual = "bar";
        final String hint = "baz";

        Rationale a = rationale(expected1, actual, hint);
        Rationale b = rationale(expected2, actual, hint);

        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void givenDifferentActual_whenHashCode_thenNotEquals() {

        final String expected = "foo";
        final String actual1 = "bar1";
        final String actual2 = "bar2";
        final String hint = "baz";

        Rationale a = rationale(expected, actual1, hint);
        Rationale b = rationale(expected, actual2, hint);

        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void givenDifferentHint_whenHashCode_thenNotEquals() {

        final String expected = "foo";
        final String actual = "bar";
        final String hint1 = "baz1";
        final String hint2 = "baz2";

        Rationale a = rationale(expected, actual, hint1);
        Rationale b = rationale(expected, actual, hint2);

        assertNotEquals(a.hashCode(), b.hashCode());
    }

    // -------------------------------------------------------------------------
    // negatedExpected
    // -------------------------------------------------------------------------

    @Test
    void givenSequenceExpectedWithoutNegatedExpected_whenNegatedExpected_thenSequenceNegated() {

        final Description.Sequence expected = Description.Sequence.of(List.of(1, 2));
        final Rationale rationale = new SimpleRationale(expected, null, Text.of("bar"), null, null);

        assertEquals(new Description.Negated(expected), rationale.negatedExpected());
        assertEquals("not[[1, 2]]", rationale.negatedExpected().toString());
    }

    @Test
    void givenDiffExpectedWithoutNegatedExpected_whenNegatedExpected_thenDiffNegated() {

        final Description.Diff expected = Description.Diff.between("foo", "fob").expected();
        final Rationale rationale = new SimpleRationale(expected, null, Text.of("bar"), null, null);

        assertEquals(new Description.Negated(expected), rationale.negatedExpected());
        assertEquals("not[foo]", rationale.negatedExpected().toString());
    }

    @Test
    void givenNoNegatedExpected_whenNegatedExpected_thenExpectedWrappedInNot() {

        final Rationale rationale = rationale("foo", "bar", "baz");

        assertEquals("not[foo]", rationale.negatedExpected().toString());
    }

    // -------------------------------------------------------------------------
    // negatedHint
    // -------------------------------------------------------------------------

    @Test
    void givenHintAndNoNegatedHint_whenNegatedHint_thenEmpty() {

        final Rationale rationale = rationale("foo", "bar", "baz");

        assertFalse(rationale.negatedHint().isPresent());
    }

    @Test
    void givenNoHintAndNoNegatedHint_whenNegatedHint_thenEmptyWithoutHint() {

        final Rationale rationale = new SimpleRationale("foo", "bar");

        assertTrue(rationale.negatedHint().isEmpty());
    }

    @Test
    void givenNegatedHintAndNoHint_whenNegatedHint_thenNegatedHintUsed() {

        final Rationale rationale = rationale("foo", null, "bar", null, "notBaz");

        assertTrue(rationale.hint().isEmpty());
        assertEquals("notBaz", rationale.negatedHint().orElseThrow().toString());
    }
}
