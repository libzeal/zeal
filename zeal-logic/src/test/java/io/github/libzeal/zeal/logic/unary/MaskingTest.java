package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.CompoundExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Names;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.DirectCause;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.logic.evaluation.SecretEvaluationException;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import io.github.libzeal.zeal.logic.evaluation.TerminalEvaluation;
import io.github.libzeal.zeal.logic.format.text.DetailedTextEvaluationFormatter;
import io.github.libzeal.zeal.logic.operator.AndExpression;
import io.github.libzeal.zeal.logic.operator.NotExpression;
import io.github.libzeal.zeal.logic.operator.OrExpression;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

class MaskingTest {

    private static final String SECRET = "mellon";

    private static Condition<String> check(final String name, final Predicate<String> predicate) {
        return ConditionBuilder.of(predicate)
                .name(Names.of(name, SECRET))
                .expected(Statement.of("is ").value(SECRET))
                .hint("Subject starts with m")
                .build();
    }

    private static Condition<String> group(
            final Function<List<Expression>, ? extends CompoundExpression> operator,
            final List<Condition<String>> conditions
    ) {
        return subject -> new UnaryCompoundAdapter<>(
                subject,
                operator.apply(conditions.stream().<Expression>map(condition -> condition.bind(subject)).toList())
        );
    }

    private static void assertHidden(final Expression expression) {

        final Evaluation evaluation = expression.evaluate();

        assertFalse(new DetailedTextEvaluationFormatter().format(evaluation).contains(SECRET));
        assertFalse(expression.toString().contains(SECRET));
        assertFalse(evaluation.toString().contains(SECRET));
        assertEquals(Optional.empty(), evaluation.duration());
        assertSubjectUnreachable(evaluation);
    }

    /**
     * Follows every field of an evaluation, to ensure that none of them lead to
     * the subject or to an expression, which could be used to obtain it.
     */
    private static void assertSubjectUnreachable(final Evaluation evaluation) {

        final Set<Object> found = Collections.newSetFromMap(new IdentityHashMap<>());
        final Deque<Object> remaining = new ArrayDeque<>(List.of(evaluation));

        while (!remaining.isEmpty()) {

            final Object next = remaining.pop();

            if (!found.add(next)) {
                continue;
            }

            assertFalse(next instanceof Expression, () -> "Expression is reachable: " + next);
            assertNotEquals(SECRET, next);

            switch (next) {
                case final Collection<?> collection -> remaining.addAll(collection);
                case final Optional<?> optional -> optional.ifPresent(remaining::push);
                default -> remaining.addAll(fieldsOf(next));
            }
        }
    }

    private static List<Object> fieldsOf(final Object object) {

        final List<Object> values = new ArrayList<>();

        for (Class<?> type = object.getClass(); type != null; type = type.getSuperclass()) {

            if (!type.getPackageName().startsWith("io.github.libzeal")) {
                continue;
            }

            for (final Field field : type.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers())) {
                    try {
                        field.setAccessible(true);
                        Optional.ofNullable(field.get(object)).ifPresent(values::add);
                    }
                    catch (final IllegalAccessException e) {
                        fail(e);
                    }
                }
            }
        }

        return values;
    }

    // ------------------------------------------------------------------------
    // Terminal conditions
    // ------------------------------------------------------------------------

    @Test
    void givenFailingCheck_whenMasked_thenOnlyWordingKept() {

        final UnaryExpression<String> expression = check("isPassword", s -> false).masked().bind(SECRET);
        final TerminalEvaluation evaluation = assertInstanceOf(TerminalEvaluation.class, expression.evaluate());
        final Rationale rationale = evaluation.rationale();

        assertTrue(evaluation.isFalse());
        assertEquals("isPassword[(secret)]", evaluation.name().text());
        assertEquals("isPassword[(secret)]", expression.name().text());
        assertEquals("is (secret)", rationale.expected().text());
        assertEquals("not[is (secret)]", rationale.negatedExpected().text());
        assertEquals(new Description.Secret(), rationale.actual());
        assertEquals(Optional.empty(), rationale.hint());
        assertEquals(Optional.empty(), rationale.negatedHint());
        assertEquals(SECRET, expression.subject());
        assertHidden(expression);
    }

    @Test
    void givenPassingCheck_whenMasked_thenStillPasses() {

        final UnaryExpression<String> expression = check("isPassword", SECRET::equals).masked().bind(SECRET);

        assertTrue(expression.evaluate().isTrue());
        assertHidden(expression);
    }

    @Test
    void givenNullSubject_whenMasked_thenNullShown() {
        assertEquals(
                new Description.Null(),
                check("isPassword", s -> false).masked().bind(null).evaluate().rationale().actual()
        );
    }

    @Test
    void givenFixedCondition_whenMasked_thenReasonKept() {

        final Rationale rationale = Conditions.<String>fail(Names.of("isRing"), "Cannot compare to (null)")
                .masked()
                .bind(SECRET)
                .evaluate()
                .rationale();

        assertEquals("Cannot compare to (null)", rationale.hint().orElseThrow().text());
        assertEquals("Cannot compare to (null)", rationale.negatedHint().orElseThrow().text());
        assertEquals(new Description.Secret(), rationale.actual());
    }

    @Test
    void givenMaskedExpression_whenNegated_thenStillHidden() {

        final UnaryExpression<String> negated =
                check("isPassword", s -> true).masked().bind(SECRET).negated(Names.of("isNotPassword"));

        assertTrue(negated.evaluate().isFalse());
        assertHidden(negated);
    }

    @Test
    void givenConditionOfSupertype_whenMasked_thenMasked() {

        final Condition<? super String> condition = Conditions.<Object>equalTo(SECRET);

        assertHidden(condition.masked().bind(SECRET));
    }

    // ------------------------------------------------------------------------
    // Compound conditions
    // ------------------------------------------------------------------------

    @Test
    void givenCompoundCondition_whenMasked_thenEveryChildMasked() {

        final Condition<String> condition = group(
                children -> AndExpression.named(Names.of("all", SECRET), children),
                List.of(
                        check("first", s -> true),
                        group(
                                children -> OrExpression.named(Names.of("any", SECRET), children),
                                List.of(check("second", s -> false), check("third", s -> false))
                        ),
                        check("fourth", s -> true)
                )
        );
        final UnaryExpression<String> expression = condition.masked().bind(SECRET);
        final CompoundEvaluation evaluation = assertInstanceOf(CompoundEvaluation.class, expression.evaluate());
        final List<Evaluation> evaluated = evaluation.evaluated();

        assertEquals("all[(secret)]", evaluation.name().text());
        assertEquals("1 passed, 1 failed, 1 skipped", evaluation.rationale().actual().text());
        assertEquals(2, evaluated.size());
        assertEquals("any[(secret)]", evaluated.get(1).name().text());
        assertEquals(
                List.of("second[(secret)]", "third[(secret)]"),
                ((CompoundEvaluation) evaluated.get(1)).evaluated().stream().map(child -> child.name().text()).toList()
        );
        assertHidden(expression);

        // The causes must refer to the masked children, rather than to copies
        final DirectCause.Delegated cause =
                assertInstanceOf(DirectCause.Delegated.class, evaluation.directCause());
        final Skipped skipped = assertInstanceOf(Skipped.class, evaluation.children().get(2));

        assertSame(evaluated.get(1), cause.evaluations().getFirst());
        assertSame(evaluated.get(1), skipped.directCause().decidedBy().getFirst());
        assertEquals("fourth[(secret)]", skipped.name().text());
        assertInstanceOf(DirectCause.Self.class, evaluated.get(1).cause().direct());
    }

    @Test
    void givenSkippedCompoundCondition_whenMasked_thenItsChildrenMasked() {

        final Condition<String> condition = group(
                children -> AndExpression.named(Names.of("all"), children),
                List.of(
                        check("first", s -> false),
                        group(
                                children -> NotExpression.named(Names.of("none", SECRET), children.getFirst()),
                                List.of(check("second", s -> true))
                        )
                )
        );

        assertHidden(condition.masked().bind(SECRET));
    }

    @Test
    void givenMaskedConditionSkippedInOrdinaryGroup_whenEvaluate_thenSubjectUnreachable() {

        final Condition<String> all = group(
                children -> AndExpression.named(Names.of("all"), children),
                List.of(check("first", s -> true), check("second", s -> true))
        );
        final Evaluation evaluation = AndExpression.named(Names.of("AND"), List.of(
                Expressions.of(() -> false),
                check("terminal", s -> true).masked().bind(SECRET),
                all.masked().bind(SECRET)
        )).evaluate();

        assertEquals(3, ((CompoundEvaluation) evaluation).children().size());
        assertSubjectUnreachable(evaluation);
    }

    @Test
    void givenCompoundCondition_whenMasked_thenHintsDropped() {

        final Condition<String> condition = group(
                children -> AndExpression.named(Names.of("all"), children),
                List.of(Conditions.fail(Names.of("fail"), "Cannot compare to (null)"))
        );
        final CompoundEvaluation evaluation =
                (CompoundEvaluation) condition.masked().bind(SECRET).evaluate();

        assertEquals(Optional.empty(), evaluation.rationale().hint());
        assertEquals(Optional.empty(), evaluation.evaluated().getFirst().rationale().hint());
    }

    @Test
    void givenCompoundCondition_whenMasked_thenChildrenOfExpressionMasked() {

        final Condition<String> condition = group(
                children -> AndExpression.named(Names.of("all"), children),
                List.of(check("first", s -> true))
        );
        final CompoundUnaryExpression<String> expression =
                assertInstanceOf(CompoundUnaryExpression.class, condition.masked().bind(SECRET));

        assertEquals(1, expression.children().size());
        assertHidden(expression.children().getFirst());
    }

    // ------------------------------------------------------------------------
    // Exceptions
    // ------------------------------------------------------------------------

    @Test
    void givenThrowingCheck_whenMasked_thenExceptionReplaced() {

        final UnaryExpression<String> expression =
                check("isNumber", s -> Integer.parseInt(s) > 0).masked().bind(SECRET);

        final SecretEvaluationException exception =
                assertThrows(SecretEvaluationException.class, expression::evaluate);

        assertEquals(
                "Evaluating 'isNumber[(secret)]' failed with java.lang.NumberFormatException "
                        + "(its message is hidden because the value is secret)",
                exception.getMessage()
        );
        assertNull(exception.getCause());
    }

    @Test
    void givenThrowingCheckInCompoundCondition_whenMasked_thenExceptionReplaced() {

        final Condition<String> condition = group(
                children -> AndExpression.named(Names.of("all", SECRET), children),
                List.of(check("isNumber", s -> Integer.parseInt(s) > 0))
        );
        final UnaryExpression<String> expression = condition.masked().bind(SECRET);

        assertTrue(assertThrows(SecretEvaluationException.class, expression::evaluate)
                .getMessage()
                .startsWith("Evaluating 'all[(secret)]' failed with "));
    }

    @Test
    void givenConditionThatThrowsWhenBound_whenMasked_thenExceptionReplaced() {

        final Condition<String> condition = subject -> {
            throw new AssertionError(subject);
        };
        final Condition<String> masked = condition.masked();

        assertFalse(assertThrows(SecretEvaluationException.class, () -> masked.bind(SECRET))
                .getMessage()
                .contains(SECRET));
    }

    @Test
    void givenExpressionWithThrowingName_whenMasked_thenExceptionReplaced() {

        final UnaryExpression<String> terminal = Masking.mask(new ThrowingTerminal(), SECRET);
        final UnaryExpression<String> compound = Masking.mask(new ThrowingCompound(Optional.empty()), SECRET);

        assertExceptionHidden("(unnamed)", terminal::name);
        assertExceptionHidden("(unnamed)", terminal::evaluate);
        assertExceptionHidden("(unnamed)", compound::name);
        assertExceptionHidden("(unnamed)", compound::evaluate);
    }

    @Test
    void givenExpressionWithThrowingChildren_whenMasked_thenExceptionReplaced() {

        final Expression compound =
                Masking.mask(new ThrowingCompound(Optional.of(Names.of("all", SECRET))), SECRET);

        assertExceptionHidden("all[(secret)]", ((CompoundExpression) compound)::children);
        assertExceptionHidden("all[(secret)]", compound::evaluate);
    }

    private static void assertExceptionHidden(final String name, final Executable executable) {

        final SecretEvaluationException exception = assertThrows(SecretEvaluationException.class, executable);

        assertEquals(
                "Evaluating '" + name + "' failed with java.lang.IllegalStateException "
                        + "(its message is hidden because the value is secret)",
                exception.getMessage()
        );
        assertNull(exception.getCause());
    }

    private static final class ThrowingTerminal implements TerminalUnaryExpression<String> {

        @Override
        public String subject() {
            return SECRET;
        }

        @Override
        public Description name() {
            throw new IllegalStateException(SECRET);
        }

        @Override
        public TerminalEvaluation evaluate() {
            throw new IllegalStateException(SECRET);
        }
    }

    private record ThrowingCompound(Optional<Description> named) implements CompoundUnaryExpression<String> {

        @Override
        public String subject() {
            return SECRET;
        }

        @Override
        public Description name() {
            return named.orElseThrow(() -> new IllegalStateException(SECRET));
        }

        @Override
        public List<Expression> children() {
            throw new IllegalStateException(SECRET);
        }

        @Override
        public CompoundEvaluation evaluate() {
            throw new IllegalStateException(SECRET);
        }
    }

    @Test
    void givenVirtualMachineError_whenMasked_thenNotReplaced() {

        final UnaryExpression<String> expression = check("overflow", s -> {
            throw new StackOverflowError();
        }).masked().bind(SECRET);

        assertThrows(StackOverflowError.class, expression::evaluate);
    }
}
