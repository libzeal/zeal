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

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.values.Values.value;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Fork(2)
@Warmup(iterations = 3, time = 500, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 5, time = 500, timeUnit = TimeUnit.MILLISECONDS)
public class TypeBenchmark {

    private enum Race { HOBBIT, ELF, DWARF }

    private String string = "Frodo";
    private Integer integer = 33;
    private Double decimal = 33.5;
    private Race race = Race.HOBBIT;
    private List<String> list = List.of("Frodo", "Sam", "Merry");
    private Map<String, Integer> map = Map.of("Frodo", 50, "Sam", 38, "Merry", 36);
    private int[] array = {50, 38, 36};

    @Benchmark
    public Object stringPassing() {
        return value(string).isEqualTo("Frodo").evaluate(defaults());
    }

    @Benchmark
    public Object stringFailing() {
        return value(string).isEqualTo("Bilbo").evaluate(defaults());
    }

    @Benchmark
    public Object integerPassing() {
        return value(integer).isGreaterThan(18).evaluate(defaults());
    }

    @Benchmark
    public Object integerFailing() {
        return value(integer).isGreaterThan(50).evaluate(defaults());
    }

    @Benchmark
    public Object doublePassing() {
        return value(decimal).isGreaterThan(18.0).evaluate(defaults());
    }

    @Benchmark
    public Object doubleFailing() {
        return value(decimal).isGreaterThan(50.0).evaluate(defaults());
    }

    @Benchmark
    public Object enumPassing() {
        return value(race).isEqualTo(Race.HOBBIT).evaluate(defaults());
    }

    @Benchmark
    public Object enumFailing() {
        return value(race).isEqualTo(Race.ELF).evaluate(defaults());
    }

    @Benchmark
    public Object listPassing() {
        return value(list).includes("Merry").evaluate(defaults());
    }

    @Benchmark
    public Object listFailing() {
        return value(list).includes("Pippin").evaluate(defaults());
    }

    @Benchmark
    public Object mapPassing() {
        return value(map).includesKey("Merry").evaluate(defaults());
    }

    @Benchmark
    public Object mapFailing() {
        return value(map).includesKey("Pippin").evaluate(defaults());
    }

    @Benchmark
    public Object arrayPassing() {
        return value(array).includes(36).evaluate(defaults());
    }

    @Benchmark
    public Object arrayFailing() {
        return value(array).includes(28).evaluate(defaults());
    }
}
