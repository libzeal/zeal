package io.github.libzeal.zeal.assertion;

import io.github.libzeal.zeal.assertion.error.AssertionFailedError;
import io.github.libzeal.zeal.assertion.error.PostconditionFailedException;
import io.github.libzeal.zeal.assertion.error.PreconditionFailedException;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.config.ZealConfiguration;
import io.github.libzeal.zeal.logic.unary.UnaryExpression;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.NullUnmarked;
import org.jspecify.annotations.Nullable;

import java.util.function.Supplier;

import static java.util.Objects.requireNonNull;

public final class ConfiguredAssertions {

    static final String PRECONDITION_MESSAGE = "Precondition failed";
    static final String ASSERTION_MESSAGE = "Assertion failed";
    static final String POSTCONDITION_MESSAGE = "Postcondition failed";

    private static final AssertionExpressionEvaluator<NullPointerException, PreconditionFailedException> REQUIREMENT =
            new AssertionExpressionEvaluator<>(NullPointerException::new, PreconditionFailedException::new);
    private static final AssertionExpressionEvaluator<AssertionFailedError, AssertionFailedError> CONFIRMATION =
            new AssertionExpressionEvaluator<>(AssertionFailedError::new, AssertionFailedError::new);
    private static final AssertionExpressionEvaluator<PostconditionFailedException, PostconditionFailedException> ASSURANCE =
            new AssertionExpressionEvaluator<>(PostconditionFailedException::new, PostconditionFailedException::new);

    private final ZealConfiguration configuration;

    ConfiguredAssertions(final ZealConfiguration configuration) {
        this.configuration = requireNonNull(configuration);
    }

    @NullUnmarked
    public <T> T require(final @NonNull UnaryExpression<@NonNull T> expression) {
        return require(expression, PRECONDITION_MESSAGE);
    }

    @NullUnmarked
    public <T> T require(final @NonNull UnaryExpression<@NonNull T> expression, final @Nullable String message) {
        return REQUIREMENT.evaluate(configuration, expression, message);
    }

    @NullUnmarked
    public <T> T require(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @NonNull Supplier<? extends @Nullable String> message
    ) {
        return REQUIREMENT.evaluate(configuration, expression, message);
    }

    public void require(final Expression expression) {
        REQUIREMENT.evaluate(configuration, expression, PRECONDITION_MESSAGE);
    }

    public void require(final Expression expression, final @Nullable String message) {
        REQUIREMENT.evaluate(configuration, expression, message);
    }

    public void require(final Expression expression, final Supplier<? extends @Nullable String> message) {
        REQUIREMENT.evaluate(configuration, expression, message);
    }

    @NullUnmarked
    public <T> T confirm(final @NonNull UnaryExpression<@NonNull T> expression) {
        return confirm(expression, ASSERTION_MESSAGE);
    }

    @NullUnmarked
    public <T> T confirm(final @NonNull UnaryExpression<@NonNull T> expression, final @Nullable String message) {
        return CONFIRMATION.evaluate(configuration, expression, message);
    }

    @NullUnmarked
    public <T> T confirm(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @NonNull Supplier<? extends @Nullable String> message
    ) {
        return CONFIRMATION.evaluate(configuration, expression, message);
    }

    public void confirm(final Expression expression) {
        CONFIRMATION.evaluate(configuration, expression, ASSERTION_MESSAGE);
    }

    public void confirm(final Expression expression, final @Nullable String message) {
        CONFIRMATION.evaluate(configuration, expression, message);
    }

    public void confirm(final Expression expression, final Supplier<? extends @Nullable String> message) {
        CONFIRMATION.evaluate(configuration, expression, message);
    }

    @NullUnmarked
    public <T> T ensure(final @NonNull UnaryExpression<@NonNull T> expression) {
        return ensure(expression, POSTCONDITION_MESSAGE);
    }

    @NullUnmarked
    public <T> T ensure(final @NonNull UnaryExpression<@NonNull T> expression, final @Nullable String message) {
        return ASSURANCE.evaluate(configuration, expression, message);
    }

    @NullUnmarked
    public <T> T ensure(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @NonNull Supplier<? extends @Nullable String> message
    ) {
        return ASSURANCE.evaluate(configuration, expression, message);
    }

    public void ensure(final Expression expression) {
        ASSURANCE.evaluate(configuration, expression, POSTCONDITION_MESSAGE);
    }

    public void ensure(final Expression expression, final @Nullable String message) {
        ASSURANCE.evaluate(configuration, expression, message);
    }

    public void ensure(final Expression expression, final Supplier<? extends @Nullable String> message) {
        ASSURANCE.evaluate(configuration, expression, message);
    }
}
