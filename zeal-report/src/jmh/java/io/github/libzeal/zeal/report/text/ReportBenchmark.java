package io.github.libzeal.zeal.report.text;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.operator.Operators;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.Conditions;
import io.github.libzeal.zeal.report.Report;
import io.github.libzeal.zeal.report.ReportConfiguration;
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
public class ReportBenchmark {

    private static final int CHILDREN = 1_000;
    private static final int ELEMENTS = 10_000;

    private final TextFormatter formatter = new TextFormatter();

    private Evaluation passing = canonical("Frodo").evaluate(defaults());
    private Evaluation failing = canonical("Sam").evaluate(defaults());
    private Evaluation secret = isLongName().masked().bind("Sam").evaluate(defaults());
    private Evaluation strings = Conditions.equalTo("Frodo Baggins").bind("Bilbo Baggins").evaluate(defaults());
    private Evaluation longList = Conditions.equalTo(List.of())
            .bind(IntStream.range(0, ELEMENTS).boxed().toList())
            .evaluate(defaults());
    private Evaluation manyChildren = Operators.or(Collections.nCopies(CHILDREN, Expressions.contradiction())).evaluate(defaults());
    private Evaluation deepest = nested(Expression.MAXIMUM_DEPTH).evaluate(defaults());

    private static Expression canonical(final String name) {
        return Operators.and(
                Conditions.<String>of("isNotNull", s -> true).bind(name),
                Conditions.<String>of("isNotBlank", s -> !s.isBlank()).bind(name),
                isLongName().bind(name)
        );
    }

    private static Condition<String> isLongName() {
        return Conditions.of("isLongerThan[3]", s -> s.length() > 3);
    }

    private static Expression nested(final int depth) {

        Expression nested = Expressions.contradiction();

        for (int i = 0; i < depth; i++) {
            nested = Operators.and(nested);
        }

        return nested;
    }

    @Benchmark
    public Report passing() {
        return formatter.format(passing, ReportConfiguration.defaults());
    }

    @Benchmark
    public Report failing() {
        return formatter.format(failing, ReportConfiguration.defaults());
    }

    @Benchmark
    public Report failingInColor() {
        return formatter.format(failing, ReportConfiguration.defaults().withText(text -> text.withColorOn()));
    }

    @Benchmark
    public Report secret() {
        return formatter.format(secret, ReportConfiguration.defaults());
    }

    @Benchmark
    public Report strings() {
        return formatter.format(strings, ReportConfiguration.defaults());
    }

    @Benchmark
    public Report longList() {
        return formatter.format(longList, ReportConfiguration.defaults());
    }

    @Benchmark
    public Report manyChildren() {
        return formatter.format(manyChildren, ReportConfiguration.defaults());
    }

    @Benchmark
    public Report deepest() {
        return formatter.format(deepest, ReportConfiguration.defaults());
    }
}
