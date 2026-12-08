package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.CompoundExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.logic.evaluation.SimpleRationale;
import io.github.libzeal.zeal.logic.unary.ObservableUnaryExpression.Context;
import io.github.libzeal.zeal.logic.unary.ObservableUnaryExpression.Hints;
import org.jspecify.annotations.Nullable;

import java.util.List;

record UnaryCompoundAdapter<T>(
        @Nullable T subject,
        CompoundExpression delegate,
        Hints<T, CompoundEvaluation> hints
) implements CompoundUnaryExpression<T> {

    UnaryCompoundAdapter(final @Nullable T subject, final CompoundExpression delegate) {
        this(subject, delegate, Hints.none());
    }

    @Override
    public String name() {
        return delegate.name();
    }

    @Override
    public List<Expression> children() {
        return delegate.children();
    }

    @Override
    public CompoundEvaluation evaluate() {

        final CompoundEvaluation evaluation = delegate.evaluate();

        if (hints.equals(Hints.none())) {
            return evaluation;
        }

        final Rationale rationale = evaluation.rationale();
        final Context<T, CompoundEvaluation> context = new Context<>(subject, evaluation, evaluation.isTrue());

        return new CompoundEvaluation(
                evaluation.isTrue(),
                evaluation.name(),
                new SimpleRationale(
                        rationale.expected(),
                        rationale.negatedExpected(),
                        rationale.actual(),
                        hints.forOutcome(context),
                        hints.negatedForOutcome(context)
                ),
                evaluation.duration(),
                evaluation.directCause(),
                evaluation.children()
        );
    }
}
