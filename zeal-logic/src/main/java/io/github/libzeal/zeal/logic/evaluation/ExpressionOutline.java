package io.github.libzeal.zeal.logic.evaluation;

import io.github.libzeal.zeal.logic.CompoundExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.TerminalExpression;
import io.github.libzeal.zeal.logic.describe.Description;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import static java.util.Objects.requireNonNull;

record ExpressionOutline(List<Node> nodes, int position) {

    static ExpressionOutline of(final Expression expression) {

        final Copier copier = new Copier();
        final int position = copier.copy(expression);

        return new ExpressionOutline(Collections.unmodifiableList(copier.nodes), position);
    }

    Description name() {
        return node().name();
    }

    boolean isCompound() {
        return node().children() != null;
    }

    List<ExpressionOutline> children() {

        final List<Integer> children = node().children();

        return children == null ?
                List.of() :
                children.stream()
                        .map(child -> new ExpressionOutline(nodes, child))
                        .toList();
    }

    ExpressionOutline masked() {
        return new ExpressionOutline(
                nodes.stream()
                        .map(node -> new Node(node.name().masked(), node.children()))
                        .toList(),
                position
        );
    }

    private Node node() {
        return nodes.get(position);
    }

    record Node(Description name, @Nullable List<Integer> children) {

        Node {
            requireNonNull(name);
        }
    }

    private static final class Copier {

        // A group can be shared by many parents, so each one is only copied
        // once. Otherwise, the number of copies could double at every level.
        private final Map<CompoundExpression, Integer> groups = new IdentityHashMap<>();
        private final List<Node> nodes = new ArrayList<>();

        private int copy(final Expression expression) {
            return switch (expression) {
                case final TerminalExpression terminal -> add(terminal, null);
                case final CompoundExpression compound -> copyCompound(compound);
            };
        }

        private int copyCompound(final CompoundExpression compound) {

            final List<Expression> children = compound.children();

            // Finding a shared group is slower than copying a few names, so
            // only groups that contain other groups are tracked, which are the
            // only ones that can double at every level
            if (!containsCompound(children)) {
                return add(compound, copyAll(children));
            }

            final Integer existing = groups.get(compound);

            if (existing != null) {
                return existing;
            }

            final int position = add(compound, copyAll(children));

            groups.put(compound, position);

            return position;
        }

        private static boolean containsCompound(final List<Expression> expressions) {

            for (final Expression expression : expressions) {
                if (expression instanceof CompoundExpression) {
                    return true;
                }
            }

            return false;
        }

        private List<Integer> copyAll(final List<Expression> expressions) {

            final List<Integer> positions = new ArrayList<>(expressions.size());

            for (final Expression expression : expressions) {
                positions.add(copy(expression));
            }

            return Collections.unmodifiableList(positions);
        }

        private int add(final Expression expression, final @Nullable List<Integer> children) {

            nodes.add(new Node(expression.name(), children));

            return nodes.size() - 1;
        }
    }
}
