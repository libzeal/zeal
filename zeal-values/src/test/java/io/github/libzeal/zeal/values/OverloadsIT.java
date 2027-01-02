package io.github.libzeal.zeal.values;

import io.github.libzeal.zeal.logic.Expression;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.lang.module.ModuleDescriptor.Exports;
import java.lang.module.ModuleFinder;
import java.lang.module.ModuleReader;
import java.lang.module.ModuleReference;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.spi.ToolProvider;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Compiles a call of {@link Values#value(Object)} for every public class of the
 * JDK, so that adding an overload cannot make a call ambiguous, which would
 * force callers to cast.
 */
class OverloadsIT {

    // The fewest calls that are expected to compile, so that the test fails if
    // the classes are not found. The number of classes depends on the JDK
    private static final int MINIMUM_CALLS = 3_500;

    // Diagnostics are printed as keys, which are the same in every language
    private static final Pattern ERROR = Pattern.compile("Calls\\.java:(\\d+):\\d+: compiler\\.err\\.");

    @Test
    void givenEveryPublicClass_whenValue_thenNotAmbiguous(@TempDir final Path directory) throws IOException {

        final List<Call> calls = exportedClasses().flatMap(Call::of).toList();
        final Set<Integer> errors = compile(calls, directory);
        final Set<String> compiled = new TreeSet<>();
        final Set<String> ambiguous = new TreeSet<>();

        for (int i = 0; i < calls.size(); i++) {

            final boolean isTypeUsable = !errors.contains(Call.lineOfType(i));

            if (isTypeUsable) {
                (errors.contains(Call.lineOfValue(i)) ? ambiguous : compiled).add(calls.get(i).type());
            }
        }

        assertTrue(compiled.size() >= MINIMUM_CALLS, () -> "Only " + compiled.size() + " calls compiled");
        assertEquals(Set.of(), ambiguous);
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /**
     * A call with a type of argument. The type and the call are on separate
     * lines, so that a type that cannot be used, such as a class that is not
     * public, is not mistaken for a failed call.
     */
    private record Call(String type) {

        private static final int FIRST_LINE = 2;
        private static final int LINES = 2;

        /**
         * Creates the calls of a class, which are with and without type
         * arguments if the class is generic.
         */
        private static Stream<Call> of(final String className) {

            final String type = className.replace('$', '.');
            final int parameters = typeParametersOf(className);

            return parameters == 0 ?
                    Stream.of(new Call(type)) :
                    Stream.of(
                            new Call(type),
                            new Call(type + "<" + String.join(", ", Collections.nCopies(parameters, "?")) + ">")
                    );
        }

        private static int typeParametersOf(final String className) {
            try {
                return Class.forName(className, false, ClassLoader.getSystemClassLoader()).getTypeParameters().length;
            }
            catch (final ClassNotFoundException | LinkageError e) {
                // The module of the class is not used by this test, so the class
                // is only called without type arguments
                return 0;
            }
        }

        private static int lineOfType(final int index) {
            return FIRST_LINE + index * LINES;
        }

        private static int lineOfValue(final int index) {
            return lineOfType(index) + 1;
        }

        private String source(final int index) {
            return "static void call" + index + "(" + type + " x) {\n" + "io.github.libzeal.zeal.values.Values.value(x); }\n";
        }
    }

    private static Stream<String> exportedClasses() {
        return ModuleFinder.ofSystem()
                .findAll()
                .stream()
                .filter(module -> module.descriptor().name().startsWith("java."))
                .flatMap(module -> exportedClasses(module).stream())
                .sorted();
    }

    private static List<String> exportedClasses(final ModuleReference module) {

        final Set<String> packages = module.descriptor()
                .exports()
                .stream()
                .filter(exported -> !exported.isQualified())
                .map(Exports::source)
                .collect(Collectors.toSet());

        try (ModuleReader reader = module.open(); Stream<String> files = reader.list()) {
            return files.filter(file -> file.matches("[^-]+/[^-]+\\.class"))
                    .filter(file -> !file.matches(".*\\$\\d.*"))
                    .map(file -> file.substring(0, file.lastIndexOf('.')).replace('/', '.'))
                    .filter(name -> packages.contains(name.substring(0, name.lastIndexOf('.'))))
                    .toList();
        }
        catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Compiles the calls.
     *
     * @return The lines that have errors.
     */
    private static Set<Integer> compile(final List<Call> calls, final Path directory) throws IOException {

        final StringBuilder source = new StringBuilder("class Calls {\n");

        for (int i = 0; i < calls.size(); i++) {
            source.append(calls.get(i).source(i));
        }

        final Path file = Files.writeString(directory.resolve("Calls.java"), source.append("}\n"));
        final StringWriter output = new StringWriter();
        final PrintWriter writer = new PrintWriter(output);

        ToolProvider.findFirst("javac")
                .orElseThrow()
                .run(
                        writer, writer,
                        "-XDrawDiagnostics", "-proc:none", "-nowarn",
                        "-Xmaxerrs", String.valueOf(Integer.MAX_VALUE),
                        "-cp", classPath(),
                        "-d", directory.toString(),
                        file.toString()
                );

        return ERROR.matcher(output.toString())
                .results()
                .map(error -> Integer.valueOf(error.group(1)))
                .collect(Collectors.toSet());
    }

    private static String classPath() {
        return Stream.of(Values.class, Expression.class, Nullable.class)
                .map(type -> type.getProtectionDomain().getCodeSource().getLocation())
                .map(location -> Path.of(URI.create(location.toString())).toString())
                .collect(Collectors.joining(File.pathSeparator));
    }
}
