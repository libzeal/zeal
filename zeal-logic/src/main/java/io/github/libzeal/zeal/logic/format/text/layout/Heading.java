package io.github.libzeal.zeal.logic.format.text.layout;

import org.jspecify.annotations.Nullable;

import static java.util.Objects.requireNonNull;

/**
 * A title on a single line, with an optional {@link Rule} above and below it.
 * For example:
 * <pre>{@code
 * Heading.of("The Red Book of Westmarch")
 *         .ruleAbove(Rule.full("="))
 *         .ruleBelow(Rule.matching("-"))
 *         .render(30);
 * }</pre>
 * This creates:
 * <pre>{@code
 * ==============================
 * The Red Book of Westmarch
 * -------------------------
 * }</pre>
 *
 * @author Justin Albano
 */
public final class Heading implements Block {

    private final Line title;
    private @Nullable Rule ruleAbove = null;
    private @Nullable Rule ruleBelow = null;

    private Heading(final Line title) {
        this.title = title;
    }

    // TODO - Updated documentation: The theme adds the punctuation
    /**
     * Creates a heading with the supplied title, without any rules.
     *
     * @param title
     *         The title (e.g., "Evaluation"), which has the role
     *         {@link Role#HEADING}. A theme can add punctuation to it, such as
     *         a colon. The title is shortened if it is too wide.
     *
     * @return The heading.
     *
     * @throws NullPointerException
     *         The supplied title is {@code null}.
     */
    public static Heading of(final String title) {
        return new Heading(Line.of(Run.text(title).as(Role.HEADING)));
    }

    /**
     * Sets the rule above the title.
     *
     * @param rule
     *         The rule.
     *
     * @return This heading (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied rule is {@code null}.
     */
    public Heading ruleAbove(final Rule rule) {

        this.ruleAbove = requireNonNull(rule);

        return this;
    }

    /**
     * Sets the rule below the title.
     *
     * @param rule
     *         The rule.
     *
     * @return This heading (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied rule is {@code null}.
     */
    public Heading ruleBelow(final Rule rule) {

        this.ruleBelow = requireNonNull(rule);

        return this;
    }

    @Override
    public Lines render(final int width) {

        final Lines rendered = title.render(width);

        return render(ruleAbove, rendered.width(), width)
                .above(rendered)
                .above(render(ruleBelow, rendered.width(), width));
    }

    @Override
    public Heading mark(final Symbols symbols) {

        final Heading marked = new Heading(title.mark(symbols));

        marked.ruleAbove = ruleAbove;
        marked.ruleBelow = ruleBelow;

        return marked;
    }

    private static Lines render(
            final @Nullable Rule rule,
            final int titleWidth,
            final int width
    ) {

        if (rule == null) {
            return Lines.empty();
        }

        final int available = Block.width(width);
        final String text = Escaper.escape(rule.render(titleWidth, available));

        // The title may be wider than a very narrow width, in which case the
        // rule may be just as wide
        final int maximum = Math.max(titleWidth, available);

        return Lines.of(Escaped.trusted(text.length() <= maximum ? text : TextBreaks.cut(text, maximum)));
    }
}
