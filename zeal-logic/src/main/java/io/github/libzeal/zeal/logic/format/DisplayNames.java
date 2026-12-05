package io.github.libzeal.zeal.logic.format;

import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;

import java.util.*;

import static java.util.Objects.requireNonNull;

/**
 * A utility class that captures the display name of a set of evaluations.
 * <p>
 * Note: Display names are keyed by identity, rather than by
 * {@link Object#equals(Object)}. Each occurrence of a repeated expression
 * (e.g., OR(e, e)) is evaluated separately, so each occurrence has its own
 * evaluation and its own key, even though the evaluations may be equal to one
 * another (according to {@link Object#equals(Object)}.
 */
final class DisplayNames {

    private final Map<Evaluation, String> names;

    private DisplayNames(final Map<Evaluation, String> names) {
        this.names = names;
    }

    /**
     * Obtains the display name of every evaluation in the supplied tree. The
     * root keeps its own name, while the children of each compound evaluation
     * are numbered among their siblings (see {@link #numbered(List)}).
     * <p>
     * The display names are keyed by identity, rather than by
     * {@link Object#equals(Object)}. Each occurrence of a repeated expression
     * (e.g., OR(e, e)) is evaluated separately, so each occurrence has its own
     * evaluation and its own key, even though the evaluations may be equal to
     * one another (according to {@link Object#equals(Object)}.
     *
     * @param root
     *         The root of the evaluation tree.
     *
     * @return The display name of every evaluation in the tree, keyed by
     * identity.
     */
    static DisplayNames of(final Evaluation root) {

        final Map<Evaluation, String> names = new IdentityHashMap<>();

        names.put(root, root.name());
        addChildren(root, names);

        return new DisplayNames(names);
    }

    private static void addChildren(final Evaluation evaluation, final Map<Evaluation, String> names) {

        if (evaluation instanceof final CompoundEvaluation compound) {

            final List<SkippableEvaluation> children = compound.children();
            final List<String> childNames = ofChildren(compound);

            for (int i = 0; i < children.size(); i++) {
                if (children.get(i) instanceof Evaluated(Evaluation child)) {
                    names.put(child, childNames.get(i));
                    addChildren(child, names);
                }
            }
        }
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
    static List<String> ofChildren(final CompoundEvaluation compound) {

        requireNonNull(compound, "Cannot find the display names of the children of a null compound evalation.");

        final List<String> names = compound.children()
                .stream()
                .map(SkippableEvaluation::name)
                .toList();

        return numbered(names);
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
    static List<String> numbered(final List<String> names) {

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

    String nameOf(final Evaluation evaluation) {

        final String name = names.get(evaluation);

        if (name == null) {
            throw new IllegalArgumentException("Evaluation '" + evaluation.name() + "' is not in the evaluation tree");
        }

        return name;
    }
}
