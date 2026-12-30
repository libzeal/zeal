package io.github.libzeal.zeal.report.formatter.json;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.report.FailedAssertion;
import io.github.libzeal.zeal.report.formatter.FormatConfiguration;
import io.github.libzeal.zeal.report.formatter.Formatter;
import io.github.libzeal.zeal.report.Report;
import io.github.libzeal.zeal.report.describe.Outcome;
import io.github.libzeal.zeal.report.tree.TreeLimits;
import org.jspecify.annotations.Nullable;

import java.util.function.UnaryOperator;

import static io.github.libzeal.zeal.report.tree.Limits.requireAtLeast;
import static java.util.Objects.requireNonNull;

// TODO - Updated documentation: Conditions and arguments
/**
 * A formatter that creates JSON, such as for a log that is read by another
 * program. Each report is a single line. For example, this is the report of a
 * failed assertion, shown here on several lines:
 * <pre>{@code
 * {
 *   "version": 1,
 *   "message": "The Fellowship is too small",
 *   "outcome": "failed",
 *   "causes": [
 *     {
 *       "path": ["Integer value: 3", "isGreaterThan[9]"],
 *       "condition": "isGreaterThan",
 *       "arguments": [{"kind": "value", "text": "9", "type": "java.lang.Integer"}],
 *       "outcome": "failed",
 *       "expected": {"kind": "phrase", "text": "> 9"},
 *       "actual": {"kind": "value", "text": "3", "type": "java.lang.Integer"}
 *     }
 *   ],
 *   "evaluation": {
 *     "name": "Integer value: 3",
 *     "outcome": "failed",
 *     "durationNanos": 5200,
 *     "expected": {"kind": "phrase", "text": "all pass"},
 *     "actual": {"kind": "phrase", "text": "1 passed, 1 failed, 1 skipped"},
 *     "children": [
 *       ...
 *       {
 *         "name": "isLessThan[20]",
 *         "condition": "isLessThan",
 *         "arguments": [{"kind": "value", "text": "20", "type": "java.lang.Integer"}],
 *         "outcome": "skipped",
 *         "decidedBy": ["isGreaterThan[9]"]
 *       }
 *     ]
 *   }
 * }
 * }</pre>
 * <strong>Report</strong>: The version changes only if a change to the format
 * could break a program that reads it, so a program should ignore the names
 * that it does not know. The message is only included if it was supplied to the
 * assertion. The causes are the root causes, or the evaluations that decided a
 * passing result, along with the names of the evaluations that lead to them. A
 * cause of a failure can have passed, such as when more evaluations passed than
 * expected.
 * <p>
 * <strong>Evaluations</strong>: The evaluation contains every evaluation,
 * unless there are too many of them (see {@link #withTree(UnaryOperator)}).
 * Each one has a name and an outcome, which is {@code passed}, {@code failed},
 * or {@code skipped}. A hint and a duration are only included if there is one.
 * A skipped evaluation has the names of the evaluations that decided the result
 * without it, rather than an expected and actual value. The evaluations below
 * it were skipped for the same reason, so they do not repeat the names. Each
 * cause is marked with {@code "cause": true}.
 * <p>
 * <strong>Conditions</strong>: An evaluation or cause that checked a condition
 * also has the name of the {@code condition} and its {@code arguments}, which
 * are written like expected and actual values. A program can use these to group
 * evaluations by condition, whatever they were compared to. Anything else, such
 * as a value or an AND of two expressions, only has a name.
 * <p>
 * <strong>Values</strong>: Each expected and actual value has a {@code kind}
 * and a {@code text}, which is the value as it is shown in a text report. The
 * other names depend on the kind:
 * <table>
 *     <caption>The kinds of values</caption>
 *     <tr>
 *         <th>Kind</th>
 *         <th>Describes</th>
 *         <th>Other names</th>
 *     </tr>
 *     <tr>
 *         <td>{@code value}</td>
 *         <td>A value, such as a string or number</td>
 *         <td>{@code type}</td>
 *     </tr>
 *     <tr>
 *         <td>{@code list}</td>
 *         <td>A collection or array</td>
 *         <td>{@code type}, {@code elements}</td>
 *     </tr>
 *     <tr>
 *         <td>{@code map}</td>
 *         <td>A map</td>
 *         <td>{@code type}, {@code entries}, which each have a
 *         {@code key} and {@code value}</td>
 *     </tr>
 *     <tr>
 *         <td>{@code not}</td>
 *         <td>A negated value</td>
 *         <td>{@code value}</td>
 *     </tr>
 *     <tr>
 *         <td>{@code phrase}</td>
 *         <td>A description, such as {@code all pass}</td>
 *         <td>None</td>
 *     </tr>
 *     <tr>
 *         <td>{@code secret}</td>
 *         <td>A secret</td>
 *         <td>None</td>
 *     </tr>
 *     <tr>
 *         <td>{@code null}</td>
 *         <td>{@code null}</td>
 *         <td>None</td>
 *     </tr>
 * </table>
 * Strings that were compared are written like any other value, without marking
 * their differences.
 * <p>
 * <strong>Omitted</strong>: Anything that is too large to include as a whole has
 * the number of parts that are missing, such as
 * {@code "omitted": {"children": 1234}}. The parts are the {@code causes} of a
 * report; the {@code children} and {@code decidedBy} names of an evaluation; the
 * {@code levels} between an evaluation and its parent; and the
 * {@code characters}, {@code elements}, or {@code entries} of a value.
 * <p>
 * <strong>Logs</strong>: The message of an exception is usually logged together
 * with its stack trace, which is not JSON, so a failure listener is a better
 * place to log these reports. Some programs also limit the length of a line or
 * how deeply JSON is nested, where each level of the tree adds two levels of
 * nesting. For these programs, reduce the maximum depth or the maximum number
 * of evaluations (see {@link TreeConfiguration}).
 * <p>
 * Color is ignored.
 * <p>
 * This formatter is immutable. Each {@code with} method returns a changed
 * copy, so ignoring its result has no effect.
 *
 * @author Justin Albano
 */
public final class JsonFormatter implements Formatter {

    private static final int VERSION = 1;

    private final CausesConfiguration causes;
    private final TreeConfiguration tree;

    /**
     * Creates a formatter that uses the default limits.
     */
    public JsonFormatter() {
        this(CausesConfiguration.DEFAULTS, TreeConfiguration.DEFAULTS);
    }

    private JsonFormatter(final CausesConfiguration causes, final TreeConfiguration tree) {
        this.causes = requireNonNull(causes);
        this.tree = requireNonNull(tree);
    }

    /**
     * Obtains the settings for the causes.
     *
     * @return The settings for the causes.
     */
    public CausesConfiguration causes() {
        return causes;
    }

    /**
     * Creates a copy of this formatter with changed settings for the causes.
     * For example:
     * <pre>{@code
     * new JsonFormatter().withCauses(c -> c.withMaximum(10));
     * }</pre>
     *
     * @param change
     *         Creates the new settings from the current ones.
     *
     * @return The changed copy.
     *
     * @throws NullPointerException
     *         The supplied function or its result is {@code null}.
     */
    public JsonFormatter withCauses(final UnaryOperator<CausesConfiguration> change) {
        return new JsonFormatter(change.apply(causes), tree);
    }

    /**
     * Obtains the settings for the tree of evaluations.
     *
     * @return The settings for the tree of evaluations.
     */
    public TreeConfiguration tree() {
        return tree;
    }

    /**
     * Creates a copy of this formatter with changed settings for the tree of
     * evaluations. For example:
     * <pre>{@code
     * new JsonFormatter().withTree(t -> t.withMaximumEvaluations(200));
     * }</pre>
     *
     * @param change
     *         Creates the new settings from the current ones.
     *
     * @return The changed copy.
     *
     * @throws NullPointerException
     *         The supplied function or its result is {@code null}.
     */
    public JsonFormatter withTree(final UnaryOperator<TreeConfiguration> change) {
        return new JsonFormatter(causes, change.apply(tree));
    }

    @Override
    public Report format(final Evaluation evaluation, final FormatConfiguration configuration) {

        requireNonNull(evaluation);
        requireNonNull(configuration);

        return createReport(evaluation, null);
    }

    @Override
    public Report formatFailure(final FailedAssertion failure, final FormatConfiguration configuration) {

        requireNonNull(failure);
        requireNonNull(configuration);

        return createReport(failure.evaluation(), failure.message().orElse(null));
    }

    private Report createReport(final Evaluation evaluation, final @Nullable String message) {

        final JsonWriter json = new JsonWriter();
        final TreeLimits limits = new TreeLimits(
                causes.maximum,
                tree.maximumChildren,
                tree.maximumEvaluations,
                tree.maximumDepth,
                tree.maximumExpandedDepth
        );

        json.beginObject().name("version").value(VERSION);

        if (message != null) {
            json.name("message").value(message);
        }

        json.name("outcome").value(Outcome.of(evaluation).text());

        JsonCauses.write(json, evaluation.cause().traces(), causes.maximum);
        JsonTree.write(json, evaluation, limits);

        json.endObject();

        return new Report(json.toString());
    }

    /**
     * The settings for the causes in a JSON report.
     *
     * @author Justin Albano
     */
    public static final class CausesConfiguration {

        private static final CausesConfiguration DEFAULTS = new CausesConfiguration(100);

        private final int maximum;

        private CausesConfiguration(final int maximum) {
            this.maximum = requireAtLeast(1, maximum, "maximum number of causes");
        }

        /**
         * Obtains the maximum number of causes, both in the list of causes and
         * in the tree of evaluations. The causes left out of the list are
         * counted, such as {@code "omitted": {"causes": 5}}.
         *
         * @return The maximum number of causes.
         */
        public int maximum() {
            return maximum;
        }

        /**
         * Creates a copy of these settings with the supplied maximum number of
         * causes, which is 100 by default.
         *
         * @param maximum
         *         The maximum number of causes.
         *
         * @return The changed copy.
         *
         * @throws IllegalArgumentException
         *         The supplied maximum is less than 1.
         */
        public CausesConfiguration withMaximum(final int maximum) {
            return new CausesConfiguration(maximum);
        }
    }

    /**
     * The settings for the tree of evaluations in a JSON report, which decide
     * the evaluations that are included. The causes and the path to them are
     * always included, up to the maximum number of causes (see
     * {@link CausesConfiguration#maximum()}).
     *
     * @author Justin Albano
     */
    public static final class TreeConfiguration {

        private static final TreeConfiguration DEFAULTS = new TreeConfiguration(
                1_000,
                Integer.MAX_VALUE,
                25,
                Integer.MAX_VALUE
        );

        private final int maximumEvaluations;
        private final int maximumChildren;
        private final int maximumDepth;
        private final int maximumExpandedDepth;

        private TreeConfiguration(
                final int maximumEvaluations,
                final int maximumChildren,
                final int maximumDepth,
                final int maximumExpandedDepth
        ) {
            this.maximumEvaluations = requireAtLeast(0, maximumEvaluations, "maximum number of evaluations");
            this.maximumChildren = requireAtLeast(0, maximumChildren, "maximum number of children");
            this.maximumDepth = requireAtLeast(0, maximumDepth, "maximum depth");
            this.maximumExpandedDepth = requireAtLeast(0, maximumExpandedDepth, "maximum expanded depth");
        }

        /**
         * Obtains the maximum number of evaluations, after which only the
         * causes and the path to them are included.
         *
         * @return The maximum number of evaluations.
         */
        public int maximumEvaluations() {
            return maximumEvaluations;
        }

        /**
         * Creates a copy of these settings with the supplied maximum number of
         * evaluations, which is 1,000 by default.
         *
         * @param maximumEvaluations
         *         The maximum number of evaluations.
         *
         * @return The changed copy.
         *
         * @throws IllegalArgumentException
         *         The supplied maximum is negative.
         */
        public TreeConfiguration withMaximumEvaluations(final int maximumEvaluations) {
            return new TreeConfiguration(maximumEvaluations, maximumChildren, maximumDepth, maximumExpandedDepth);
        }

        /**
         * Obtains the maximum number of children of each evaluation, not
         * including the causes and the path to them.
         *
         * @return The maximum number of children of each evaluation.
         */
        public int maximumChildren() {
            return maximumChildren;
        }

        /**
         * Creates a copy of these settings with the supplied maximum number of
         * children of each evaluation. It is unlimited by default.
         *
         * @param maximumChildren
         *         The maximum number of children of each evaluation.
         *
         * @return The changed copy.
         *
         * @throws IllegalArgumentException
         *         The supplied maximum is negative.
         */
        public TreeConfiguration withMaximumChildren(final int maximumChildren) {
            return new TreeConfiguration(maximumEvaluations, maximumChildren, maximumDepth, maximumExpandedDepth);
        }

        /**
         * Obtains the maximum depth of the tree. The middle of a path to a
         * cause that goes deeper is left out.
         *
         * @return The maximum depth of the tree.
         */
        public int maximumDepth() {
            return maximumDepth;
        }

        /**
         * Creates a copy of these settings with the supplied maximum depth,
         * which is 25 by default, so that a report can be read by programs that
         * limit how deeply JSON is nested.
         *
         * @param maximumDepth
         *         The maximum depth of the tree.
         *
         * @return The changed copy.
         *
         * @throws IllegalArgumentException
         *         The supplied depth is negative.
         */
        public TreeConfiguration withMaximumDepth(final int maximumDepth) {
            return new TreeConfiguration(maximumEvaluations, maximumChildren, maximumDepth, maximumExpandedDepth);
        }

        /**
         * Obtains the depth below which only the causes and the path to them
         * are expanded. The children of the other evaluations below it are only
         * counted.
         *
         * @return The maximum depth at which other evaluations are expanded.
         */
        public int maximumExpandedDepth() {
            return maximumExpandedDepth;
        }

        /**
         * Creates a copy of these settings with the supplied maximum depth at
         * which evaluations are expanded, other than the causes and the path to
         * them. By default, it is not limited.
         *
         * @param maximumExpandedDepth
         *         The maximum depth at which other evaluations are expanded.
         *
         * @return The changed copy.
         *
         * @throws IllegalArgumentException
         *         The supplied depth is negative.
         */
        public TreeConfiguration withMaximumExpandedDepth(final int maximumExpandedDepth) {
            return new TreeConfiguration(maximumEvaluations, maximumChildren, maximumDepth, maximumExpandedDepth);
        }
    }
}
