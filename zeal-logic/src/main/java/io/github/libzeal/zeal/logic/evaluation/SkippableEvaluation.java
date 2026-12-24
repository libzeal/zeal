package io.github.libzeal.zeal.logic.evaluation;

import io.github.libzeal.zeal.logic.CompoundExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.TerminalExpression;
import io.github.libzeal.zeal.logic.describe.Description;

import java.util.List;
import java.util.Objects;

import static java.util.Objects.requireNonNull;

/**
 * An evaluation that could have been skipped. This is primarily used for
 * {@link CompoundEvaluation}s, where a child evaluation may be skipped. This
 * allows clients to forego the processing of an expression (not compute the
 * evaluation) while still allowing the casual information about why that
 * evaluation was skipped to be recorded.
 *
 * @author Justin Albano
 * @since 0.5.0
 */
public sealed interface SkippableEvaluation {

    /**
     * Obtains the name of the evaluation.
     *
     * @return The name of the evaluation.
     */
    Description name();

    /**
     * A skippable evaluation that was evaluated.
     *
     * @param evaluation
     *         The corresponding evaluation.
     */
    record Evaluated(Evaluation evaluation) implements SkippableEvaluation {

        /**
         * Creates a new evaluated skippable evaluation.
         *
         * @param evaluation
         *         The corresponding evaluation.
         *
         * @throws NullPointerException
         *         The supplied evaluation is {@code null}.
         */
        public Evaluated {
            requireNonNull(evaluation);
        }

        @Override
        public Description name() {
            return evaluation.name();
        }
    }

    /**
     * A skipped evaluation.
     */
    sealed interface Skipped extends SkippableEvaluation {

        /**
         * Creates the skipped evaluation that corresponds to the supplied
         * expression.
         *
         * @param expression
         *         The expression whose evaluation was skipped.
         * @param directCause
         *         The direct cause that led to the evaluation being skipped.
         *
         * @return A {@link SkippedTerminal} if the expression is terminal, or a
         * {@link SkippedCompound} if it is compound.
         *
         * @throws NullPointerException
         *         Any of the supplied arguments are {@code null}.
         */
        static Skipped of(final Expression expression, final SkipCause directCause) {
            return switch (expression) {
                case final TerminalExpression terminal ->
                        new SkippedTerminal(terminal.name(), directCause);
                case final CompoundExpression compound ->
                        new SkippedCompound(ExpressionOutline.of(compound), directCause);
            };
        }

        private static Skipped ofOutline(final ExpressionOutline outline, final SkipCause directCause) {
            return outline.isCompound() ?
                    new SkippedCompound(outline, directCause) :
                    new SkippedTerminal(outline.name(), directCause);
        }

        /**
         * Obtains the direct cause that led to the evaluation being skipped.
         *
         * @return The direct cause.
         */
        SkipCause directCause();

        Skipped masked(SkipCause directCause);
    }

    /**
     * A skipped terminal expression.
     *
     * @param name
     *         The name of the expression whose evaluation was skipped.
     * @param directCause
     *         The direct cause that led to the evaluation being skipped.
     */
    record SkippedTerminal(
            Description name,
            SkipCause directCause
    ) implements Skipped {

        /**
         * Creates a skipped terminal expression.
         *
         * @param name
         *         The name of the expression whose evaluation was skipped.
         * @param directCause
         *         The direct cause that led to the evaluation being skipped.
         *
         * @throws NullPointerException
         *         Any of the supplied arguments are {@code null}.
         */
        public SkippedTerminal {
            requireNonNull(name);
            requireNonNull(directCause);
        }

        @Override
        public SkippedTerminal masked(final SkipCause directCause) {
            return new SkippedTerminal(name.masked(), directCause);
        }
    }

    /**
     * A skipped compound expression.
     */
    final class SkippedCompound implements Skipped {

        private final ExpressionOutline outline;
        private final SkipCause directCause;

        SkippedCompound(final ExpressionOutline outline, final SkipCause directCause) {
            this.outline = requireNonNull(outline);
            this.directCause = requireNonNull(directCause);
        }

        @Override
        public Description name() {
            return outline.name();
        }

        @Override
        public SkipCause directCause() {
            return directCause;
        }

        /**
         * Obtains the children of the skipped expression. Each child was
         * skipped because this expression was skipped (see
         * {@link SkipCause.Inherited}).
         *
         * @return The skipped children, in order.
         */
        public List<Skipped> children() {

            final SkipCause inherited = new SkipCause.Inherited(this);

            return outline.children()
                    .stream()
                    .map(child -> Skipped.ofOutline(child, inherited))
                    .toList();
        }

        @Override
        public SkippedCompound masked(final SkipCause directCause) {
            return new SkippedCompound(outline.masked(), directCause);
        }

        ExpressionOutline outline() {
            return outline;
        }

        @Override
        public boolean equals(final Object o) {
            return o instanceof final SkippedCompound other
                    && outline.equals(other.outline)
                    && directCause.equals(other.directCause);
        }

        @Override
        public int hashCode() {
            return Objects.hash(outline, directCause);
        }

        @Override
        public String toString() {
            return "SkippedCompound[name=" + name().text() + ", directCause=" + directCause + "]";
        }
    }
}
