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

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.values.Values.value;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Fork(1)
@Warmup(iterations = 3, time = 500, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 5, time = 500, timeUnit = TimeUnit.MILLISECONDS)
public class LargeValueBenchmark {

    private static final int CHARACTERS = 100_000;
    private static final int ELEMENTS = 10_000;
    private static final int NUMBERS = 100_000;

    // The strings are separate objects, so that they cannot be compared by
    // identity
    private String text = "Frodo ".repeat(CHARACTERS / 6);
    private String sameText = "Frodo ".repeat(CHARACTERS / 6);
    private String otherText = text.substring(0, text.length() - 1) + "!";
    private List<Integer> list = IntStream.range(0, ELEMENTS).boxed().toList();
    private Map<Integer, Integer> map = list.stream().collect(Collectors.toMap(Function.identity(), Function.identity()));
    private int[] array = IntStream.range(0, NUMBERS).toArray();
    private long sum = IntStream.range(0, NUMBERS).asLongStream().sum();

    @Benchmark
    public Object equalText() {
        return value(text).isEqualTo(sameText).evaluate(defaults());
    }

    @Benchmark
    public Object textDifferentAtEnd() {
        return value(text).isEqualTo(otherText).evaluate(defaults());
    }

    @Benchmark
    public Object listFoundLast() {
        return value(list).includes(ELEMENTS - 1).evaluate(defaults());
    }

    @Benchmark
    public Object listNotFound() {
        return value(list).includes(-1).evaluate(defaults());
    }

    @Benchmark
    public Object listAllSatisfy() {
        return value(list).allSatisfy(element -> element >= 0).evaluate(defaults());
    }

    @Benchmark
    public Object listIncludesAll() {
        return value(list).includesAll(list).evaluate(defaults());
    }

    @Benchmark
    public Object mapFound() {
        return value(map).includesKey(ELEMENTS - 1).evaluate(defaults());
    }

    @Benchmark
    public Object mapAllValuesSatisfy() {
        return value(map).allValuesSatisfy(element -> element >= 0).evaluate(defaults());
    }

    @Benchmark
    public Object arraySum() {
        return value(array).sumIs(sum).evaluate(defaults());
    }

    @Benchmark
    public Object arrayAscending() {
        return value(array).isAscending().evaluate(defaults());
    }
}
