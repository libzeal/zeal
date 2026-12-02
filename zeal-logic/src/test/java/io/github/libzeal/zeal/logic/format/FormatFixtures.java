package io.github.libzeal.zeal.logic.format;

import io.github.libzeal.zeal.logic.AndExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.evaluation.*;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

import static io.github.libzeal.zeal.logic.test.NamedExpressions.t;

final class FormatFixtures {

    private FormatFixtures() {
    }

    static Evaluation parent(final Duration elapsedTime, final DirectCause cause, final Evaluation... children) {
        return parentOf(
                elapsedTime, cause, Arrays.stream(children)
                        .map(Evaluated::new)
                        .toArray(SkippableEvaluation[]::new)
        );
    }

    static Evaluation parentOf(
            final Duration elapsedTime, final DirectCause cause,
            final SkippableEvaluation... children
    ) {

        final Rationale rationale = new SimpleRationale("someExpectedParent", "someActualParent", "someHintParent");
        final List<Expression> expressions = Arrays.stream(children)
                .map(child -> t(child.name()))
                .toList();

        return CompoundEvaluation.of(
                new AndExpression("parent", expressions), false, rationale, elapsedTime,
                cause, List.of(children)
        );
    }

    static Evaluation failingParentWithRootCauses(final int count) {

        final Rationale rationale = new SimpleRationale("expected", "actual");
        final List<Evaluation> children = IntStream.rangeClosed(1, count)
                .mapToObj(i -> (Evaluation) new TerminalEvaluation(false, "e" + i, rationale, Duration.ZERO))
                .toList();

        return parent(Duration.ZERO, DirectCause.of(children), children.toArray(Evaluation[]::new));
    }

    // Removes the elapsed times, which vary between runs
    static String withoutDurations(final String text) {
        return text.replaceAll(" \\(\\d[^)]*\\)", "");
    }
}
