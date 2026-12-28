package io.github.libzeal.zeal.logic;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.logic.evaluation.SimpleRationale;
import io.github.libzeal.zeal.logic.evaluation.TerminalEvaluation;
import io.github.libzeal.zeal.logic.util.StopWatch;

import java.time.Duration;
import java.util.function.BooleanSupplier;
import org.jspecify.annotations.Nullable;

import static java.util.Objects.requireNonNull;

/**
 * An expression that wraps a {@link BooleanSupplier}. This allows any lambda
 * that returns a boolean value to be wrapped as an expression.
 *
 * @author Justin Albano
 * @since 0.5.0
 */
final class BooleanExpression implements TerminalExpression {

    private final Description name;
    private final BooleanSupplier supplier;

    /**
     * Creates a boolean expression.
     *
     * @param name
     *         The name of the expression.
     * @param supplier
     *         The boolean supplier to wrap.
     *
     * @throws NullPointerException
     *         The supplied name or supplier is {@code null}.
     */
    BooleanExpression(final Description name, final BooleanSupplier supplier) {
        this.name = requireNonNull(name);
        this.supplier = requireNonNull(supplier);
    }

    /**
     * Creates a boolean expression with a default name.
     *
     * @param supplier
     *         The boolean supplier to wrap.
     *
     * @throws NullPointerException
     *         The supplied supplier is {@code null}.
     */
    BooleanExpression(final BooleanSupplier supplier) {
        this(DEFAULT_NAME, supplier);
    }

    @Override
    public Description name() {
        return name;
    }

    @Override
    public TerminalEvaluation evaluate(final EvaluationConfiguration configuration) {

        final StopWatch stopWatch = StopWatch.started(configuration);
        final boolean passed = supplier.getAsBoolean();
        final Rationale rationale = new SimpleRationale("true", String.valueOf(passed));
        final @Nullable Duration elapsedTime = stopWatch.stop().orElse(null);

        return new TerminalEvaluation(passed, name, rationale, elapsedTime);
    }
}
