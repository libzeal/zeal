package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.config.Environment;
import io.github.libzeal.zeal.config.ImplicitConfiguration;
import org.jspecify.annotations.Nullable;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

import java.util.Map;
import java.util.concurrent.TimeUnit;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Fork(2)
@Warmup(iterations = 3, time = 500, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 5, time = 500, timeUnit = TimeUnit.MILLISECONDS)
public class ConfigurationBenchmark {

    private static final Map<String, String> PROPERTIES = Map.of(
            "zeal.evaluation.timing", "true",
            "zeal.report.exception.text.maximum-line-width", "80",
            "zeal.report.exception.color", "true"
    );

    private final ImplicitConfiguration<AssertionConfiguration> withoutExternal =
            ImplicitAssertionConfiguration.readFrom(Environment.system());
    private final ImplicitConfiguration<AssertionConfiguration> withExternal =
            ImplicitAssertionConfiguration.readFrom(new FixedEnvironment());

    private static final class FixedEnvironment implements Environment {

        @Override
        public @Nullable String property(final String name) {
            return PROPERTIES.get(name);
        }

        @Override
        public @Nullable String variable(final String name) {
            return null;
        }

        @Override
        public void warn(final String warning) {
        }
    }

    @Benchmark
    public Object current() {
        return AssertionConfiguration.current();
    }

    @Benchmark
    public Object read() {
        return ImplicitAssertionConfiguration.readFrom(Environment.system());
    }

    @Benchmark
    public Object readWithSettings() {
        return ImplicitAssertionConfiguration.readFrom(new FixedEnvironment());
    }

    @Benchmark
    public Object update() {

        withoutExternal.update(c -> c.withEvaluation(e -> e.withTimingOn()));

        return withoutExternal.current();
    }

    @Benchmark
    public Object updateWithSettings() {

        withExternal.update(c -> c.withEvaluation(e -> e.withTimingOn()));

        return withExternal.current();
    }
}
