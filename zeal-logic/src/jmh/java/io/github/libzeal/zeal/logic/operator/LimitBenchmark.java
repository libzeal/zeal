package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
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
public class LimitBenchmark {

    // The group itself counts as one evaluation
    private static final int CHILDREN = Evaluation.MAXIMUM_SIZE - 1;

    private Expression deepest;
    private Expression largest;

    @Setup
    public void setUp() {

        deepest = Expressions.tautology();

        for (int i = 0; i < Expression.MAXIMUM_DEPTH; i++) {
            deepest = Operators.and(deepest);
        }

        largest = Operators.and(Collections.nCopies(CHILDREN, Expressions.tautology()));
    }

    @Benchmark
    public Object deepest() {
        return deepest.evaluate(defaults());
    }

    @Benchmark
    public Object largest() {
        return largest.evaluate(defaults());
    }
}
