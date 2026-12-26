package io.github.libzeal.zeal.logic.describe;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

import java.util.concurrent.TimeUnit;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Fork(1)
@Warmup(iterations = 3, time = 500, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 5, time = 500, timeUnit = TimeUnit.MILLISECONDS)
public class StringDiffBenchmark {

    // Each replaced character counts as two edits (a deletion and an insertion)
    private static final int REPLACED = CaptureLimits.Diff.MAX_EDITS / 2;
    private static final int SPACING = CaptureLimits.MAX_LENGTH / REPLACED;

    private String name = "Frodo Baggins";
    private String otherName = "Bilbo Baggins";
    private String edited = replaceEvery(SPACING, "0123456789".repeat(CaptureLimits.MAX_LENGTH / 10));
    private String unedited = "0123456789".repeat(CaptureLimits.MAX_LENGTH / 10);

    // Repeated characters match at many positions, so finding the differences
    // takes the most comparisons
    private String repeated = "ab".repeat(CaptureLimits.Diff.MAX_COMPARISONS / CaptureLimits.Diff.MAX_EDITS * 5);
    private String editedRepeated = replaceEvery(repeated.length() / REPLACED, repeated);

    private static String replaceEvery(final int spacing, final String text) {

        final StringBuilder replaced = new StringBuilder(text);

        for (int i = 0; i < text.length(); i += spacing) {
            replaced.setCharAt(i, '-');
        }

        return replaced.toString();
    }

    @Benchmark
    public Object names() {
        return StringDiffer.diff(name, otherName, CharacterMatcher.EXACT);
    }

    @Benchmark
    public Object mostEdits() {
        return StringDiffer.diff(unedited, edited, CharacterMatcher.EXACT);
    }

    @Benchmark
    public Object mostComparisons() {
        return StringDiffer.diff(repeated, editedRepeated, CharacterMatcher.EXACT);
    }
}
