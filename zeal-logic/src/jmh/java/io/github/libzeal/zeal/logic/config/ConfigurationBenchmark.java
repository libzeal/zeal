package io.github.libzeal.zeal.logic.config;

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
            ConfigurationKeys.Evaluation.TIMING.property(), "true",
            ConfigurationKeys.TextFormatter.MAXIMUM_LINE_WIDTH.property(), "80",
            ConfigurationKeys.TextFormatter.ROOT_CAUSES_MAXIMUM_TRACE_NAMES.property(), "20",
            ConfigurationKeys.TextFormatter.TREE_MAXIMUM_CHILDREN.property(), "20"
    );

    private final ImplicitZealConfiguration withoutExternal =
            new ImplicitZealConfiguration(ExternalZealConfiguration.read());
    private final ImplicitZealConfiguration withExternal = new ImplicitZealConfiguration(external());

    private static ExternalZealConfiguration external() {
        return new ExternalZealConfiguration(new FixedEnvironment());
    }

    private static final class FixedEnvironment implements ExternalZealConfiguration.Environment {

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
        return ZealConfiguration.current();
    }

    @Benchmark
    public Object read() {
        return ExternalZealConfiguration.read();
    }

    @Benchmark
    public Object readWithSettings() {
        return external();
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
