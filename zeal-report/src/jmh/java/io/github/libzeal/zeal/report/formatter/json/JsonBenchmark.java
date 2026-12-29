package io.github.libzeal.zeal.report.formatter.json;

import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.operator.Operators;
import io.github.libzeal.zeal.logic.unary.Conditions;
import io.github.libzeal.zeal.report.formatter.FormatConfiguration;
import io.github.libzeal.zeal.report.Report;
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
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Fork(1)
@Warmup(iterations = 3, time = 500, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 5, time = 500, timeUnit = TimeUnit.MILLISECONDS)
public class JsonBenchmark {

    private static final int CHILDREN = 1_000;
    private static final int ELEMENTS = 10_000;

    private final JsonFormatter formatter = new JsonFormatter();

    private Evaluation failing = Operators.and(
            Conditions.<String>of("isNotBlank", s -> !s.isBlank()).bind("Sam"),
            Conditions.<String>of("isLongerThan[3]", s -> s.length() > 3).bind("Sam")
    ).evaluate(defaults());
    private Evaluation longList = Conditions.equalTo(List.of())
            .bind(IntStream.range(0, ELEMENTS).boxed().toList())
            .evaluate(defaults());
    private Evaluation manyChildren = Operators.or(Collections.nCopies(CHILDREN, Expressions.contradiction()))
            .evaluate(defaults());

    @Benchmark
    public Report failing() {
        return formatter.format(failing, FormatConfiguration.defaults());
    }

    @Benchmark
    public Report longList() {
        return formatter.format(longList, FormatConfiguration.defaults());
    }

    @Benchmark
    public Report manyChildren() {
        return formatter.format(manyChildren, FormatConfiguration.defaults());
    }
}
