package io.github.libzeal.zeal.logic.evaluation;

import io.github.libzeal.zeal.logic.CompoundExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.SkippedCompound;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.SkippedTerminal;
import io.github.libzeal.zeal.logic.operator.AndExpression;
import io.github.libzeal.zeal.logic.test.TestExpressions;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExpressionOutlineTest {

    private static final Expression FRODO = TestExpressions.expression("Frodo", true);
    private static final Expression SAM = TestExpressions.expression("Sam", true);
    private static final SkipCause CAUSE = SkipCause.of(TestExpressions.evaluation("cause", false));

    private static CompoundExpression group(final String name, final Expression... children) {
        return AndExpression.named(ConditionName.of(name), List.of(children));
    }

    private static List<String> namesOf(final List<Skipped> skipped) {
        return skipped.stream()
                .map(child -> child.name().toString())
                .toList();
    }

    // -------------------------------------------------------------------------
    // name
    // -------------------------------------------------------------------------

    @Test
    void givenGroup_whenName_thenNameOfGroup() {
        assertEquals("hobbits", ExpressionOutline.of(group("hobbits", FRODO)).name().toString());
    }

    // -------------------------------------------------------------------------
    // children
    // -------------------------------------------------------------------------

    @Test
    void givenOnlyTerminals_whenChildren_thenTerminalsWithCause() {
        assertEquals(
                List.of(new SkippedTerminal(FRODO.name(), CAUSE), new SkippedTerminal(SAM.name(), CAUSE)),
                ExpressionOutline.of(group("hobbits", FRODO, SAM)).children(CAUSE)
        );
    }

    @Test
    void givenGroupAndTerminal_whenChildren_thenChildrenOfGroupKept() {

        final CompoundExpression fellowship = group("fellowship", group("hobbits", SAM), FRODO);
        final List<Skipped> children = ExpressionOutline.of(fellowship).children(CAUSE);
        final SkippedCompound hobbits = assertInstanceOf(SkippedCompound.class, children.getFirst());

        assertEquals(List.of("hobbits", "Frodo"), namesOf(children));
        assertEquals(List.of("Sam"), namesOf(hobbits.children()));
    }

    @Test
    void givenOutline_whenChildren_thenUnmodifiable() {

        final List<Skipped> children = ExpressionOutline.of(group("hobbits", FRODO)).children(CAUSE);

        assertThrows(UnsupportedOperationException.class, children::clear);
    }

    // -------------------------------------------------------------------------
    // of
    // -------------------------------------------------------------------------

    @Test
    void givenSharedGroup_whenOf_thenCopiedOnce() {

        final CompoundExpression shared = group("pair", group("hobbits", FRODO, SAM));
        final ExpressionOutline outline = ExpressionOutline.of(group("fellowship", shared, shared));

        assertEquals(3, outline.groups().size());
        assertEquals(List.of("pair", "pair"), namesOf(outline.children(CAUSE)));
    }

    // -------------------------------------------------------------------------
    // masked
    // -------------------------------------------------------------------------

    @Test
    void givenNamesWithValues_whenMasked_thenValuesHidden() {

        final Expression includes = Expressions.of(ConditionName.of("includes", "Frodo"), () -> true);
        final CompoundExpression group = AndExpression.named(ConditionName.of("all", "Sam"), List.of(includes));
        final ExpressionOutline masked = ExpressionOutline.of(group).masked();

        assertEquals("all[(secret)]", masked.name().toString());
        assertEquals(List.of("includes[(secret)]"), namesOf(masked.children(CAUSE)));
    }
}
