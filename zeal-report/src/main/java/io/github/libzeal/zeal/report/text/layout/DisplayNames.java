package io.github.libzeal.zeal.report.text.layout;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.SkippedCompound;

import java.util.*;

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
    public static List<Description> ofChildren(final CompoundEvaluation compound) {

        requireNonNull(compound, "Cannot find the display names of the children of a null compound evalation.");

        return numbered(compound.children());
    }

    /**
     * Converts the children of the supplied skipped evaluation into their
     * corresponding display names.
     *
     * @param skipped
     *         The skipped evaluation whose children's display names are
     *         desired.
     *
     * @return A list of display names corresponding (in order) to the children
     * of the supplied skipped evaluation.
     */
    public static List<Description> ofChildren(final SkippedCompound skipped) {
        return numbered(skipped.children());
    }

    private static List<Description> numbered(final List<? extends SkippableEvaluation> siblings) {
        final List<Description> names = new ArrayList<>(siblings.size());

        for (final SkippableEvaluation sibling : siblings) {
            names.add(sibling.name());
        }

        return numberedNames(names);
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
    public static List<Description> ofTrace(final Cause.Trace trace) {

        final List<Evaluation> evaluations = trace.evaluations();
        final List<Description> names = new ArrayList<>(evaluations.size());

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

            names.add(numberedName(children, indexOf(children, child, parent)));
        }

        return names;
    }

    private static int indexOf(
            final List<SkippableEvaluation> children,
            final Evaluation child,
            final Evaluation parent
    ) {

        for (int i = 0; i < children.size(); i++) {
            if (children.get(i) instanceof Evaluated(
                    final Evaluation evaluation
            ) && evaluation == child) {
                return i;
            }
        }

        throw notAChild(parent, child);
    }

    /**
     * Obtains the display name of a single sibling, numbered as
     * {@code numberedNames} numbers the names of all siblings, without
     * numbering the others.
     *
     * @param siblings
     *         The siblings.
     * @param index
     *         The index of the sibling.
     *
     * @return The display name of the sibling.
     */
    private static Description numberedName(final List<SkippableEvaluation> siblings, final int index) {

        final Description name = siblings.get(index).name();
        final String text = DescriptionText.of(name);
        int total = 0;
        int number = 0;

        for (int i = 0; i < siblings.size(); i++) {
            if (DescriptionText.of(siblings.get(i).name()).equals(text)) {

                total++;

                if (i <= index) {
                    number++;
                }
            }
        }

        return total > 1 ? numbered(name, number) : name;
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
    private static List<Description> numberedNames(final List<Description> names) {

        // Names are compared by their text, since names that look the same must
        // be numbered, even if they are made up of different parts
        final List<String> texts = names.stream()
                .map(DescriptionText::of)
                .toList();

        // Most siblings have distinct names, which are used as they are
        if (areDistinct(texts)) {
            return names;
        }

        final Map<String, Integer> totals = new HashMap<>();
        final Map<String, Integer> seen = new HashMap<>();

        for (final String text : texts) {
            totals.merge(text, 1, Integer::sum);
        }

        final List<Description> displayNames = new ArrayList<>(names.size());

        for (int i = 0; i < names.size(); i++) {

            final String text = texts.get(i);

            if (totals.getOrDefault(text, 0) > 1) {
                displayNames.add(numbered(names.get(i), seen.merge(text, 1, Integer::sum)));
            }
            else {
                displayNames.add(names.get(i));
            }
        }

        return displayNames;
    }

    /**
     * Adds a number to the supplied name, such as {@code anyOf #2}.
     *
     * @param name
     *         The name.
     * @param number
     *         The number.
     *
     * @return The numbered name.
     */
    private static Description numbered(final Description name, final int number) {
        return new Phrase(List.of())
                .append(name)
                .literal(" #" + number);
    }

    private static boolean areDistinct(final List<String> names) {

        // Comparing every pair is faster than hashing for a few names
        if (names.size() <= 16) {
            for (int i = 1; i < names.size(); i++) {
                for (int j = 0; j < i; j++) {
                    if (names.get(i).equals(names.get(j))) {
                        return false;
                    }
                }
            }

            return true;
        }

        return new HashSet<>(names).size() == names.size();
    }
}
