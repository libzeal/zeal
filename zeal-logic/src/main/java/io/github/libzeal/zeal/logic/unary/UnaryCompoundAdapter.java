package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.CompoundExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder.Context;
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
    public Description name() {
        return delegate.name();
    }

    @Override
    public List<Expression> children() {
        return delegate.children();
    }

    @Override
    public CompoundEvaluation evaluate(final EvaluationConfiguration configuration) {

        final CompoundEvaluation evaluation = delegate.evaluate(configuration);

        if (hints.equals(Hints.none())) {
            return evaluation;
        }

        final Rationale rationale = evaluation.rationale();
        final Context<T, CompoundEvaluation> context = new Context<>(subject, evaluation, evaluation.isTrue());

        return new CompoundEvaluation(
                evaluation.isTrue(),
                evaluation.name(),
                hints.rationale(
                        rationale.expected(),
                        rationale.negatedExpected(),
                        rationale.actual(),
                        context,
                        Capture.forResult(evaluation.isTrue())
                ),
                evaluation.duration().orElse(null),
                evaluation.directCause(),
                evaluation.children()
        );
    }

    @Override
    public String toString() {
        // The generated method would include the subject, which may be secret
        return "UnaryCompoundAdapter[delegate=" + delegate + "]";
    }
}
