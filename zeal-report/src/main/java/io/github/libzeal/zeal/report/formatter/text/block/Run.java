package io.github.libzeal.zeal.report.formatter.text.block;

import io.github.libzeal.zeal.report.formatter.text.block.SingleRun.FixedRun;
import io.github.libzeal.zeal.report.formatter.text.block.SingleRun.FlowingRun;
import io.github.libzeal.zeal.report.formatter.text.block.SingleRun.WholeRun;
import io.github.libzeal.zeal.report.formatter.text.theme.Colors;
import io.github.libzeal.zeal.report.formatter.text.theme.Role;
import io.github.libzeal.zeal.report.formatter.text.theme.Symbols;
import io.github.libzeal.zeal.report.notation.Notation;

import java.util.List;
import java.util.Set;

/**
 * A piece of the text of a {@link Paragraph}, along with how the paragraph
 * wraps it and how much of the value it stands for. A paragraph is made by
 * joining runs:
 * <pre>{@code
 * Paragraph.of(
 *         Run.opening("\""),
 *         Run.exact("Frodo "),
 *         Run.whole("Baggins").as(Role.ADDED),
 *         Run.exact(" of the Shire"),
 *         Run.closing("\"")
 * );
 * }</pre>
 * A line breaks only at a space (or after a semicolon) in a run made by
 * {@link #text(String)}, {@link #exact(String)}, or {@link #separator(String)}.
 * Runs with no such space between them are kept on one line if they fit, and
 * broken only if they are wider than a line.
 * <p>
 * A decoration, such as a quote or a marker, is kept with the text that it
 * belongs to: the text after it, if it is made by {@link #opening(String)}, or
 * the text before it, if it is made by {@link #closing(String)}. A line
 * therefore never breaks between a semicolon and a closing decoration.
 * <p>
 * If a paragraph cannot show all of its runs, a caption counts what is hidden,
 * such as {@code (+240 characters)}. Each run adds to that count as follows:
 * <ul>
 *     <li>Text counts each of its characters that is hidden.</li>
 *     <li>An item of a list counts as one if it is hidden completely, and as
 *     nothing if any of it is shown.</li>
 *     <li>A decoration or a separator never counts.</li>
 *     <li>An ellipsis counts what it stands for: always, if it is made by
 *     {@link #omitted(long)}, or only if the ellipsis itself is hidden, if it
 *     is made by {@link #elided(long)}.</li>
 * </ul>
 * <p>
 * A run can have {@link Role roles}, which say what its text is for. They only
 * affect how the text looks (see {@link Symbols} and {@link Colors}).
 *
 * @author Justin Albano
 */
public sealed interface Run permits SingleRun, GroupRun {

    /**
     * Obtains the text of this run, before it is escaped.
     *
     * @return The text of this run.
     */
    String text();

    /**
     * Obtains how many units of the value this run stands for: the number of
     * characters for text, one for an item, zero for a decoration or a
     * separator, and the number of characters or items left out for an
     * ellipsis. A caption counts these units if the run is hidden (see
     * {@link Paragraph.Builder#counting(String, String)}).
     *
     * @return The count of this run.
     */
    long count();

    /**
     * Obtains the roles of this run, in the order that they are declared.
     *
     * @return The roles, or an empty set if it has none.
     */
    Set<Role> roles();

    /**
     * Creates a copy of this run with the supplied roles, which replace any
     * that it already has.
     *
     * @param roles
     *         The roles.
     *
     * @return The copy.
     *
     * @throws NullPointerException
     *         Any of the supplied roles are {@code null}.
     */
    Run as(Role... roles);

    /**
     * Creates a run that holds other runs, which have the supplied roles
     * together. Any symbols are added once around the whole group, rather than
     * around each run. For example:
     * <pre>{@code
     * Run.group(
     *         List.of(Run.whole("Baggins"), Run.elided(12)),
     *         Role.ADDED
     * );
     * }</pre>
     * If additions are enclosed in <code>&#123;+</code> and
     * <code>+&#125;</code>, this results in
     * <code>&#123;+Baggins...+&#125;</code>.
     *
     * @param runs
     *         The runs. If there are none, only the symbols are shown.
     * @param roles
     *         The roles, which each run has in addition to its own.
     *
     * @return The run.
     *
     * @throws NullPointerException
     *         The supplied list, or any of the runs or roles, is {@code null}.
     */
    static Run group(final List<Run> runs, final Role... roles) {
        return new GroupRun(runs, Roles.of(roles));
    }

    /**
     * Creates a run of ordinary text, such as a message or a name. Lines break
     * at its spaces, and the spaces at a break are dropped, as in prose.
     * Invisible characters, such as line breaks, are escaped. The run counts
     * its characters. For example:
     * <pre>{@code
     * Paragraph.of(
     *         Run.text("Not all those who wander are lost")
     * ).render(Space.of(20));
     * }</pre>
     * result in:
     * <pre>{@code
     * Not all those who
     * wander are lost
     * }</pre>
     *
     * @param text
     *         The text.
     *
     * @return The run.
     *
     * @throws NullPointerException
     *         The supplied text is {@code null}.
     */
    static Run text(final String text) {
        return new FlowingRun(text, false, text.length(), false, Roles.of());
    }

    /**
     * Creates a run of ordinary text, as {@link #text(String)} does, but cuts
     * the text at the end if it is wider than a line of the paragraph. The
     * width is that of the text once it is escaped, including the ellipsis that
     * marks the cut. The characters that are cut are not counted by the
     * paragraph, since the ellipsis stands for them. For example:
     * <pre>{@code
     * Paragraph.of(
     *         Run.shortened("Samwise Gamgee"),
     *         Run.text(" and "),
     *         Run.shortened("Frodo")
     * ).render(Space.of(10));
     * }</pre>
     * results in:
     * <pre>{@code
     * Samwise...
     * and Frodo
     * }</pre>
     *
     * @param text
     *         The text.
     *
     * @return The run.
     *
     * @throws NullPointerException
     *         The supplied text is {@code null}.
     */
    static Run shortened(final String text) {
        return new FlowingRun(text, false, text.length(), true, Roles.of());
    }

    /**
     * Creates a run of text in which every space matters, such as a string that
     * is compared exactly. Lines break at its spaces, but the spaces at a break
     * start the next line rather than being dropped. The run counts its
     * characters. For example:
     * <pre>{@code
     * Paragraph.of(
     *         Run.exact("Not all those who  wander")
     * ).render(Space.of(20));
     * }</pre>
     * results in:
     * <pre>{@code
     * Not all those who
     *   wander
     * }</pre>
     *
     * @param text
     *         The text.
     *
     * @return The run.
     *
     * @throws NullPointerException
     *         The supplied text is {@code null}.
     */
    static Run exact(final String text) {
        return new FlowingRun(text, true, text.length(), false, Roles.of());
    }

    /**
     * Creates a run that is kept whole (should not be broken if possible), such
     * as a change in a diff. It is moved to the next line rather than broken,
     * and breaks only if it is wider than a line, at its spaces, which then
     * start the next line. The run counts its characters. For example:
     * <pre>{@code
     * Paragraph.of(
     *         Run.text("Bilbo met "),
     *         Run.whole("Gollum under the")
     * ).render(Space.of(20));
     * }</pre>
     * results in:
     * <pre>{@code
     * Bilbo met
     * Gollum under the
     * }</pre>
     *
     * @param text
     *         The text.
     *
     * @return The run.
     *
     * @throws NullPointerException
     *         The supplied text is {@code null}.
     */
    static Run whole(final String text) {
        return new WholeRun(text, true, text.length(), Roles.of());
    }

    /**
     * Creates an item of a list, which is kept whole (see
     * {@link #whole(String)}) and counts as one, so that a paragraph counting
     * items (see {@link Paragraph.Builder#counting(String)}) counts the items
     * it cannot show. If an item is wider than a line, it breaks at its spaces,
     * which are dropped. For example:
     * <pre>{@code
     * Paragraph.builder()
     *         .add(Run.opening("["))
     *         .addAll(
     *                 List.of("Frodo", "Sam", "Merry", "Pippin"),
     *                 Run::item,
     *                 Run.separator(", ")
     *         )
     *         .closing(Run.closing("]"))
     *         .counting("more")
     *         .build()
     *         .maximumLines(1)
     *         .render(Space.of(12));
     * }</pre>
     * results is:
     * <pre>{@code
     * [Frodo, ...]
     * (+3 more)
     * }</pre>
     *
     * @param text
     *         The text of the item.
     *
     * @return The run.
     *
     * @throws NullPointerException
     *         The supplied text is {@code null}.
     */
    static Run item(final String text) {
        return new WholeRun(text, false, 1, Roles.of());
    }

    /**
     * Creates a separator between the items of a list, such as {@code ", "}.
     * Lines break at its spaces, which are dropped, and it counts nothing. If a
     * paragraph is cut short at a separator, the separator is shown whole,
     * followed by the ellipsis, as in {@code [Frodo, ...]}. For example:
     * <pre>{@code
     * Paragraph.of(
     *         Run.item("Frodo"),
     *         Run.separator(", "),
     *         Run.item("Sam")
     * ).render(Space.of(20));
     * }</pre>
     * results in:
     * <pre>{@code
     * Frodo, Sam
     * }</pre>
     *
     * @param text
     *         The text of the separator.
     *
     * @return The run.
     *
     * @throws NullPointerException
     *         The supplied text is {@code null}.
     */
    static Run separator(final String text) {
        return new FlowingRun(text, false, 0, false, Roles.of());
    }

    /**
     * Creates a decoration that comes before the text it belongs to, such as an
     * opening quote or the marker before a change. It is kept with the text
     * after it, so it does not end a line unless not even the start of that
     * text fits after it. It is shown exactly as given, never escaped or
     * broken, and it counts nothing. For example:
     * <pre>{@code
     * Paragraph.of(
     *         Run.opening("{+"),
     *         Run.whole("Samwise"),
     *         Run.closing("+}")
     * ).render(Space.of(20));
     * }</pre>
     * results in:
     * <pre>{@code
     * {+Samwise+}
     * }</pre>
     *
     * @param text
     *         The text of the decoration, which must be shown as it is, so it
     *         must not hold a character that is escaped (see
     *         {@link Run#text(String)}).
     *
     * @return The run.
     *
     * @throws NullPointerException
     *         The supplied text is {@code null}.
     * @throws IllegalArgumentException
     *         The supplied text holds a character that is escaped.
     */
    static Run opening(final String text) {
        return new FixedRun(text, 0, false, true, Roles.of());
    }

    /**
     * Creates a decoration that comes after the text it belongs to, such as a
     * closing quote or the marker after a change. It is kept with the text
     * before it, so it does not start a line unless it does not fit with even
     * the end of that text. It is shown exactly as given, never escaped or
     * broken, and it counts nothing. For example:
     * <pre>{@code
     * Paragraph.of(
     *         Run.opening("{+"),
     *         Run.whole("Samwise"),
     *         Run.closing("+}")
     * ).render(Space.of(20));
     * }</pre>
     * results in:
     * <pre>{@code
     * {+Samwise+}
     * }</pre>
     *
     * @param text
     *         The text of the decoration, which must be shown as it is, so it
     *         must not hold a character that is escaped (see
     *         {@link Run#text(String)}).
     *
     * @return The run.
     *
     * @throws NullPointerException
     *         The supplied text is {@code null}.
     * @throws IllegalArgumentException
     *         The supplied text holds a character that is escaped.
     */
    static Run closing(final String text) {
        return new FixedRun(text, 0, false, false, Roles.of());
    }

    /**
     * Creates an ellipsis that stands for what was left out of the value before
     * it was formatted, such as the characters of a long string that were not
     * captured, or the items of a long list. The paragraph always counts what
     * the ellipsis stands for, even if the ellipsis is shown. For example:
     * <pre>{@code
     * Paragraph.of(
     *         Run.text("Not all those who"),
     *         Run.omitted(240)
     * ).render(Space.of(40));
     * }</pre>
     * results in:
     * <pre>{@code
     * Not all those who...
     * (+240 characters)
     * }</pre>
     *
     * @param count
     *         The number of characters (or other units, such as items) that the
     *         ellipsis stands for.
     *
     * @return The run.
     *
     * @throws IllegalArgumentException
     *         The supplied count is negative.
     */
    static Run omitted(final long count) {
        return new FixedRun(Notation.ellipsis(), count, true, false, Roles.of());
    }

    /**
     * Creates an ellipsis that stands for part of the value that is shown in
     * short, such as unchanged text far from a change in a diff. The paragraph
     * counts what the ellipsis stands for only if the ellipsis itself is not
     * shown. For example:
     * <pre>{@code
     * Paragraph.of(
     *         Run.elided(240),
     *         Run.exact("the old that is strong")
     * ).render(Space.of(40));
     * }</pre>
     * results in:
     * <pre>{@code
     * ...the old that is strong
     * }</pre>
     *
     * @param count
     *         The number of characters that the ellipsis stands for.
     *
     * @return The run.
     *
     * @throws IllegalArgumentException
     *         The supplied count is negative.
     */
    static Run elided(final long count) {
        return new FixedRun(Notation.ellipsis(), count, false, false, Roles.of());
    }

    /**
     * Creates a caption counting what was left out, without a label, such as
     * {@code (+6)}.
     *
     * @param count
     *         The number of items left out.
     *
     * @return The run, which has the role {@link Role#CAPTION}.
     */
    static Run caption(final long count) {
        return caption(Notation.count(count));
    }

    /**
     * Creates a caption counting what was left out, with the supplied label,
     * such as {@code (+40 more)}.
     *
     * @param count
     *         The number of items left out.
     * @param label
     *         The label that follows the count.
     *
     * @return The run, which has the role {@link Role#CAPTION}.
     */
    static Run caption(final long count, final String label) {
        return caption(Notation.count(count, label));
    }

    /**
     * Creates a caption counting what was left out, with a singular or plural
     * label depending on the count, such as {@code (+1 character)} or
     * {@code (+240 characters)}.
     *
     * @param count
     *         The number of items left out.
     * @param singular
     *         The label used when the count is one.
     * @param plural
     *         The label used for any other count.
     *
     * @return The run, which has the role {@link Role#CAPTION}.
     */
    static Run caption(final long count, final String singular, final String plural) {
        return caption(count, count == 1 ? singular : plural);
    }

    private static Run caption(final String text) {
        return new WholeRun(text, true, text.length(), Roles.of(Role.CAPTION));
    }
}
