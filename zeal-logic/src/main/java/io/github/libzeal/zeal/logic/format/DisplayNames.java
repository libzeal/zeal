package io.github.libzeal.zeal.logic.format;

import io.github.libzeal.zeal.logic.CompoundExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static java.util.Objects.requireNonNull;

/**
 * A utility class containing the rules for naming evaluations and expressions
 * when they are displayed. A name is the evaluation's or expression's own name,
 * numbered among its siblings when another sibling has the same name (e.g.,
 * anyOf #1, isNull, anyOf #2). The root of a tree is never numbered.
 * <p>
 * Names depend only on position, so they are computed only for the parents and
 * traces that are displayed, rather than for the entire tree.
 */
public final class DisplayNames {

    private DisplayNames() {
    }

    /**
     * A convenience method that converts the children of the supplied compound
     * evaluation into their corresponding display names.
     *
     * @param compound
     *         The compound evaluation whose children's display names are
     *         desired.
     *
     * @return A list of display names corresponding (in order) to the children
     * of the supplied compound expression.
     *
     * @throws NullPointerException
     *         The supplied compound expression is {@code null}.
     */
    public static List<String> ofChildren(final CompoundEvaluation compound) {

        requireNonNull(compound, "Cannot find the display names of the children of a null compound evalation.");

        final List<String> names = compound.children()
                .stream()
                .map(SkippableEvaluation::name)
                .toList();

        return numbered(names);
    }

    /**
     * Converts the children of the supplied compound expression into their
     * corresponding display names. This is used for expressions that were
     * skipped, and therefore have no evaluations of their own.
     *
     * @param compound
     *         The compound expression whose children's display names are
     *         desired.
     *
     * @return A list of display names corresponding (in order) to the children
     * of the supplied compound expression.
     */
    public static List<String> ofChildren(final CompoundExpression compound) {
        return numbered(compound.children().stream().map(Expression::name).toList());
    }

    /**
     * Obtains the display names of the evaluations in the supplied trace. The
     * first evaluation in the trace keeps its own name, while each later
     * evaluation is named among the children of the evaluation before it (see
     * {@link #ofChildren(CompoundEvaluation)}). For example, the trace of
     * AND(a, a), where the second a is the root cause, is named [AND, a #2].
     *
     * @param trace
     *         The trace whose evaluations' display names are desired.
     *
     * @return A list of display names corresponding (in order) to the
     * evaluations in the supplied trace.
     *
     * @throws IllegalArgumentException
     *         An evaluation in the trace is not one of the evaluated children
     *         of the evaluation before it.
     */
    public static List<String> ofTrace(final Cause.Trace trace) {

        final List<Evaluation> evaluations = trace.evaluations();
        final List<String> names = new ArrayList<>(evaluations.size());

        names.add(evaluations.getFirst().name());

        for (int i = 1; i < evaluations.size(); i++) {

            final Evaluation parent = evaluations.get(i - 1);
            final Evaluation child = evaluations.get(i);

            if (!(parent instanceof final CompoundEvaluation compound)) {
                // Each evaluation after the first in a trace is a delegated
                // direct cause of the evaluation before it, which a compound
                // evaluation requires to be one of its evaluated children
                throw notAChild(parent, child);
            }

            // The child is found by identity, rather than by equals(), since
            // separate siblings may be equal to one another
            final List<SkippableEvaluation> children = compound.children();
            final int index = IntStream.range(0, children.size())
                    .filter(j -> children.get(j) instanceof Evaluated(
                            Evaluation evaluation
                    ) && evaluation == child)
                    .findFirst()
                    .orElseThrow(() -> notAChild(parent, child));

            final String childName = ofChildren(compound).get(index);

            names.add(childName);
        }

        return names;
    }

    private static IllegalArgumentException notAChild(final Evaluation parent, final Evaluation child) {
        return new IllegalArgumentException("Evaluation '" + child.name() +
                "' in the trace is not a child of '" + parent.name() + "'");
    }

    /**
     * Creates display names for each of the supplied names, appending numeric
     * identifiers for repeated sibling names. For example, the names [anyOf,
     * isNull, anyOf] are displayed as [anyOf #1, isNull, anyOf #2].
     * <p>
     * Numbers are assigned by position, rather than stored per expression (such
     * as a map from each expression to its display name). The same expression
     * can appear more than once among siblings (e.g., OR(e, e)), and storing
     * numbers per expression would give each occurrence the same number. For
     * example, the map would look like {@code [e => "e #1"]}, which would cause
     * the display names to be {@code ["e #1", "e #1"]} rather than
     * {@code ["e #1", "e #2"]}.
     *
     * @param names
     *         The names of the siblings, in order.
     *
     * @return The display names of the siblings, in the same order as the
     * supplied names.
     */
    private static List<String> numbered(final List<String> names) {

        final Map<String, Integer> totals = new HashMap<>();
        final Map<String, Integer> seen = new HashMap<>();

        for (final String name : names) {
            totals.merge(name, 1, Integer::sum);
        }

        final List<String> displayNames = new ArrayList<>();

        for (final String name : names) {

            if (totals.getOrDefault(name, 0) > 1) {

                final Integer seenSoFar = seen.merge(name, 1, Integer::sum);

                displayNames.add(name + " #" + seenSoFar);
            }
            else {
                displayNames.add(name);
            }
        }

        return displayNames;
    }
}
