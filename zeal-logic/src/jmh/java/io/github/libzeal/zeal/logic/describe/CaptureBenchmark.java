package io.github.libzeal.zeal.logic.describe;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Fork(1)
@Warmup(iterations = 3, time = 500, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 5, time = 500, timeUnit = TimeUnit.MILLISECONDS)
public class CaptureBenchmark {

    // The size of each value compared to its limit. A value over the limit
    // should take about as long as a value at the limit.
    @Param({"1", "10"})
    private int timesLimit;

    private String text;
    private List<Integer> elements;
    private List<Integer> summarized;

    @Setup
    public void setUp() {
        text = "x".repeat(CaptureLimits.MAX_LENGTH * timesLimit);
        elements = IntStream.range(0, CaptureLimits.MAX_SEQUENCE_ELEMENTS * timesLimit).boxed().toList();
        summarized = IntStream.range(0, CaptureLimits.MAX_SUMMARY_ELEMENTS * timesLimit).boxed().toList();
    }

    @Benchmark
    public Object text() {
        return Description.of(text);
    }

    @Benchmark
    public Object elements() {
        return Description.of(elements);
    }

    @Benchmark
    public Object summary() {
        return Description.summaryOf(summarized);
    }
}
