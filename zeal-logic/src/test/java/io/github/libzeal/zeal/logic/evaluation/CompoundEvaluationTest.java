package io.github.libzeal.zeal.logic.evaluation;

import io.github.libzeal.zeal.logic.CompoundExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import io.github.libzeal.zeal.logic.operator.AndExpression;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class CompoundEvaluationTest {

    private static final String NAME = "foo";
    private static final Rationale RATIONALE = new SimpleRationale("expected", "actual");
    private static final Duration ELAPSED_TIME = Duration.ofMillis(7);
    private static final Expression CHILD_EXPRESSION = Expressions.of("child", () -> false);
    private static final Expression SIBLING_EXPRESSION = Expressions.of("sibling", () -> true);
    private static final CompoundExpression EXPRESSION = AndExpression.named(ConditionName.of(NAME), List.of(CHILD_EXPRESSION));
    private static final CompoundExpression TWO_CHILD_EXPRESSION = AndExpression.named(
            ConditionName.of(NAME),
            List.of(CHILD_EXPRESSION, SIBLING_EXPRESSION)
    );
    private static final Evaluation CHILD = new TerminalEvaluation(false, ConditionName.of("child"), RATIONALE, ELAPSED_TIME);
    private static final List<SkippableEvaluation> CHILDREN = List.of(new Evaluated(CHILD));

    // -------------------------------------------------------------------------
    // contributors
    // -------------------------------------------------------------------------

    @Test
    void givenSelfCause_whenContributors_thenAllEvaluatedChildren() {

        final Evaluation sibling = new TerminalEvaluation(true, ConditionName.of("sibling"), RATIONALE, ELAPSED_TIME);
        final CompoundEvaluation evaluation = new CompoundEvaluation(
                true, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME,
                DirectCause.self(), List.of(new Evaluated(CHILD), new Evaluated(sibling))
        );

        assertEquals(List.of(CHILD, sibling), evaluation.contributors());
    }

    @Test
    void givenDelegatedCause_whenContributors_thenOnlyDelegatedChildren() {

        final Evaluation sibling = new TerminalEvaluation(true, ConditionName.of("sibling"), RATIONALE, ELAPSED_TIME);
        final CompoundEvaluation evaluation = new CompoundEvaluation(
                true, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME,
                DirectCause.of(sibling), List.of(new Evaluated(CHILD), new Evaluated(sibling))
        );

        assertEquals(List.of(sibling), evaluation.contributors());
    }

    @Test
    void givenSkippedChild_whenContributors_thenSkippedChildNotIncluded() {

        final Skipped skipped = Skipped.of(SIBLING_EXPRESSION, SkipCause.of(CHILD));
        final CompoundEvaluation evaluation = new CompoundEvaluation(
                true, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME,
                DirectCause.self(), List.of(new Evaluated(CHILD), skipped)
        );

        assertEquals(List.of(CHILD), evaluation.contributors());
    }

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullName_whenConstruct_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> new CompoundEvaluation(true, null, RATIONALE, ELAPSED_TIME, DirectCause.self(), CHILDREN)
        );
    }

    @Test
    void givenNullRationale_whenConstruct_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> new CompoundEvaluation(true, ConditionName.of(NAME), null, ELAPSED_TIME, DirectCause.self(), CHILDREN)
        );
    }

    @Test
    void givenNullDuration_whenConstruct_thenNoDuration() {

        final CompoundEvaluation evaluation =
                new CompoundEvaluation(true, ConditionName.of(NAME), RATIONALE, null, DirectCause.self(), CHILDREN);

        assertEquals(Optional.empty(), evaluation.duration());
    }

    @Test
    void givenChildWithoutDuration_whenConstruct_thenNoDuration() {

        final Evaluation withheld = new TerminalEvaluation(true, ConditionName.of("withheld"), RATIONALE, null);
        final CompoundEvaluation parent = new CompoundEvaluation(
                true, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME,
                DirectCause.self(), List.of(new Evaluated(CHILD), new Evaluated(withheld))
        );
        final CompoundEvaluation grandparent = new CompoundEvaluation(
                true, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME,
                DirectCause.self(), List.of(new Evaluated(parent))
        );

        assertEquals(Optional.empty(), parent.duration());
        assertEquals(Optional.empty(), grandparent.duration());
    }

    @Test
    void givenNullCause_whenConstruct_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> new CompoundEvaluation(true, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, null, CHILDREN)
        );
    }

    @Test
    void givenNullChildren_whenConstruct_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> new CompoundEvaluation(true, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.self(), null)
        );
    }

    @Test
    void givenNullChild_whenConstruct_thenExceptionThrown() {

        final List<SkippableEvaluation> children = Arrays.asList(new Evaluated(CHILD), null);

        assertThrows(
                NullPointerException.class,
                () -> new CompoundEvaluation(true, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.self(), children)
        );
    }

    @Test
    void givenValidData_whenConstruct_thenDataIsCorrect() {

        final DirectCause cause = DirectCause.of(CHILD);

        final CompoundEvaluation evaluation = new CompoundEvaluation(
                false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME,
                cause, CHILDREN
        );

        assertFalse(evaluation.isTrue());
        assertEquals(NAME, evaluation.name().toString());
        assertEquals(RATIONALE, evaluation.rationale());
        assertEquals(Optional.of(ELAPSED_TIME), evaluation.duration());
        assertEquals(cause, evaluation.cause().direct());
        assertEquals(CHILDREN, evaluation.children());
        assertEquals(List.of(CHILD), evaluation.evaluated());
    }

    @Test
    void givenNoChildren_whenConstruct_thenNoExceptionThrown() {

        final CompoundEvaluation evaluation = new CompoundEvaluation(
                true, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME,
                DirectCause.self(), List.of()
        );

        assertEquals(List.of(), evaluation.children());
        assertEquals(List.of(), evaluation.evaluated());
    }

    @Test
    void givenSkippedChildCausedBySibling_whenConstruct_thenNoExceptionThrown() {

        final List<SkippableEvaluation> children = List.of(
                new Evaluated(CHILD),
                Skipped.of(SIBLING_EXPRESSION, SkipCause.of(CHILD))
        );

        final CompoundEvaluation evaluation = new CompoundEvaluation(
                false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME,
                DirectCause.of(CHILD), children
        );

        assertEquals(children, evaluation.children());
        assertEquals(List.of(CHILD), evaluation.evaluated());
    }

    @Test
    void givenSkippedChildCausedByNonSibling_whenConstruct_thenExceptionThrown() {

        final Evaluation stranger = new TerminalEvaluation(false, ConditionName.of("child"), RATIONALE, ELAPSED_TIME);
        final List<SkippableEvaluation> children = List.of(
                new Evaluated(CHILD),
                Skipped.of(SIBLING_EXPRESSION, SkipCause.of(stranger))
        );

        assertThrows(
                InvalidEvaluationException.class,
                () -> new CompoundEvaluation(false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.of(CHILD), children)
        );
    }

    @Test
    void givenSkippedChildCausedBySiblingAndNonSibling_whenConstruct_thenExceptionThrown() {

        final Evaluation stranger = new TerminalEvaluation(false, ConditionName.of("child"), RATIONALE, ELAPSED_TIME);
        final List<SkippableEvaluation> children = List.of(
                new Evaluated(CHILD),
                Skipped.of(SIBLING_EXPRESSION, SkipCause.of(List.of(CHILD, stranger)))
        );

        assertThrows(
                InvalidEvaluationException.class,
                () -> new CompoundEvaluation(false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.of(CHILD), children)
        );
    }

    @Test
    void givenSkippedChildInheritsCause_whenConstruct_thenExceptionThrown() {

        final Skipped parent = Skipped.of(SIBLING_EXPRESSION, SkipCause.of(CHILD));
        final List<SkippableEvaluation> children = List.of(
                new Evaluated(CHILD),
                Skipped.of(SIBLING_EXPRESSION, new SkipCause.Inherited(parent))
        );

        final InvalidEvaluationException exception = assertThrows(
                InvalidEvaluationException.class,
                () -> new CompoundEvaluation(false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.of(CHILD), children)
        );

        assertEquals(
                "Skipped child '" + parent.name().toString() + "' must be caused by an evaluated sibling, " +
                        "but inherited its cause from '" + parent.name().toString() + "'",
                exception.getMessage()
        );
    }

    @Test
    void givenSkippedChildWithoutEvaluatedSiblings_whenConstruct_thenExceptionThrown() {

        final List<SkippableEvaluation> children = List.of(
                Skipped.of(SIBLING_EXPRESSION, SkipCause.of(CHILD))
        );

        assertThrows(
                InvalidEvaluationException.class,
                () -> new CompoundEvaluation(false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.self(), children)
        );
    }

    @Test
    void givenDirectCauseNotAChild_whenConstruct_thenExceptionThrown() {

        final Evaluation stranger = new TerminalEvaluation(false, ConditionName.of("stranger"), RATIONALE, ELAPSED_TIME);

        final InvalidEvaluationException exception = assertThrows(
                InvalidEvaluationException.class,
                () -> new CompoundEvaluation(false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.of(stranger), CHILDREN)
        );

        assertEquals("Direct cause 'stranger' must be an evaluated child of 'foo'", exception.getMessage());
    }

    @Test
    void givenDirectCauseEqualToButNotSameAsChild_whenConstruct_thenExceptionThrown() {

        final Evaluation copy = new TerminalEvaluation(false, ConditionName.of("child"), RATIONALE, ELAPSED_TIME);

        assertEquals(CHILD, copy);
        assertThrows(
                InvalidEvaluationException.class,
                () -> new CompoundEvaluation(false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.of(copy), CHILDREN)
        );
    }

    @Test
    void givenDirectCauseIsGrandchild_whenConstruct_thenExceptionThrown() {

        final CompoundEvaluation child = new CompoundEvaluation(
                false, ConditionName.of("child"), RATIONALE, ELAPSED_TIME,
                DirectCause.of(CHILD), CHILDREN
        );
        final List<SkippableEvaluation> children = List.of(new Evaluated(child));

        assertThrows(
                InvalidEvaluationException.class,
                () -> new CompoundEvaluation(false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.of(CHILD), children)
        );
    }

    @Test
    void givenDirectCauseIncludesChildAndNonChild_whenConstruct_thenExceptionThrown() {

        final Evaluation stranger = new TerminalEvaluation(false, ConditionName.of("stranger"), RATIONALE, ELAPSED_TIME);
        final DirectCause cause = DirectCause.of(List.of(CHILD, stranger));

        assertThrows(
                InvalidEvaluationException.class,
                () -> new CompoundEvaluation(false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, cause, CHILDREN)
        );
    }

    @Test
    void givenDirectCauseIsSkippedChildCause_whenConstruct_thenExceptionThrown() {

        // The skipped child's cause is valid for the skipped child, but the
        // compound cannot delegate to it, since it is not one of the children
        final Evaluation stranger = new TerminalEvaluation(false, ConditionName.of("stranger"), RATIONALE, ELAPSED_TIME);
        final List<SkippableEvaluation> children = List.of(Skipped.of(SIBLING_EXPRESSION, SkipCause.of(stranger)));

        assertThrows(
                InvalidEvaluationException.class,
                () -> new CompoundEvaluation(false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.of(stranger), children)
        );
    }

    @Test
    void givenDirectCauseIsAllChildren_whenConstruct_thenNoExceptionThrown() {

        final Evaluation sibling = new TerminalEvaluation(false, ConditionName.of("sibling"), RATIONALE, ELAPSED_TIME);
        final DirectCause cause = DirectCause.of(List.of(CHILD, sibling));

        final CompoundEvaluation evaluation = new CompoundEvaluation(
                false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME,
                cause, List.of(new Evaluated(CHILD), new Evaluated(sibling))
        );

        assertEquals(cause, evaluation.cause().direct());
    }

    @Test
    void givenSelfDirectCause_whenConstruct_thenNoExceptionThrown() {

        final CompoundEvaluation evaluation = new CompoundEvaluation(
                false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME,
                DirectCause.self(), CHILDREN
        );

        assertEquals(DirectCause.self(), evaluation.cause().direct());
    }

    @Test
    void givenSameEvaluatedChildTwice_whenConstruct_thenExceptionThrown() {

        final List<SkippableEvaluation> children = List.of(new Evaluated(CHILD), new Evaluated(CHILD));

        final InvalidEvaluationException exception = assertThrows(
                InvalidEvaluationException.class,
                () -> new CompoundEvaluation(false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.self(), children)
        );

        assertEquals("Evaluated child 'child' must not appear more than once", exception.getMessage());
    }

    @Test
    void givenEqualButSeparateEvaluatedChildren_whenConstruct_thenNoExceptionThrown() {

        final Evaluation copy = new TerminalEvaluation(false, ConditionName.of("child"), RATIONALE, ELAPSED_TIME);
        final List<SkippableEvaluation> children = List.of(new Evaluated(CHILD), new Evaluated(copy));

        final CompoundEvaluation evaluation = new CompoundEvaluation(
                false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME,
                DirectCause.self(), children
        );

        assertEquals(List.of(CHILD, copy), evaluation.evaluated());
    }

    @Test
    void givenChildAtMaximumDepth_whenConstructed_thenAtMaximumDepth() {
        assertEquals(Evaluation.MAXIMUM_DEPTH, chainOf(Evaluation.MAXIMUM_DEPTH).depth());
    }

    @Test
    void givenArguments_whenConstructed_thenAccessorsReturnArguments() {

        final DirectCause cause = DirectCause.of(CHILD);
        final CompoundEvaluation evaluation = new CompoundEvaluation(
                false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, cause, CHILDREN
        );

        assertFalse(evaluation.isTrue());
        assertEquals(NAME, evaluation.name().toString());
        assertEquals(RATIONALE, evaluation.rationale());
        assertEquals(Optional.of(ELAPSED_TIME), evaluation.duration());
        assertEquals(cause, evaluation.directCause());
        assertEquals(CHILDREN, evaluation.children());
    }

    @Test
    void givenChildAtMaximumDepth_whenWrapped_thenExceptionThrown() {

        final CompoundEvaluation atMaximum = chainOf(Evaluation.MAXIMUM_DEPTH);

        final InvalidEvaluationException exception = assertThrows(
                InvalidEvaluationException.class,
                () -> wrap(atMaximum)
        );

        assertEquals(
                "Evaluation '" + NAME + "' exceeds the maximum depth of " + Evaluation.MAXIMUM_DEPTH,
                exception.getMessage()
        );
    }

    private static List<SkippableEvaluation> terminals(final int count) {
        return IntStream.range(0, count)
                .mapToObj(i -> (SkippableEvaluation) new Evaluated(
                        new TerminalEvaluation(true, ConditionName.of("child"), RATIONALE, ELAPSED_TIME)))
                .toList();
    }

    @Test
    void givenChildrenAtMaximumSize_whenConstructed_thenAtMaximumSize() {

        final CompoundEvaluation evaluation = new CompoundEvaluation(
                true, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.self(), terminals(Evaluation.MAXIMUM_SIZE - 1)
        );

        assertEquals(Evaluation.MAXIMUM_SIZE, evaluation.size());
    }

    @Test
    void givenChildrenBeyondMaximumSize_whenConstructed_thenExceptionThrown() {

        final List<SkippableEvaluation> children = terminals(Evaluation.MAXIMUM_SIZE);

        final InvalidEvaluationException exception = assertThrows(
                InvalidEvaluationException.class,
                () -> new CompoundEvaluation(true, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.self(), children)
        );

        assertEquals(
                "Evaluation '" + NAME + "' exceeds the maximum size of " + Evaluation.MAXIMUM_SIZE,
                exception.getMessage()
        );
    }

    @Test
    void givenInvalidCauseAndBeyondMaximumDepth_whenConstructed_thenCauseReported() {

        final Evaluation stranger = new TerminalEvaluation(false, ConditionName.of("stranger"), RATIONALE, ELAPSED_TIME);
        final List<SkippableEvaluation> children = List.of(new Evaluated(chainOf(Evaluation.MAXIMUM_DEPTH)));

        final InvalidEvaluationException exception = assertThrows(
                InvalidEvaluationException.class,
                () -> new CompoundEvaluation(false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.of(stranger), children)
        );

        assertEquals("Direct cause 'stranger' must be an evaluated child of 'foo'", exception.getMessage());
    }

    private static List<Evaluation> distinctEvaluations(final int count) {
        return IntStream.range(0, count)
                .mapToObj(i -> (Evaluation) new TerminalEvaluation(false, ConditionName.of("child" + i), RATIONALE, ELAPSED_TIME))
                .toList();
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 15, 16, 17, 18, 40})
    void givenRepeatedEvaluatedChild_whenConstruct_thenExceptionThrownForAnyCount(final int count) {

        final List<Evaluation> evaluations = distinctEvaluations(count);

        for (final Evaluation repeated : List.of(evaluations.getFirst(), evaluations.getLast())) {

            final List<SkippableEvaluation> children = Stream.concat(evaluations.stream(), Stream.of(repeated))
                    .map(evaluation -> (SkippableEvaluation) new Evaluated(evaluation))
                    .toList();

            final InvalidEvaluationException exception = assertThrows(
                    InvalidEvaluationException.class,
                    () -> new CompoundEvaluation(false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.self(), children)
            );

            assertEquals(
                    "Evaluated child '" + repeated.name().toString() + "' must not appear more than once",
                    exception.getMessage()
            );
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 16, 17, 40})
    void givenDirectCause_whenConstruct_thenOnlyChildrenAcceptedForAnyCount(final int count) {

        final List<Evaluation> evaluations = distinctEvaluations(count);
        final List<SkippableEvaluation> children = evaluations.stream()
                .map(evaluation -> (SkippableEvaluation) new Evaluated(evaluation))
                .toList();
        final DirectCause valid = new DirectCause.Delegated(evaluations);
        final DirectCause invalid = DirectCause.of(distinctEvaluations(count).getLast());

        assertDoesNotThrow(
                () -> new CompoundEvaluation(false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, valid, children));
        assertThrows(
                InvalidEvaluationException.class,
                () -> new CompoundEvaluation(false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, invalid, children)
        );
    }

    // -------------------------------------------------------------------------
    // of
    // -------------------------------------------------------------------------

    @Test
    void givenSameEvaluatedChildTwice_whenOf_thenExceptionThrown() {

        final List<SkippableEvaluation> children = List.of(new Evaluated(CHILD), new Evaluated(CHILD));

        assertThrows(
                InvalidEvaluationException.class,
                () -> CompoundEvaluation.of(
                        TWO_CHILD_EXPRESSION, false, RATIONALE, ELAPSED_TIME, DirectCause.self(),
                        children
                )
        );
    }

    @Test
    void givenNullExpression_whenOf_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> CompoundEvaluation.of(null, true, RATIONALE, ELAPSED_TIME, DirectCause.self(), CHILDREN)
        );
    }

    @Test
    void givenNullRationale_whenOf_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> CompoundEvaluation.of(EXPRESSION, true, null, ELAPSED_TIME, DirectCause.self(), CHILDREN)
        );
    }

    @Test
    void givenNullDuration_whenOf_thenNoDuration() {

        final CompoundEvaluation evaluation =
                CompoundEvaluation.of(EXPRESSION, true, RATIONALE, null, DirectCause.self(), CHILDREN);

        assertEquals(Optional.empty(), evaluation.duration());
    }

    @Test
    void givenNullCause_whenOf_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> CompoundEvaluation.of(EXPRESSION, true, RATIONALE, ELAPSED_TIME, null, CHILDREN)
        );
    }

    @Test
    void givenNullChildren_whenOf_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> CompoundEvaluation.of(EXPRESSION, true, RATIONALE, ELAPSED_TIME, DirectCause.self(), null)
        );
    }

    @Test
    void givenNullChild_whenOf_thenExceptionThrown() {

        final List<SkippableEvaluation> children = Arrays.asList(new Evaluated(CHILD), null);

        assertThrows(
                NullPointerException.class,
                () -> CompoundEvaluation.of(TWO_CHILD_EXPRESSION, true, RATIONALE, ELAPSED_TIME, DirectCause.self(), children)
        );
    }

    @Test
    void givenValidData_whenOf_thenDataIsCorrect() {

        final DirectCause cause = DirectCause.of(CHILD);

        final CompoundEvaluation evaluation = CompoundEvaluation.of(
                EXPRESSION, false, RATIONALE, ELAPSED_TIME,
                cause, CHILDREN
        );

        assertFalse(evaluation.isTrue());
        assertTrue(evaluation.isFalse());
        assertEquals(NAME, evaluation.name().toString());
        assertEquals(RATIONALE, evaluation.rationale());
        assertEquals(Optional.of(ELAPSED_TIME), evaluation.duration());
        assertEquals(cause, evaluation.cause().direct());
        assertEquals(CHILDREN, evaluation.children());
        assertEquals(List.of(CHILD), evaluation.evaluated());
    }

    @Test
    void givenTrueResult_whenOf_thenIsTrueAndNotFalse() {

        final CompoundEvaluation evaluation = CompoundEvaluation.of(
                EXPRESSION, true, RATIONALE, ELAPSED_TIME,
                DirectCause.self(), CHILDREN
        );

        assertTrue(evaluation.isTrue());
        assertFalse(evaluation.isFalse());
    }

    @Test
    void givenMutableChildren_whenOf_thenChildrenAreCopied() {

        final List<SkippableEvaluation> children = new ArrayList<>(CHILDREN);

        final CompoundEvaluation evaluation = CompoundEvaluation.of(
                EXPRESSION, false, RATIONALE, ELAPSED_TIME,
                DirectCause.self(), children
        );

        children.clear();

        assertEquals(CHILDREN, evaluation.children());
        assertThrows(UnsupportedOperationException.class, () -> evaluation.children().clear());
    }

    @Test
    void givenFewerChildrenThanExpressionChildren_whenOf_thenExceptionThrown() {
        assertThrows(
                InvalidEvaluationException.class,
                () -> CompoundEvaluation.of(
                        TWO_CHILD_EXPRESSION, false, RATIONALE, ELAPSED_TIME, DirectCause.self(),
                        CHILDREN
                )
        );
    }

    @Test
    void givenMoreChildrenThanExpressionChildren_whenOf_thenExceptionThrown() {

        final Evaluation sibling = new TerminalEvaluation(true, ConditionName.of("sibling"), RATIONALE, ELAPSED_TIME);
        final List<SkippableEvaluation> children = List.of(new Evaluated(CHILD), new Evaluated(sibling));

        assertThrows(
                InvalidEvaluationException.class,
                () -> CompoundEvaluation.of(
                        EXPRESSION, false, RATIONALE, ELAPSED_TIME, DirectCause.self(),
                        children
                )
        );
    }

    @Test
    void givenSkippedChildCausedBySibling_whenOf_thenEvaluatedExcludesSkippedChild() {

        final List<SkippableEvaluation> children = List.of(
                new Evaluated(CHILD),
                Skipped.of(SIBLING_EXPRESSION, SkipCause.of(CHILD))
        );

        final CompoundEvaluation evaluation = CompoundEvaluation.of(
                TWO_CHILD_EXPRESSION, false, RATIONALE,
                ELAPSED_TIME, DirectCause.of(CHILD), children
        );

        assertEquals(children, evaluation.children());
        assertEquals(List.of(CHILD), evaluation.evaluated());
    }

    @Test
    void givenSkippedChildCausedByNonSibling_whenOf_thenExceptionThrown() {

        final Evaluation stranger = new TerminalEvaluation(false, ConditionName.of("child"), RATIONALE, ELAPSED_TIME);
        final List<SkippableEvaluation> children = List.of(
                new Evaluated(CHILD),
                Skipped.of(SIBLING_EXPRESSION, SkipCause.of(stranger))
        );

        assertThrows(
                InvalidEvaluationException.class,
                () -> CompoundEvaluation.of(
                        TWO_CHILD_EXPRESSION, false, RATIONALE, ELAPSED_TIME, DirectCause.of(CHILD),
                        children
                )
        );
    }

    @Test
    void givenDirectCauseNotAChild_whenOf_thenExceptionThrown() {

        final Evaluation stranger = new TerminalEvaluation(false, ConditionName.of("stranger"), RATIONALE, ELAPSED_TIME);

        assertThrows(
                InvalidEvaluationException.class,
                () -> CompoundEvaluation.of(
                        EXPRESSION, false, RATIONALE, ELAPSED_TIME, DirectCause.of(stranger),
                        CHILDREN
                )
        );
    }

    @Test
    void givenFewerChildrenThanExpression_whenOf_thenExceptionMessageAgreesWithCount() {

        final InvalidEvaluationException single = assertThrows(
                InvalidEvaluationException.class,
                () -> CompoundEvaluation.of(EXPRESSION, true, RATIONALE, ELAPSED_TIME, DirectCause.self(), List.of())
        );
        final InvalidEvaluationException multiple = assertThrows(
                InvalidEvaluationException.class,
                () -> CompoundEvaluation.of(TWO_CHILD_EXPRESSION, true, RATIONALE, ELAPSED_TIME, DirectCause.self(), List.of())
        );

        assertEquals("Expected 1 child from supplied expression but found 0", single.getMessage());
        assertEquals("Expected 2 children from supplied expression but found 0", multiple.getMessage());
    }

    // -------------------------------------------------------------------------
    // equals
    // -------------------------------------------------------------------------

    @Test
    void givenMatchingEvaluations_whenEquals_thenEqual() {

        final CompoundEvaluation evaluation1 = CompoundEvaluation.of(
                EXPRESSION, false, RATIONALE, ELAPSED_TIME,
                DirectCause.of(CHILD), CHILDREN
        );
        final CompoundEvaluation evaluation2 = CompoundEvaluation.of(
                EXPRESSION, false, RATIONALE, ELAPSED_TIME,
                DirectCause.of(CHILD), CHILDREN
        );

        assertEquals(evaluation1, evaluation2);
        assertEquals(evaluation1.hashCode(), evaluation2.hashCode());
    }

    @Test
    void givenDifferentResults_whenEquals_thenNotEqual() {

        final CompoundEvaluation evaluation1 = CompoundEvaluation.of(
                EXPRESSION, false, RATIONALE, ELAPSED_TIME,
                DirectCause.of(CHILD), CHILDREN
        );
        final CompoundEvaluation evaluation2 = CompoundEvaluation.of(
                EXPRESSION, true, RATIONALE, ELAPSED_TIME,
                DirectCause.of(CHILD), CHILDREN
        );

        assertNotEquals(evaluation1, evaluation2);
    }

    @Test
    void givenDeepEvaluation_whenEquals_thenCompletesQuickly() {

        final CompoundEvaluation a = chainOf(100);
        final CompoundEvaluation b = chainOf(100);

        assertTimeoutPreemptively(Duration.ofSeconds(5), () -> assertEquals(a, b));
    }

    @Test
    void givenDifferentDecidingChild_whenEquals_thenNotEqual() {

        final Evaluation first = new TerminalEvaluation(false, ConditionName.of("child"), RATIONALE, ELAPSED_TIME);
        final Evaluation second = new TerminalEvaluation(false, ConditionName.of("child"), RATIONALE, ELAPSED_TIME);
        final List<SkippableEvaluation> children = List.of(new Evaluated(first), new Evaluated(second));

        final CompoundEvaluation decidedByFirst = new CompoundEvaluation(
                false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.of(first), children);
        final CompoundEvaluation decidedBySecond = new CompoundEvaluation(
                false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.of(second), children);

        assertNotEquals(decidedByFirst, decidedBySecond);
    }

    @Test
    void givenDifferentSkippedCause_whenEquals_thenNotEqual() {

        final Evaluation first = new TerminalEvaluation(false, ConditionName.of("child"), RATIONALE, ELAPSED_TIME);
        final Evaluation second = new TerminalEvaluation(false, ConditionName.of("child"), RATIONALE, ELAPSED_TIME);

        final CompoundEvaluation skippedByFirst = new CompoundEvaluation(
                false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.of(first),
                List.of(new Evaluated(first), new Evaluated(second), Skipped.of(SIBLING_EXPRESSION, SkipCause.of(first)))
        );
        final CompoundEvaluation skippedBySecond = new CompoundEvaluation(
                false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.of(first),
                List.of(new Evaluated(first), new Evaluated(second), Skipped.of(SIBLING_EXPRESSION, SkipCause.of(second)))
        );

        assertNotEquals(skippedByFirst, skippedBySecond);
    }

    private static CompoundEvaluation withSkippedChild() {

        final Evaluation child = new TerminalEvaluation(false, ConditionName.of("child"), RATIONALE, ELAPSED_TIME);

        return new CompoundEvaluation(
                false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.of(child),
                List.of(new Evaluated(child), Skipped.of(SIBLING_EXPRESSION, SkipCause.of(child)))
        );
    }

    @Test
    void givenEqualStructure_whenEquals_thenEqualWithSameHashCode() {

        final CompoundEvaluation a = withSkippedChild();
        final CompoundEvaluation b = withSkippedChild();

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void givenWideEvaluation_whenEquals_thenCompletesQuickly() {

        final CompoundEvaluation a = wideEvaluation();
        final CompoundEvaluation b = wideEvaluation();

        assertTimeoutPreemptively(Duration.ofSeconds(5), () -> assertEquals(a, b));
    }

    private static Stream<Arguments> differentEvaluations() {

        final Description name = ConditionName.of(NAME);
        final Description otherName = ConditionName.of("bar");
        final Rationale otherRationale = new SimpleRationale("other", "actual");
        final DirectCause self = DirectCause.self();
        final DirectCause delegated = DirectCause.of(CHILD);

        return Stream.of(
                arguments("name", new CompoundEvaluation(false, otherName, RATIONALE, ELAPSED_TIME, self, CHILDREN)),
                arguments("rationale", new CompoundEvaluation(false, name, otherRationale, ELAPSED_TIME, self, CHILDREN)),
                arguments("duration", new CompoundEvaluation(false, name, RATIONALE, null, self, CHILDREN)),
                arguments("cause", new CompoundEvaluation(false, name, RATIONALE, ELAPSED_TIME, delegated, CHILDREN)),
                arguments("children", new CompoundEvaluation(false, name, RATIONALE, ELAPSED_TIME, self, List.of())),
                arguments("type", CHILD)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("differentEvaluations")
    void givenDifference_whenEquals_thenNotEqual(final String difference, final Evaluation other) {

        final CompoundEvaluation evaluation = new CompoundEvaluation(
                false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.self(), CHILDREN);

        assertNotEquals(evaluation, other);
    }

    private static CompoundEvaluation withSkippedGroup(final Expression... grandchildren) {

        final Evaluation child = new TerminalEvaluation(false, ConditionName.of("child"), RATIONALE, ELAPSED_TIME);
        final Expression group = AndExpression.named(ConditionName.of("group"), List.of(grandchildren));

        return new CompoundEvaluation(
                false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.of(child),
                List.of(new Evaluated(child), Skipped.of(group, SkipCause.of(child)))
        );
    }

    @Test
    void givenSameSkippedGroup_whenEquals_thenEqualWithSameHashCode() {

        final CompoundEvaluation a = withSkippedGroup(SIBLING_EXPRESSION);
        final CompoundEvaluation b = withSkippedGroup(SIBLING_EXPRESSION);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void givenSkippedGroupsWithDifferentChildren_whenEquals_thenNotEqual() {
        assertNotEquals(withSkippedGroup(SIBLING_EXPRESSION), withSkippedGroup(CHILD_EXPRESSION));
    }

    // -------------------------------------------------------------------------
    // depth
    // -------------------------------------------------------------------------

    @Test
    void givenTerminalChildren_whenDepth_thenOne() {
        assertEquals(1, new CompoundEvaluation(false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.of(CHILD), CHILDREN).depth());
    }

    @Test
    void givenNoChildren_whenDepth_thenOne() {
        assertEquals(1, new CompoundEvaluation(true, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.self(), List.of()).depth());
    }

    @Test
    void givenNestedChildren_whenDepth_thenOneMoreThanDeepestChild() {

        final Evaluation shallow = new TerminalEvaluation(true, ConditionName.of("shallow"), RATIONALE, ELAPSED_TIME);
        final Evaluation deepest = chainOf(3);
        final Evaluation middle = chainOf(1);

        final CompoundEvaluation evaluation = new CompoundEvaluation(
                false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.of(deepest),
                List.of(new Evaluated(shallow), new Evaluated(deepest), new Evaluated(middle))
        );

        assertEquals(4, evaluation.depth());
    }

    @Test
    void givenSkippedCompoundChild_whenDepth_thenSkippedChildNotCounted() {

        final Evaluation decider = new TerminalEvaluation(false, ConditionName.of("decider"), RATIONALE, ELAPSED_TIME);
        final Expression skipped = AndExpression.named(ConditionName.of("skipped"), List.of(AndExpression.named(ConditionName.of("nested"), List.of())));

        final CompoundEvaluation evaluation = new CompoundEvaluation(
                false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.of(decider),
                List.of(new Evaluated(decider), Skipped.of(skipped, SkipCause.of(decider)))
        );

        assertEquals(1, evaluation.depth());
    }

    @Test
    void givenManyChildren_whenDepth_thenOne() {

        final List<SkippableEvaluation> children = IntStream.range(0, 10_000)
                .mapToObj(i -> (SkippableEvaluation) new Evaluated(
                        new TerminalEvaluation(true, ConditionName.of("child"), RATIONALE, ELAPSED_TIME)))
                .toList();

        assertEquals(1, new CompoundEvaluation(true, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.self(), children).depth());
    }

    @Test
    void givenEvaluation_whenDepthCalledRepeatedly_thenSameDepth() {

        final CompoundEvaluation evaluation = chainOf(5);

        assertEquals(5, evaluation.depth());
        assertEquals(5, evaluation.depth());
    }

    // -------------------------------------------------------------------------
    // size
    // -------------------------------------------------------------------------

    @Test
    void givenNoChildren_whenSize_thenOne() {
        assertEquals(1, new CompoundEvaluation(true, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.self(), List.of()).size());
    }

    @Test
    void givenTerminalChildren_whenSize_thenOneMoreThanChildCount() {

        final List<SkippableEvaluation> children = IntStream.range(0, 3)
                .mapToObj(i -> (SkippableEvaluation) new Evaluated(
                        new TerminalEvaluation(true, ConditionName.of("child"), RATIONALE, ELAPSED_TIME)))
                .toList();

        assertEquals(4, new CompoundEvaluation(true, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.self(), children).size());
    }

    @Test
    void givenNestedChildren_whenSize_thenSumOfChildSizesPlusOne() {

        final Evaluation terminal = new TerminalEvaluation(true, ConditionName.of("terminal"), RATIONALE, ELAPSED_TIME);
        final Evaluation chain = chainOf(3);

        final CompoundEvaluation evaluation = new CompoundEvaluation(
                false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.of(chain),
                List.of(new Evaluated(terminal), new Evaluated(chain))
        );

        assertEquals(4, chain.size());
        assertEquals(1 + 1 + 4, evaluation.size());
    }

    @Test
    void givenSkippedChildren_whenSize_thenSkippedChildrenNotCounted() {

        final Evaluation decider = new TerminalEvaluation(false, ConditionName.of("decider"), RATIONALE, ELAPSED_TIME);
        final Expression skipped = AndExpression.named(ConditionName.of("skipped"), List.of(AndExpression.named(ConditionName.of("nested"), List.of())));

        final CompoundEvaluation evaluation = new CompoundEvaluation(
                false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.of(decider),
                List.of(new Evaluated(decider), Skipped.of(skipped, SkipCause.of(decider)))
        );

        assertEquals(2, evaluation.size());
    }

    @Test
    void givenEvaluation_whenSizeCalledRepeatedly_thenSameSize() {

        final CompoundEvaluation evaluation = chainOf(5);

        assertEquals(6, evaluation.size());
        assertEquals(6, evaluation.size());
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Test
    void givenEvaluatedAndSkippedChildren_whenToString_thenChildrenIncludedAndSkippedShownByName() {

        final Evaluation child = new TerminalEvaluation(false, ConditionName.of("child"), RATIONALE, ELAPSED_TIME);
        final CompoundEvaluation evaluation = new CompoundEvaluation(
                false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.of(child),
                List.of(new Evaluated(child), Skipped.of(SIBLING_EXPRESSION, SkipCause.of(child)))
        );

        assertEquals(
                "CompoundEvaluation[isTrue=false, name=" + NAME + ", children=[" + child + ", " +
                        "Skipped[name=" + SIBLING_EXPRESSION.name().toString() + "]]]",
                evaluation.toString()
        );
    }

    @Test
    void givenNestedEvaluation_whenToString_thenChildrenIncludedRecursively() {

        final Evaluation leaf = new TerminalEvaluation(false, ConditionName.of("leaf"), RATIONALE, ELAPSED_TIME);

        assertEquals(
                "CompoundEvaluation[isTrue=false, name=" + NAME + ", children=[" +
                        "CompoundEvaluation[isTrue=false, name=" + NAME + ", children=[" + leaf + "]]]]",
                wrap(wrap(leaf)).toString()
        );
    }

    @Test
    void givenDeepEvaluation_whenToString_thenCompletesQuickly() {

        final CompoundEvaluation evaluation = chainOf(100);

        assertTimeoutPreemptively(Duration.ofSeconds(5), () -> assertFalse(evaluation.toString().isEmpty()));
    }

    @Test
    void givenWideEvaluation_whenToString_thenCompletesQuickly() {

        final CompoundEvaluation evaluation = wideEvaluation();

        assertTimeoutPreemptively(Duration.ofSeconds(5), () -> assertFalse(evaluation.toString().isEmpty()));
    }

    // -------------------------------------------------------------------------
    // hashCode
    // -------------------------------------------------------------------------

    @Test
    void givenDeepEvaluation_whenHashCode_thenCompletesQuickly() {

        final CompoundEvaluation a = chainOf(100);
        final CompoundEvaluation b = chainOf(100);

        assertTimeoutPreemptively(Duration.ofSeconds(5), () -> assertEquals(a.hashCode(), b.hashCode()));
    }

    @Test
    void givenWideEvaluation_whenHashCode_thenCompletesQuickly() {

        final CompoundEvaluation a = wideEvaluation();
        final CompoundEvaluation b = wideEvaluation();

        assertTimeoutPreemptively(Duration.ofSeconds(5), () -> assertEquals(a.hashCode(), b.hashCode()));
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    // A chain of compound evaluations with the supplied depth, each caused by
    // its single child, ending in a terminal evaluation
    private static CompoundEvaluation chainOf(final int depth) {

        Evaluation evaluation = new TerminalEvaluation(false, ConditionName.of("leaf"), RATIONALE, ELAPSED_TIME);

        for (int i = 0; i < depth; i++) {
            evaluation = wrap(evaluation);
        }

        return (CompoundEvaluation) evaluation;
    }

    private static CompoundEvaluation wrap(final Evaluation child) {
        return new CompoundEvaluation(
                false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.of(child), List.of(new Evaluated(child))
        );
    }

    private static final List<Evaluation> MANY_EVALUATIONS = IntStream.range(0, 10_000)
            .mapToObj(i -> (Evaluation) new TerminalEvaluation(true, ConditionName.of("child"), RATIONALE, ELAPSED_TIME))
            .toList();

    // A compound evaluation with 10,000 children that are all direct causes
    private static CompoundEvaluation wideEvaluation() {

        final List<SkippableEvaluation> children = MANY_EVALUATIONS.stream()
                .map(evaluation -> (SkippableEvaluation) new Evaluated(evaluation))
                .toList();

        return new CompoundEvaluation(
                false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME, DirectCause.of(MANY_EVALUATIONS), children
        );
    }
}
