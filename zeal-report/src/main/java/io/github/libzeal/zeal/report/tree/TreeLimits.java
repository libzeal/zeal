package io.github.libzeal.zeal.report.tree;

/**
 * The limits that decide which evaluations of a tree are shown (see
 * {@link TreePlanner}). They are shared by every kind of report, which each
 * obtain them from their own settings.
 *
 * @param maximumRootCauses
 *         The maximum number of root causes, which are shown along with the
 *         path to them.
 * @param maximumChildren
 *         The maximum number of children of each parent, not including root
 *         causes and the path to them.
 * @param maximumEntries
 *         The maximum number of entries, after which only root causes and the
 *         path to them are shown.
 * @param maximumDepth
 *         The maximum depth. The middle of a path to a root cause that goes
 *         deeper is left out.
 * @param maximumExpandedDepth
 *         The depth below which only root causes and the path to them are
 *         expanded.
 *
 * @author Justin Albano
 */
public record TreeLimits(
        int maximumRootCauses,
        int maximumChildren,
        int maximumEntries,
        int maximumDepth,
        int maximumExpandedDepth
) {
}
