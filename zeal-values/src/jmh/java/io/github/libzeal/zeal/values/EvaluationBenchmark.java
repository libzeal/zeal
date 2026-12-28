package io.github.libzeal.zeal.values;

import io.github.libzeal.zeal.values.core.StringValue;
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

import java.util.concurrent.TimeUnit;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.values.Secrets.secret;
import static io.github.libzeal.zeal.values.Values.value;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Fork(2)
@Warmup(iterations = 3, time = 500, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 5, time = 500, timeUnit = TimeUnit.MILLISECONDS)
public class EvaluationBenchmark {

    private String name = "Frodo";
    private String blank = " ";
    private String shortName = "Sam";
    private @Nullable String missing = null;

    private static StringValue canonical(final @Nullable String name) {
        return value(name).isNotNull().isNotBlank().isLongerThan(3);
    }

    static StringValue tenConditions(final String name) {
        return value(name)
                .isNotNull()
                .isNotBlank()
                .isNotEmpty()
                .isLongerThan(3)
                .isShorterThan(10)
                .startsWith('F')
                .endsWith('o')
                .includes('d')
                .excludes('x')
                .isNotEqualTo("Sauron");
    }

    @Benchmark
    public Object passing() {
        return canonical(name).evaluate(defaults());
    }

    @Benchmark
    public Object failingFirst() {
        return value(blank).isNotBlank().isLongerThan(3).startsWith('F').evaluate(defaults());
    }

    @Benchmark
    public Object failingLast() {
        return canonical(shortName).evaluate(defaults());
    }

    @Benchmark
    public Object nullSubject() {
        return canonical(missing).evaluate(defaults());
    }

    @Benchmark
    public Object tenPassing() {
        return tenConditions(name).evaluate(defaults());
    }

    @Benchmark
    public Object secretPassing() {
        return secret(value(name)).isNotNull().isNotBlank().isLongerThan(3).evaluate(defaults());
    }

    @Benchmark
    public Object secretFailing() {
        return secret(value(shortName)).isNotNull().isNotBlank().isLongerThan(3).evaluate(defaults());
    }
}
