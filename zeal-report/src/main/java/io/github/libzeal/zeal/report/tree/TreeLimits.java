package io.github.libzeal.zeal.report.tree;

public record TreeLimits(
        int maximumRootCauses,
        int maximumChildren,
        int maximumEntries,
        int maximumDepth,
        int maximumExpandedDepth
) {
}
