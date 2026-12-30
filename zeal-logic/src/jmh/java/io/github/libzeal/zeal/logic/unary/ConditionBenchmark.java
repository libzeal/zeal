package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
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

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Fork(2)
@Warmup(iterations = 3, time = 500, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 5, time = 500, timeUnit = TimeUnit.MILLISECONDS)
public class ConditionBenchmark {

    private String name = "Frodo";
    private String other = "Bilbo";
    private Condition<String> isLongName = isLongerThan(3);

    private static Condition<String> isLongerThan(final int length) {
        return ConditionBuilder.<String>of(s -> s.length() > length)
                .name(ConditionName.of("isLongerThan", length))
                .expected(Statement.of("length > ").value(length))
                .build();
    }

    @Benchmark
    public Object create() {
        return isLongerThan(name.length());
    }

    @Benchmark
    public Object evaluate() {
        return isLongName.bind(name).evaluate(defaults());
    }

    @Benchmark
    public Object evaluateMasked() {
        return isLongName.masked().bind(name).evaluate(defaults());
    }

    @Benchmark
    public Object equalToPassing() {
        return Conditions.<String>equalTo(name).bind(name).evaluate(defaults());
    }

    @Benchmark
    public Object equalToFailing() {
        return Conditions.<String>equalTo(name).bind(other).evaluate(defaults());
    }
}
