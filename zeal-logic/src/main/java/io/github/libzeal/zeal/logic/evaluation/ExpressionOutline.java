package io.github.libzeal.zeal.logic.evaluation;

import io.github.libzeal.zeal.logic.CompoundExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.TerminalExpression;
import io.github.libzeal.zeal.logic.describe.Description;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import static java.util.Objects.requireNonNull;

record ExpressionOutline(List<Node> nodes, int position) {

    static ExpressionOutline of(final Expression expression) {

        final Copier copier = new Copier();
        final int position = copier.copy(expression);

        return new ExpressionOutline(List.copyOf(copier.nodes), position);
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

        // An expression can be shared by many parents, so each one is only
        // copied once. Otherwise, the number of copies could double at every
        // level.
        private final Map<Expression, Integer> positions = new IdentityHashMap<>();
        private final List<Node> nodes = new ArrayList<>();

        private int copy(final Expression expression) {

            final Integer existing = positions.get(expression);

            if (existing != null) {
                return existing;
            }

            final List<Integer> children = switch (expression) {
                case final TerminalExpression ignored -> null;
                case final CompoundExpression compound -> copyAll(compound.children());
            };
            final int position = nodes.size();

            nodes.add(new Node(expression.name(), children));
            positions.put(expression, position);

            return position;
        }

        private List<Integer> copyAll(final List<Expression> expressions) {

            final List<Integer> copied = new ArrayList<>(expressions.size());

            for (final Expression expression : expressions) {
                copied.add(copy(expression));
            }

            return List.copyOf(copied);
        }
    }
}
