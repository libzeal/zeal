package io.github.libzeal.zeal.logic.format;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.github.libzeal.zeal.logic.test.NamedExpressions.*;
import static org.junit.jupiter.api.Assertions.*;

class DisplayNamesTest {

    @Test
    void givenRepeatedNames_whenNumbered_thenRepeatsNumberedInOrder() {
        assertEquals(
                List.of("anyOf #1", "isNull", "anyOf #2"),
                DisplayNames.numbered(List.of("anyOf", "isNull", "anyOf"))
        );
    }

    @Test
    void givenUniqueNames_whenNumbered_thenNamesUnchanged() {
        assertEquals(List.of("a", "b"), DisplayNames.numbered(List.of("a", "b")));
    }

    @Test
    void givenNoNames_whenNumbered_thenEmpty() {
        assertEquals(List.of(), DisplayNames.numbered(List.of()));
    }

    @Test
    void givenRoot_whenNameOf_thenRootKeepsItsName() {

        final Evaluation evaluation = or("OR", f("a")).evaluate();

        assertEquals("OR", DisplayNames.of(evaluation).nameOf(evaluation));
    }

    @Test
    void givenDuplicateSiblings_whenNameOf_thenSiblingsNumbered() {

        final CompoundEvaluation evaluation = (CompoundEvaluation) or("OR", f("a"), f("a")).evaluate();
        final DisplayNames names = DisplayNames.of(evaluation);

        assertEquals("a #1", names.nameOf(evaluation.evaluated().get(0)));
        assertEquals("a #2", names.nameOf(evaluation.evaluated().get(1)));
    }

    @Test
    void givenSameExpressionInstanceTwice_whenNameOf_thenBothNumbered() {

        final Expression a = f("a");
        final CompoundEvaluation evaluation = (CompoundEvaluation) or("OR", a, a).evaluate();
        final DisplayNames names = DisplayNames.of(evaluation);

        assertEquals("a #1", names.nameOf(evaluation.evaluated().get(0)));
        assertEquals("a #2", names.nameOf(evaluation.evaluated().get(1)));
    }

    @Test
    void givenSameNameAtDifferentLevels_whenNameOf_thenNotNumbered() {

        final CompoundEvaluation evaluation = (CompoundEvaluation) or("OR", and("AND", f("a")), f("a")).evaluate();
        final CompoundEvaluation nested = (CompoundEvaluation) evaluation.evaluated().get(0);
        final DisplayNames names = DisplayNames.of(evaluation);

        assertEquals("a", names.nameOf(nested.evaluated().getFirst()));
        assertEquals("a", names.nameOf(evaluation.evaluated().get(1)));
    }

    @Test
    void givenSkippedSibling_whenOfChildren_thenSkippedSiblingNumbered() {

        final CompoundEvaluation evaluation = (CompoundEvaluation) and("AND", f("a"), t("a")).evaluate();

        assertEquals(List.of("a #1", "a #2"), DisplayNames.ofChildren(evaluation));
    }

    @Test
    void givenEvaluationOutsideTree_whenNameOf_thenExceptionThrown() {

        final DisplayNames names = DisplayNames.of(t("a").evaluate());
        final Evaluation other = t("b").evaluate();

        assertThrows(IllegalArgumentException.class, () -> names.nameOf(other));
    }
}
