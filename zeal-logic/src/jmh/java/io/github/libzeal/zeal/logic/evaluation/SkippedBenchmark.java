package io.github.libzeal.zeal.logic.evaluation;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.operator.Operators;
import io.github.libzeal.zeal.logic.unary.Conditions;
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

import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Fork(1)
@Warmup(iterations = 3, time = 500, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 5, time = 500, timeUnit = TimeUnit.MILLISECONDS)
public class SkippedBenchmark {

    private static final int CHILDREN = 1_000;

    private Expression conditions;
    private Expression groups;
    private Expression shared;

    @Setup
    public void setUp() {

        final Expression failing = Expressions.contradiction();
        final Expression condition = Conditions.equalTo("Frodo").bind("Frodo");

        conditions = Operators.and(
                Stream.concat(Stream.of(failing), Stream.generate(() -> condition).limit(CHILDREN)).toList()
        );
        groups = Operators.and(
                failing,
                Operators.and(
                        Stream.generate(() -> Operators.and(condition, condition, condition)).limit(CHILDREN).toList()
                )
        );

        Expression nested = condition;

        // The outermost group adds the last level
        for (int i = 0; i < Expression.MAXIMUM_DEPTH - 1; i++) {
            nested = Operators.and(nested, nested);
        }

        shared = Operators.and(failing, nested);
    }

    @Benchmark
    public Object conditions() {
        return conditions.evaluate(defaults());
    }

    @Benchmark
    public Object groups() {
        return groups.evaluate(defaults());
    }

    @Benchmark
    public Object sharedGroups() {
        return shared.evaluate(defaults());
    }
}
