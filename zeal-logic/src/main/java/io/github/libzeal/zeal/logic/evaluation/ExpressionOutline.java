package io.github.libzeal.zeal.logic.evaluation;

import io.github.libzeal.zeal.logic.CompoundExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.SkippedCompound;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.SkippedTerminal;

import java.util.*;

import static java.util.Objects.requireNonNull;

/**
 * The names of a compound expression and all of its descendants, copied when
 * the outline is created. An outline does not refer to the expression, so it
 * does not change if the expression changes, and the subject of the expression
 * cannot be obtained from it.
 * <p>
 * The groups (the compound expressions) are stored as a list, rather than as a
 * tree. Each group stores the names of its children and refers to the groups
 * that it contains by their positions in the list. For example:
 * <pre>{@code
 * x = OR(A, B)
 * y = AND(x, C)
 * z = OR(y, y)
 * }</pre>
 * The outline of {@code z} has a position of 2 and the following groups, where
 * {@code ->} denotes the position of a group:
 * <pre>{@code
 * 0: OR[A, B]
 * 1: AND[->0, C]
 * 2: OR[->1, ->1]
 * }</pre>
 * The groups are copied depth first, so a group is always stored after the
 * groups that it contains:
 * <ol>
 *     <li>{@code z} and then {@code y} are entered. Both contain a group, so
 *     each one is looked up, but neither has been copied yet.</li>
 *     <li>{@code x} only contains terminal expressions, so it is copied without
 *     being looked up (position 0).</li>
 *     <li>{@code y} is completed (position 1).</li>
 *     <li>The second {@code y} is looked up and has already been copied, so its
 *     position is reused.</li>
 *     <li>{@code z} is completed (position 2).</li>
 * </ol>
 * In a tree, {@code y} and everything in it would be copied twice. If groups
 * are shared at every level, the size of a tree doubles at every level, while
 * the list only grows by one group.
 * <p>
 * A group that only contains terminal expressions is copied each time it is
 * used, since that is faster than looking it up. This cannot double at every
 * level, since the groups that contain it are only copied once.
 * <p>
 * Comparing and masking an outline are linear in the number of names.
 *
 * @param groups
 *         The groups of the outermost expression and all of its descendants.
 * @param position
 *         The position of the group that this outline describes.
 *
 * @author Justin Albano
 */
record ExpressionOutline(List<Group> groups, int position) {

    /**
     * Copies the names of a compound expression and all of its descendants.
     *
     * @param expression
     *         The expression to copy the names of.
     *
     * @return The outline of the supplied expression.
     *
     * @throws NullPointerException
     *         The supplied expression is {@code null}.
     */
    static ExpressionOutline of(final CompoundExpression expression) {

        final Copier copier = new Copier();
        final int position = copier.copyGroup(expression);

        return new ExpressionOutline(List.copyOf(copier.groups), position);
    }

    Description name() {
        return group().name();
    }

    /**
     * Creates a skipped evaluation for each child of the expression.
     *
     * @param directCause
     *         The direct cause that led to the children being skipped.
     *
     * @return The skipped children, in order.
     */
    List<Skipped> children(final SkipCause directCause) {

        final Group group = group();
        final List<Skipped> children = new ArrayList<>(group.names().size());

        for (int i = 0; i < group.names().size(); i++) {

            final int child = group.positionOf(i);

            children.add(
                    child == Group.TERMINAL ?
                            new SkippedTerminal(group.names().get(i), directCause) :
                            new SkippedCompound(new ExpressionOutline(groups, child), directCause)
            );
        }

        return Collections.unmodifiableList(children);
    }

    /**
     * Creates the same outline with the values in every name hidden (see
     * {@link Description#masked()}).
     *
     * @return The masked outline.
     */
    ExpressionOutline masked() {
        return new ExpressionOutline(groups.stream().map(Group::masked).toList(), position);
    }

    private Group group() {
        return groups.get(position);
    }

    /**
     * The names of a compound expression and its children.
     *
     * @param name
     *         The name of the compound expression.
     * @param names
     *         The names of the children of the compound expression, in order.
     * @param positions
     *         The position of the group of each child, in the same order as the
     *         names, or {@link #TERMINAL} for each child that is a terminal
     *         expression. Most groups only contain terminal expressions, so the
     *         list is empty if every child is terminal, to save memory.
     */
    record Group(
            Description name, List<Description> names, List<Integer> positions
    ) {

        /**
         * Denotes that a child is a terminal expression, so there is no group
         * for it.
         */
        static final int TERMINAL = -1;

        Group {
            requireNonNull(name);
        }

        private int positionOf(final int child) {
            return positions.isEmpty() ? TERMINAL : positions.get(child);
        }

        private Group masked() {

            final List<Description> maskedNames = names.stream()
                    .map(Description::masked)
                    .toList();

            return new Group(name.masked(), maskedNames, positions);
        }
    }

    private static final class Copier {

        // A group can be shared by many parents, so each one is only copied
        // once. Otherwise, the number of copies could double at every level.
        private final Map<CompoundExpression, Integer> positions = new IdentityHashMap<>();
        private final List<Group> groups = new ArrayList<>();

        private int copyGroup(final CompoundExpression group) {

            final List<Expression> children = group.children();

            // Finding a group requires its identity hash, which is slower to
            // generate than copying a few names, so only groups that contain
            // other groups are tracked. Terminal expressions are not tracked
            // either, since a value creates new ones each time its children
            // are obtained, so they would never be found.
            if (!containsGroup(children)) {
                return add(group, children, List.of());
            }

            final Integer existing = positions.get(group);

            if (existing != null) {
                return existing;
            }

            final int position = add(group, children, copyGroups(children));

            positions.put(group, position);

            return position;
        }

        private static boolean containsGroup(final List<Expression> expressions) {

            // An index is used because this is called for every skipped value,
            // where creating an iterator is a noticeable part of the memory
            // that is allocated
            for (int i = 0; i < expressions.size(); i++) {
                if (expressions.get(i) instanceof CompoundExpression) {
                    return true;
                }
            }

            return false;
        }

        private List<Integer> copyGroups(final List<Expression> expressions) {

            final Integer[] copied = new Integer[expressions.size()];

            for (int i = 0; i < copied.length; i++) {
                copied[i] = expressions.get(i) instanceof final CompoundExpression group ?
                        copyGroup(group) :
                        Group.TERMINAL;
            }

            return List.of(copied);
        }

        private int add(
                final CompoundExpression group,
                final List<Expression> children,
                final List<Integer> childPositions
        ) {

            final Description[] names = new Description[children.size()];

            for (int i = 0; i < names.length; i++) {
                names[i] = children.get(i).name();
            }

            groups.add(new Group(group.name(), List.of(names), childPositions));

            return groups.size() - 1;
        }
    }
}
