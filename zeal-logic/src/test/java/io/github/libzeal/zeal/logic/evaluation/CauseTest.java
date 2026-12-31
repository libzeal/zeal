package io.github.libzeal.zeal.logic.evaluation;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.describe.Description.Text;
import io.github.libzeal.zeal.logic.test.TestExpressions;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.logic.test.NamedExpressions.*;
import static io.github.libzeal.zeal.logic.test.Rationales.rationale;
import static org.junit.jupiter.api.Assertions.*;

class CauseTest {

    private static final Evaluation FIRST = TestExpressions.evaluation("first", false);
    private static final Evaluation SECOND = TestExpressions.evaluation("second", false);
    private static final Evaluation OWNER = TestExpressions.evaluation("owner", false);

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullEvaluation_whenConstruct_thenExceptionThrown() {

        final DirectCause direct = DirectCause.self();

        assertThrows(
                NullPointerException.class,
                () -> new Cause(null, direct)
        );
    }

    @Test
    void givenNullDirect_whenConstruct_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> new Cause(FIRST, null)
        );
    }

    // -------------------------------------------------------------------------
    // traces
    // -------------------------------------------------------------------------

    @Test
    void givenSelf_whenTraces_thenTraceAndRootCauseAreEvaluation() {

        final Cause cause = new Cause(FIRST, DirectCause.self());

        assertEquals(DirectCause.self(), cause.direct());
        assertEquals(List.of(new Cause.Trace(List.of(FIRST))), cause.traces());
        assertEquals(List.of(FIRST), cause.rootCauses());
    }

    @Test
    void givenDelegatedToTerminals_whenTraces_thenOneTracePerEvaluationStartingAtOwner() {

        final DirectCause.Delegated direct = DirectCause.of(List.of(FIRST, SECOND));
        final Cause cause = new Cause(OWNER, direct);

        assertEquals(direct, cause.direct());
        assertEquals(
                List.of(
                        new Cause.Trace(List.of(OWNER, FIRST)),
                        new Cause.Trace(List.of(OWNER, SECOND))
                ),
                cause.traces()
        );
        assertEquals(List.of(FIRST, SECOND), cause.rootCauses());
    }

    @Test
    void givenDelegatedToCompound_whenTraces_thenTracesFollowCompoundCause() {

        final Evaluation compound = TestExpressions.compound(false, "compound", DirectCause.of(FIRST), FIRST);
        final Cause cause = new Cause(OWNER, DirectCause.of(compound));

        assertEquals(List.of(new Cause.Trace(List.of(OWNER, compound, FIRST))), cause.traces());
        assertEquals(List.of(FIRST), cause.rootCauses());
    }

    @Test
    void givenTracesRequestedTwice_whenTraces_thenSameTracesReturned() {

        final Evaluation evaluation = and("AND", t("t1"), f("f2")).evaluate(defaults());

        assertSame(evaluation.cause().traces(), evaluation.cause().traces());
    }

    @Test
    void givenBranchingCauses_whenTraces_thenEachTraceHasItsOwnPath() {

        final Evaluation left = TestExpressions.compound(false, "left", DirectCause.of(FIRST), FIRST);
        final Evaluation right = TestExpressions.compound(false, "right", DirectCause.of(SECOND), SECOND);
        final Cause cause = new Cause(OWNER, DirectCause.of(List.of(left, right)));

        assertEquals(
                List.of(
                        new Cause.Trace(List.of(OWNER, left, FIRST)),
                        new Cause.Trace(List.of(OWNER, right, SECOND))
                ),
                cause.traces()
        );
    }

    // -------------------------------------------------------------------------
    // Trace constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNoEvaluations_whenConstructTrace_thenExceptionThrown() {

        final List<Evaluation> evaluations = List.of();

        assertThrows(
                IllegalArgumentException.class,
                () -> new Cause.Trace(evaluations)
        );
    }

    @Test
    void givenNullEvaluations_whenConstructTrace_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> new Cause.Trace(null)
        );
    }

    @Test
    void givenMutableEvaluations_whenConstructTrace_thenEvaluationsAreCopied() {

        final List<Evaluation> evaluations = new ArrayList<>(List.of(FIRST));

        final Cause.Trace trace = new Cause.Trace(evaluations);

        evaluations.add(SECOND);

        assertEquals(List.of(FIRST), trace.evaluations());
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Test
    void givenSingleEvaluationTrace_whenToString_thenNameReturned() {
        assertEquals("first", new Cause.Trace(List.of(FIRST)).toString());
    }

    @Test
    void givenMultipleEvaluationTrace_whenToString_thenNamesJoined() {
        assertEquals("first -> second", new Cause.Trace(List.of(FIRST, SECOND)).toString());
    }

    @Test
    void givenCause_whenToString_thenEvaluationAndDirectCauseIncluded() {

        final DirectCause direct = DirectCause.of(SECOND);

        assertEquals("Cause[evaluation=" + FIRST + ", direct=" + direct + "]", new Cause(FIRST, direct).toString());
    }

    // -------------------------------------------------------------------------
    // isNegated
    // -------------------------------------------------------------------------

    @Test
    void givenSelfTrace_whenIsNegated_thenFalse() {
        assertFalse(new Cause.Trace(List.of(FIRST)).isNegated());
    }

    private static Cause.Trace onlyTraceOf(final Expression expression) {

        final List<Cause.Trace> traces = expression.evaluate(defaults()).cause().traces();

        assertEquals(1, traces.size());

        return traces.getFirst();
    }

    @Test
    void givenNotOfTrue_whenIsNegated_thenTrue() {
        assertTrue(onlyTraceOf(not("NOT", t("t1"))).isNegated());
    }

    @Test
    void givenNotOfFalse_whenIsNegated_thenTrue() {
        assertTrue(onlyTraceOf(not("NOT", f("f1"))).isNegated());
    }

    @Test
    void givenDoubleNegation_whenIsNegated_thenFalse() {
        assertFalse(onlyTraceOf(not("NOT1", not("NOT2", f("f1")))).isNegated());
    }

    @Test
    void givenTripleNegation_whenIsNegated_thenTrue() {
        assertTrue(onlyTraceOf(not("NOT1", not("NOT2", not("NOT3", t("t1"))))).isNegated());
    }

    @Test
    void givenAndOfFalse_whenIsNegated_thenFalse() {
        assertFalse(onlyTraceOf(and("AND", t("t1"), f("f2"))).isNegated());
    }

    @Test
    void givenNorWithTrueChild_whenIsNegated_thenTrue() {
        assertTrue(onlyTraceOf(nor("NOR", f("f1"), t("t2"))).isNegated());
    }

    @Test
    void givenNandOfTrueChildren_whenIsNegated_thenFalse() {
        assertFalse(onlyTraceOf(nand("NAND", t("t1"), t("t2"))).isNegated());
    }

    // -------------------------------------------------------------------------
    // Trace expected, actual, and hint
    // -------------------------------------------------------------------------

    private static Evaluation explained(final String hint, final @Nullable String negatedHint) {

        final Rationale rationale = rationale("expected", "negated expected", "actual", hint, negatedHint);

        return new TerminalEvaluation(false, ConditionName.of("explained"), rationale, Duration.ZERO);
    }

    @Test
    void givenNotNegated_whenExplain_thenOwnValuesUsed() {

        final Cause.Trace trace = new Cause.Trace(List.of(explained("hint", "negated hint")));

        assertEquals(Text.of("expected"), trace.expected());
        assertEquals(Text.of("actual"), trace.actual());
        assertEquals("hint", trace.hint().orElseThrow().toString());
    }

    @Test
    void givenNegated_whenExplain_thenNegatedValuesUsed() {

        final Cause.Trace trace = negated(explained("hint", "negated hint"));

        assertEquals(Text.of("negated expected"), trace.expected());
        assertEquals(Text.of("actual"), trace.actual());
        assertEquals("negated hint", trace.hint().orElseThrow().toString());
    }

    @Test
    void givenNegatedTwice_whenExplain_thenOwnValuesUsed() {

        final Evaluation rootCause = explained("hint", "negated hint");
        final Evaluation inner = TestExpressions.compound(true, "inner", DirectCause.of(rootCause), rootCause);
        final Evaluation outer = TestExpressions.compound(false, "outer", DirectCause.of(inner), inner);
        final Cause.Trace trace = outer.cause().traces().getFirst();

        assertEquals(Text.of("expected"), trace.expected());
        assertEquals("hint", trace.hint().orElseThrow().toString());
    }

    @Test
    void givenNegatedWithoutNegatedHint_whenHint_thenEmptyRatherThanOwnHint() {
        assertEquals(Optional.empty(), negated(explained("hint", null)).hint());
    }

    // -------------------------------------------------------------------------
    // equals
    // -------------------------------------------------------------------------

    @Test
    void givenSameEvaluationAndDirectCause_whenEquals_thenEqualEvenIfTraced() {

        final Cause cause = new Cause(FIRST, DirectCause.self());
        final Cause traced = new Cause(FIRST, DirectCause.self());

        traced.traces();

        assertEquals(cause, traced);
        assertEquals(cause.hashCode(), traced.hashCode());
        assertNotEquals(cause, new Cause(SECOND, DirectCause.self()));
        assertNotEquals(cause, new Cause(FIRST, DirectCause.of(SECOND)));
    }

    @Test
    void givenSameInstance_whenEquals_thenEqual() {

        final Cause cause = new Cause(FIRST, DirectCause.self());

        assertEquals(cause, cause);
    }

    @Test
    void givenOtherObject_whenEquals_thenNotEqual() {
        assertNotEquals(new Cause(FIRST, DirectCause.self()), FIRST);
    }

    // -------------------------------------------------------------------------
    // evaluation
    // -------------------------------------------------------------------------

    @Test
    void whenEvaluation_thenSuppliedEvaluationReturned() {
        assertSame(FIRST, new Cause(FIRST, DirectCause.self()).evaluation());
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static Cause.Trace negated(final Evaluation rootCause) {
        return TestExpressions.compound(true, "NOT", DirectCause.of(rootCause), rootCause)
                .cause()
                .traces()
                .getFirst();
    }
}
