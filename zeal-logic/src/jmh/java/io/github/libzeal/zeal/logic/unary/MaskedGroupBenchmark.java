package io.github.libzeal.zeal.logic.unary;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

import java.util.Collections;
import java.util.concurrent.TimeUnit;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Fork(1)
@Warmup(iterations = 3, time = 500, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 5, time = 500, timeUnit = TimeUnit.MILLISECONDS)
public class MaskedGroupBenchmark {

    private static final int CHILDREN = 1_000;

    private String name = "Frodo";
    private Condition<String> group = Conditions.allOf(
            Collections.nCopies(CHILDREN, Conditions.<String>of("isHobbit", s -> true))
    );

    @Benchmark
    public Object unmasked() {
        return group.bind(name).evaluate(defaults());
    }

    @Benchmark
    public Object masked() {
        return group.masked().bind(name).evaluate(defaults());
    }
}
