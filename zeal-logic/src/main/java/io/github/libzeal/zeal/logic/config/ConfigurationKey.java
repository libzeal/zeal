package io.github.libzeal.zeal.logic.config;

public enum ConfigurationKey {

    EVALUATION_TIMING(
            "zeal.evaluation.timing",
            "ZEAL_EVALUATION_TIMING"
    ),
    TEXT_MAXIMUM_LINE_WIDTH(
            "zeal.text.maximum-line-width",
            "ZEAL_TEXT_MAXIMUM_LINE_WIDTH"
    ),
    TEXT_ROOT_CAUSES_MAXIMUM_LISTED(
            "zeal.text.root-causes.maximum-listed",
            "ZEAL_TEXT_ROOT_CAUSES_MAXIMUM_LISTED"
    ),
    TEXT_ROOT_CAUSES_MAXIMUM_VALUE_WIDTH(
            "zeal.text.root-causes.maximum-value-width",
            "ZEAL_TEXT_ROOT_CAUSES_MAXIMUM_VALUE_WIDTH"
    ),
    TEXT_ROOT_CAUSES_MAXIMUM_VALUE_LINES(
            "zeal.text.root-causes.maximum-value-lines",
            "ZEAL_TEXT_ROOT_CAUSES_MAXIMUM_VALUE_LINES"
    ),
    TEXT_ROOT_CAUSES_MAXIMUM_TRACE_NAMES(
            "zeal.text.root-causes.maximum-trace-names",
            "ZEAL_TEXT_ROOT_CAUSES_MAXIMUM_TRACE_NAMES"
    ),
    TEXT_ROOT_CAUSES_TRACE_NAMES_PER_END(
            "zeal.text.root-causes.trace-names-per-end",
            "ZEAL_TEXT_ROOT_CAUSES_TRACE_NAMES_PER_END"
    ),
    TEXT_TREE_MAXIMUM_CHILDREN(
            "zeal.text.tree.maximum-children",
            "ZEAL_TEXT_TREE_MAXIMUM_CHILDREN"
    ),
    TEXT_TREE_MAXIMUM_LINES(
            "zeal.text.tree.maximum-lines",
            "ZEAL_TEXT_TREE_MAXIMUM_LINES"
    ),
    TEXT_TREE_MAXIMUM_DEPTH(
            "zeal.text.tree.maximum-depth",
            "ZEAL_TEXT_TREE_MAXIMUM_DEPTH"
    ),
    TEXT_TREE_MAXIMUM_EXPANDED_DEPTH(
            "zeal.text.tree.maximum-expanded-depth",
            "ZEAL_TEXT_TREE_MAXIMUM_EXPANDED_DEPTH"
    );

    private final String property;
    private final String variable;

    ConfigurationKey(final String property, final String variable) {
        this.property = property;
        this.variable = variable;
    }

    public String property() {
        return property;
    }

    public String variable() {
        return variable;
    }
}
