package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.logic.operator.CompoundEvaluator.Tally;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static io.github.libzeal.zeal.logic.operator.CompoundEvaluator.formatActual;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompoundEvaluatorTest {

    // -------------------------------------------------------------------------
    // formatActual
    // -------------------------------------------------------------------------

    @Test
    void givenNoSkippedChildren_whenFormatActual_thenSkippedCountOmitted() {
        assertEquals("1 passed, 2 failed", formatActual(new Tally(1, 2, 0)));
    }

    @Test
    void givenSkippedChildren_whenFormatActual_thenSkippedCountIncluded() {
        assertEquals("1 passed, 1 failed, 3 skipped", formatActual(new Tally(1, 1, 3)));
    }

    @Test
    void givenNoChildren_whenFormatActual_thenZeroCountsShown() {
        assertEquals("0 passed, 0 failed", formatActual(new Tally(0, 0, 0)));
    }

    // -------------------------------------------------------------------------
    // actualOf
    // -------------------------------------------------------------------------

    @Test
    void givenAnySize_whenAllPass_thenCountShown() {
        for (int count = 0; count <= 40; count++) {
            assertEquals(count + " passed, 0 failed", actualOf(count, 0));
        }
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    void givenFailingOrSkipped_whenEvaluate_thenEachCountShown() {
        assertEquals("0 passed, 1 failed", actualOf(0, 1));
        assertEquals("3 passed, 1 failed", actualOf(3, 1));
        assertEquals("3 passed, 1 failed, 2 skipped", actualOf(3, 3));
    }

    // -------------------------------------------------------------------------
    // Tally.isImplied
    // -------------------------------------------------------------------------

    @Test
    void givenOneTrueAndOneFalse_whenIsImplied_thenFalse() {
        assertFalse(new Tally(1, 1, 0).isImplied());
    }

    @Test
    void givenAnyOtherResults_whenIsImplied_thenTrue() {
        assertTrue(new Tally(1, 0, 1).isImplied());
        assertTrue(new Tally(2, 0, 0).isImplied());
        assertTrue(new Tally(0, 1, 1).isImplied());
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static String actualOf(final int passing, final int failing) {

        final List<Expression> children = new ArrayList<>();

        for (int i = 0; i < passing; i++) {
            children.add(Expressions.of("passes", () -> true));
        }

        for (int i = 0; i < failing; i++) {
            children.add(Expressions.of("fails", () -> false));
        }

        return AndExpression.named("group", children)
                .evaluate(EvaluationConfiguration.defaults())
                .rationale()
                .actual()
                .toString();
    }
}
