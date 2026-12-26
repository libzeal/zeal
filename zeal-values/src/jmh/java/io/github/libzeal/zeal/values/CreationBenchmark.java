package io.github.libzeal.zeal.values;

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

import static io.github.libzeal.zeal.values.Values.value;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Fork(2)
@Warmup(iterations = 3, time = 500, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 5, time = 500, timeUnit = TimeUnit.MILLISECONDS)
public class CreationBenchmark {

    private String name = "Frodo";

    @Benchmark
    public Object noConditions() {
        return value(name);
    }

    @Benchmark
    public Object oneCondition() {
        return value(name).isNotBlank();
    }

    @Benchmark
    public Object threeConditions() {
        return value(name).isNotNull().isNotBlank().isLongerThan(3);
    }

    @Benchmark
    public Object tenConditions() {
        return EvaluationBenchmark.tenConditions(name);
    }
}
