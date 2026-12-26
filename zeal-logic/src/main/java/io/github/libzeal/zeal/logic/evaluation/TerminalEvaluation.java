package io.github.libzeal.zeal.logic.evaluation;

import io.github.libzeal.zeal.logic.describe.Description;
import org.jspecify.annotations.Nullable;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;

import static java.util.Objects.requireNonNull;

/**
 * A simple evaluation that contains no children.
 *
 * @author Justin Albano
 */
public final class TerminalEvaluation implements Evaluation {

    private final boolean isTrue;
    private final Description name;
    private final Rationale rationale;
    private final @Nullable Duration duration;

    /**
     * Creates a new terminal evaluation.
     *
     * @param isTrue
     *         The result (true or false) of the evaluation.
     * @param name
     *         The name of the evaluation (often the name of the original
     *         expression).
     * @param rationale
     *         The rationale of the evaluation.
     * @param duration
     *         The duration that the evaluation took to complete, or
     *         {@code null} if it is not known (timing is off) or must not be
     *         known, such as when evaluating a secret.
     *
     * @throws NullPointerException
     *         The supplied name or rationale is {@code null}.
     */
    public TerminalEvaluation(
            final boolean isTrue,
            final Description name,
            final Rationale rationale,
            final @Nullable Duration duration
    ) {
        this.isTrue = isTrue;
        this.name = requireNonNull(name);
        this.rationale = requireNonNull(rationale);
        this.duration = duration;
    }

    @Override
    public boolean isTrue() {
        return isTrue;
    }

    @Override
    public Description name() {
        return name;
    }

    @Override
    public Rationale rationale() {
        return rationale;
    }

    @Override
    public Optional<Duration> duration() {
        return Optional.ofNullable(duration);
    }

    @Override
    public Cause cause() {
        return new Cause(this, DirectCause.self());
    }

    @Override
    public int depth() {
        return 0;
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public boolean equals(final Object o) {
        return o instanceof final TerminalEvaluation other
                && isTrue == other.isTrue
                && name.equals(other.name)
                && rationale.equals(other.rationale)
                && Objects.equals(duration, other.duration);
    }

    @Override
    public int hashCode() {
        return Objects.hash(isTrue, name, rationale, duration);
    }

    @Override
    public String toString() {
        return "TerminalEvaluation[isTrue=" + isTrue
                + ", name=" + name
                + ", rationale=" + rationale
                + ", duration=" + duration + "]";
    }
}
