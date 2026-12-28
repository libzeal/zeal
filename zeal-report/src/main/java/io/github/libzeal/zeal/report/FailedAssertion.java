package io.github.libzeal.zeal.report;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.util.LazyConstant;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import static java.util.Objects.requireNonNull;

public final class FailedAssertion {

    private final Evaluation evaluation;
    private final @Nullable String message;
    private final LazyConstant<List<StackTraceElement>> stackTrace;

    private FailedAssertion(
            final Evaluation evaluation,
            final @Nullable String message,
            final LazyConstant<List<StackTraceElement>> stackTrace
    ) {
        this.evaluation = requireNonNull(evaluation);
        this.message = message;
        this.stackTrace = stackTrace;
    }

    public static FailedAssertion of(
            final Evaluation evaluation,
            final @Nullable String message,
            final Supplier<List<StackTraceElement>> stackTrace
    ) {

        requireNonNull(stackTrace);

        return new FailedAssertion(evaluation, message, LazyConstant.of(() -> List.copyOf(stackTrace.get())));
    }

    public Evaluation evaluation() {
        return evaluation;
    }

    public Optional<String> message() {
        return Optional.ofNullable(message);
    }

    public List<StackTraceElement> stackTrace() {
        return stackTrace.get();
    }
}
