package io.github.libzeal.zeal.logic.format;

import java.util.ArrayList;
import java.util.List;

import static java.util.Objects.requireNonNull;

final class TextLayout {

    private static final String ELLIPSIS = "...";
    private static final String CAPTION_SEPARATOR = ", ";
    private static final int MIN_TRACE_NAME_WIDTH = 10;

    private TextLayout() {
    }

    record Wrapped(List<String> lines, int hiddenCharacters) {

        Wrapped {
            lines = List.copyOf(lines);
        }

        boolean isTruncated() {
            return hiddenCharacters > 0;
        }
    }

    // Names and lines are cut at the end, so that the ellipsis always marks
    // where text was left out. Brackets are not closed, since a name is made
    // of values that may already be shortened, and closing its brackets could
    // make a shortened name look whole.
    static String fit(final String text, final int width) {

        final String escaped = ObjectFormatter.escape(text);

        if (escaped.length() <= width) {
            return escaped;
        }

        return cut(escaped, width - ELLIPSIS.length()) + ELLIPSIS;
    }

    // Values are cut after their last whole field, with open brackets closed
    static String fitValue(final String text, final int width) {
        return ObjectFormatter.shorten(ObjectFormatter.escape(text), width);
    }

    static Wrapped wrap(final String text, final int width, final int maxLines) {

        final String escaped = ObjectFormatter.escape(text);
        final List<String> lines = new ArrayList<>();
        int start = 0;

        while (start < escaped.length() && lines.size() < maxLines) {

            final int end = lineEnd(escaped, start, width);

            lines.add(escaped.substring(start, end));
            start = skipBreakingSpace(escaped, end);
        }

        if (lines.isEmpty()) {
            lines.add("");
        }

        int hidden = escaped.length() - start;

        if (hidden > 0) {

            // The last shown line ends with an ellipsis, which must also fit
            // within the width
            final String last = lines.getLast();
            final String shortened = cut(last, Math.min(last.length(), width - ELLIPSIS.length()));

            hidden += last.length() - shortened.length();
            lines.set(lines.size() - 1, shortened + ELLIPSIS);
        }

        return new Wrapped(lines, hidden);
    }

    // Breaks at the last space or semicolon that fits, so that words are not
    // split, falling back to breaking at the width
    private static int lineEnd(final String text, final int start, final int width) {

        final int limit = start + width;

        if (text.length() <= limit) {
            return text.length();
        }

        final int space = text.lastIndexOf(' ', limit);
        final int semicolon = text.lastIndexOf(';', limit - 1);
        final int end = Math.max(
                space > start ? space : -1,
                semicolon >= start ? semicolon + 1 : -1
        );

        return end > start ? end : start + cut(text.substring(start, limit), width).length();
    }

    private static int skipBreakingSpace(final String text, final int end) {
        return end < text.length() && text.charAt(end) == ' ' ? end + 1 : end;
    }

    // Avoids splitting a surrogate pair or an escape sequence (such as \n)
    private static String cut(final String text, final int end) {

        int safeEnd = end;

        if (safeEnd > 1 && (Character.isHighSurrogate(text.charAt(safeEnd - 1)) || text.charAt(safeEnd - 1) == '\\')) {
            safeEnd--;
        }

        return text.substring(0, safeEnd);
    }

    static String fitTrace(final List<String> names, final String separator, final int width, final int keptAtEachEnd) {

        final String joined = ObjectFormatter.escape(String.join(separator, names));

        if (joined.length() <= width) {
            return joined;
        }

        // The middle of the trace is left out, keeping the start (where the
        // evaluation began) and the end (the root cause)
        final List<String> start = names.size() > 2 * keptAtEachEnd ? names.subList(0, keptAtEachEnd) : names;
        final List<String> end = names.size() > 2 * keptAtEachEnd ?
                names.subList(names.size() - keptAtEachEnd, names.size()) :
                List.of();
        final String marker = end.isEmpty() ? "" : ELLIPSIS + " " + caption(count(names.size() - 2 * keptAtEachEnd));

        final List<String> kept = new ArrayList<>(start);

        if (!marker.isEmpty()) {
            kept.add(marker);
        }

        kept.addAll(end);

        final String elided = ObjectFormatter.escape(String.join(separator, kept));

        if (elided.length() <= width) {
            return elided;
        }

        // If the trace is still too long, the long names are shortened to
        // share the remaining width, rather than shortening the end of the
        // trace, which would cut off the root cause. Names shorter than an
        // equal share are kept whole, leaving more width for the others.
        final List<Integer> nameWidths = kept.stream()
                .filter(name -> !name.equals(marker))
                .map(name -> ObjectFormatter.escape(name).length())
                .toList();
        final int available = width - separator.length() * (kept.size() - 1) - marker.length();
        final int share = available / nameWidths.size();
        final int shortWidth = nameWidths.stream().filter(w -> w <= share).mapToInt(Integer::intValue).sum();
        final long longCount = nameWidths.stream().filter(w -> w > share).count();
        final int longWidth = Math.max(MIN_TRACE_NAME_WIDTH, (int) ((available - shortWidth) / Math.max(1, longCount)));
        final List<String> shortened = kept.stream()
                .map(name -> name.equals(marker) ? name : fit(name, longWidth))
                .toList();

        return fit(String.join(separator, shortened), width);
    }

    static String count(final int count) {
        return "+" + count;
    }

    static String count(final int count, final String singular, final String plural) {
        return count(count) + " " + (count == 1 ? singular : plural);
    }

    static String caption(final String... parts) {

        for (final String part : parts) {
            requireNonNull(part);
        }

        return "(" + String.join(CAPTION_SEPARATOR, parts) + ")";
    }
}
