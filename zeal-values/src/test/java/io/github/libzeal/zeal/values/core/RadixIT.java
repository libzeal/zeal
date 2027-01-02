package io.github.libzeal.zeal.values.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.spi.ToolProvider;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks that the same text is accepted as a literal by {@link Radix} and the
 * Java compiler, using every short text that starts with a zero.
 */
class RadixIT {

    // Includes valid and invalid digits of every radix. Letters that make a
    // floating-point number, such as 0f, are left out
    private static final List<String> CHARACTERS = List.of("0", "1", "7", "9", "a", "b", "x", "L", "_");
    private static final int MAXIMUM_LENGTH = 5;

    // Java defines these as decimal literals
    private static final Set<String> DECIMAL = Set.of("0", "0L");

    // Diagnostics are printed as keys, which are the same in every language
    private static final Pattern ERROR = Pattern.compile("Literals\\.java:(\\d+):\\d+: compiler\\.err\\.");

    @Test
    void givenEveryShortText_whenIsLiteral_thenSameAsCompiler(@TempDir final Path directory) throws IOException {

        final List<String> texts = Stream.iterate(List.of("0"), RadixIT::withNextCharacter)
                .limit(MAXIMUM_LENGTH)
                .flatMap(List::stream)
                .filter(text -> !DECIMAL.contains(text))
                .toList();

        final List<String> compiled = compiled(texts, directory);
        final List<String> accepted = texts.stream()
                .filter(RadixIT::isLiteral)
                .toList();

        assertTrue(compiled.size() > 100, () -> "Only " + compiled.size() + " literals compiled");
        assertEquals(compiled, accepted);
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static List<String> withNextCharacter(final List<String> texts) {
        return texts.stream()
                .flatMap(text -> CHARACTERS.stream().map(character -> text + character))
                .toList();
    }

    private static boolean isLiteral(final String text) {
        return Stream.of(Radix.values())
                .anyMatch(radix -> radix.isLiteral().bind(text).evaluate(defaults()).isTrue());
    }

    private static List<String> compiled(final List<String> texts, final Path directory) throws IOException {

        // Each text is on its own line, starting on the second one
        final String source = texts.stream()
                .map(text -> "{ Object o = " + text + "; }")
                .collect(Collectors.joining("\n", "class Literals {\n", "\n}\n"));
        final Path file = Files.writeString(directory.resolve("Literals.java"), source);
        final StringWriter output = new StringWriter();
        final PrintWriter writer = new PrintWriter(output);

        ToolProvider.findFirst("javac")
                .orElseThrow()
                .run(
                        writer, writer,
                        "-XDrawDiagnostics", "-proc:none", "-nowarn",
                        "-Xmaxerrs", String.valueOf(Integer.MAX_VALUE),
                        "-d", directory.toString(),
                        file.toString()
                );

        final Set<Integer> errors = ERROR.matcher(output.toString())
                .results()
                .map(error -> Integer.valueOf(error.group(1)))
                .collect(Collectors.toSet());

        return IntStream.range(0, texts.size())
                .filter(i -> !errors.contains(i + 2))
                .mapToObj(texts::get)
                .toList();
    }
}
