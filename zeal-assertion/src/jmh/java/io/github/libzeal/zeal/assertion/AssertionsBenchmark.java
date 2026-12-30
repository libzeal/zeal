package io.github.libzeal.zeal.assertion;

import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.Conditions;
import io.github.libzeal.zeal.logic.unary.UnaryExpression;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

import static io.github.libzeal.zeal.assertion.Assertions.confirm;
import static io.github.libzeal.zeal.assertion.Assertions.ensure;
import static io.github.libzeal.zeal.assertion.Assertions.require;
import static io.github.libzeal.zeal.assertion.Assertions.requireOrThrow;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Fork(2)
@Warmup(iterations = 3, time = 500, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 5, time = 500, timeUnit = TimeUnit.MILLISECONDS)
public class AssertionsBenchmark {

    private static final Condition<String> IS_LONG_NAME = Conditions.allOf(
            Conditions.of("isNotNull", s -> true),
            Conditions.of("isNotBlank", s -> !s.isBlank()),
            Conditions.of("isLongerThan[3]", s -> s.length() > 3)
    );

    private String name = "Frodo";
    private String shortName = "Sam";

    private static UnaryExpression<String> canonical(final String name) {
        return IS_LONG_NAME.bind(name);
    }

    @Benchmark
    public Object requirePassing() {
        return require(canonical(name));
    }

    @Benchmark
    public Object confirmPassing() {
        return confirm(canonical(name));
    }

    @Benchmark
    public Object ensurePassing() {
        return ensure(canonical(name));
    }

    @Benchmark
    public Object requirePassingWithMessage() {
        return require(canonical(name), "Name must be long");
    }

    @Benchmark
    public Object requirePassingWithSuppliedMessage() {
        return require(canonical(name), () -> "Name must be long: " + name);
    }

    @Benchmark
    public Object requireFailing() {

        try {
            return require(canonical(shortName));
        }
        catch (final IllegalArgumentException e) {
            return e;
        }
    }

    @Benchmark
    public Object requireOrThrowPassing() {
        return requireOrThrow(canonical(name), IllegalStateException::new);
    }

    @Benchmark
    public Object requireOrThrowFailing() {

        try {
            return requireOrThrow(canonical(shortName), IllegalStateException::new);
        }
        catch (final IllegalStateException e) {
            return e;
        }
    }

    // The same conditions without Zeal, for comparison
    @Benchmark
    public Object handWritten() {

        if (name == null || name.isBlank() || name.length() <= 3) {
            throw new IllegalArgumentException("Name must be long");
        }

        return name;
    }

    @Benchmark
    public Object requireNonNull() {
        return Objects.requireNonNull(name);
    }
}
