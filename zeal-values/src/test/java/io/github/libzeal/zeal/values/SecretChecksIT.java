package io.github.libzeal.zeal.values;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.logic.evaluation.SecretEvaluationException;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.SkippedCompound;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.Conditions;
import io.github.libzeal.zeal.report.formatter.FormatConfiguration;
import io.github.libzeal.zeal.report.formatter.text.TextFormatter;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.lang.reflect.Array;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Runs every check of every value, which are found by reflection, on a secret.
 * A check with a new type of parameter fails this test until arguments are
 * added for it, so that no check can be left out.
 */
class SecretChecksIT {

    private static final String LABEL = "is safe";
    private static final Description SECRET = new Description.Secret();
    private static final Description NULL = new Description.Null();

    private enum Door { MELLON, FRIEND }

    // -------------------------------------------------------------------------
    // Subjects and arguments
    // -------------------------------------------------------------------------

    /**
     * Two secrets of the type accepted by an overload of
     * {@link Values#value(Object)}, and the text that must not be shown.
     */
    private record Secrets(Class<?> type, Object first, Object second, List<String> hidden) {

        private static Secrets of(final Class<?> type, final Object first, final Object second, final String... hidden) {
            return new Secrets(type, first, second, List.of(hidden));
        }

        @Override
        public String toString() {
            return type.getSimpleName();
        }
    }

    private static Stream<Secrets> secrets() {

        final Object object = new Object() {
            @Override
            public String toString() {
                return "mellon";
            }
        };

        return Stream.of(
                Secrets.of(Object.class, object, new StringBuilder("friend"), "mellon", "friend"),
                Secrets.of(Enum.class, Door.MELLON, Door.FRIEND, "MELLON", "FRIEND"),
                Secrets.of(String.class, "mellon", "friend", "mellon", "friend", "73641"),
                Secrets.of(Long.class, 73641L, -52907L, "73641", "52907"),
                Secrets.of(Integer.class, 73641, -52907, "73641", "52907"),
                Secrets.of(Double.class, 73641.5, -52907.5, "73641", "52907"),
                Secrets.of(Float.class, 73641.5F, -52907.5F, "73641", "52907"),
                Secrets.of(Boolean.class, true, false),
                Secrets.of(Byte.class, (byte) 113, (byte) -97, "113", "97"),
                Secrets.of(Short.class, (short) 27183, (short) -14142, "27183", "14142"),
                Secrets.of(Character.class, '\u03A9', '\u0416', "\u03A9", "\u0416"),
                Secrets.of(Object[].class, new String[]{"mellon"}, new String[]{"friend"}, "mellon", "friend"),
                Secrets.of(boolean[].class, new boolean[]{true}, new boolean[]{false}),
                Secrets.of(char[].class, new char[]{'\u03A9'}, new char[]{'\u0416'}, "\u03A9", "\u0416"),
                Secrets.of(byte[].class, new byte[]{113}, new byte[]{-97}, "113", "97"),
                Secrets.of(short[].class, new short[]{27183}, new short[]{-14142}, "27183", "14142"),
                Secrets.of(int[].class, new int[]{73641}, new int[]{-52907}, "73641", "52907"),
                Secrets.of(long[].class, new long[]{73641}, new long[]{-52907}, "73641", "52907"),
                Secrets.of(float[].class, new float[]{73641.5F}, new float[]{-52907.5F}, "73641", "52907"),
                Secrets.of(double[].class, new double[]{73641.5}, new double[]{-52907.5}, "73641", "52907"),
                Secrets.of(Iterator.class, List.of("mellon").iterator(), List.of("friend").iterator(), "mellon", "friend"),
                Secrets.of(Iterable.class, List.of("mellon"), List.of("friend"), "mellon", "friend"),
                Secrets.of(Collection.class, List.of("mellon"), List.of("friend"), "mellon", "friend"),
                Secrets.of(List.class, List.of("mellon"), List.of("friend"), "mellon", "friend"),
                Secrets.of(Set.class, Set.of("mellon"), Set.of("friend"), "mellon", "friend"),
                Secrets.of(Map.class, Map.of("mellon", "friend"), Map.of("friend", "mellon"), "mellon", "friend")
        );
    }

    /**
     * Obtains the arguments that are used for a parameter, which include the
     * secrets themselves.
     */
    private static List<Object> argumentsOf(final Class<?> type, final Secrets secrets) {

        if (type.isPrimitive()) {
            return numbersOf(type, secrets);
        }
        else if (type.isArray()) {
            return arraysOf(type.getComponentType(), secrets);
        }

        final List<Object> arguments = new ArrayList<>();

        if (type == Object.class || type == Enum.class) {
            arguments.addAll(partsOf(secrets.first()));
            arguments.addAll(partsOf(secrets.second()));
        }
        else if (type == Comparable.class) {
            arguments.addAll(List.of(secrets.first(), secrets.second()));
        }
        else if (type == String.class || type == CharSequence.class) {
            arguments.addAll(List.of("mellon", "friend", "MELLON", "[mellon", ".*"));
        }
        else if (Number.class.isAssignableFrom(type)) {
            arguments.addAll(numbersOf(secrets.type(), secrets));
        }
        else if (type == Character.class) {
            arguments.addAll(List.of('\u03A9', '\u0416', 'm'));
        }
        else if (type == Pattern.class) {
            arguments.addAll(List.of(Pattern.compile("mellon"), Pattern.compile("fr"), Pattern.compile(".*")));
        }
        else if (type == Class.class) {
            arguments.addAll(List.of(secrets.first().getClass(), Thread.class, Object.class));
        }
        else if (type == Collection.class || type == List.class) {
            arguments.addAll(List.of(partsOf(secrets.first()), partsOf(secrets.second()), List.of()));
        }
        else if (type == Map.class) {
            arguments.addAll(List.of(Map.of("mellon", "friend"), Map.of("friend", "mellon"), Map.of()));
        }
        else if (type == Condition.class) {
            arguments.addAll(conditions());
        }
        else if (type == Predicate.class) {
            return List.of(
                    (Predicate<Object>) o -> true,
                    (Predicate<Object>) o -> false,
                    (Predicate<Object>) o -> {
                        throw new IllegalStateException(textOf(o), new IllegalStateException(textOf(o)));
                    }
            );
        }
        else if (type == BiPredicate.class) {
            return List.of(
                    (BiPredicate<Object, Object>) (a, b) -> true,
                    (BiPredicate<Object, Object>) (a, b) -> false,
                    (BiPredicate<Object, Object>) (a, b) -> {
                        throw new AssertionError(textOf(a) + textOf(b));
                    }
            );
        }
        else if (type == Comparator.class) {
            arguments.add((Comparator<Object>) (a, b) -> 0);
            arguments.add((Comparator<Object>) (a, b) -> 1);
            arguments.add((Comparator<Object>) (a, b) -> {
                throw new ClassCastException(textOf(a) + textOf(b));
            });
        }
        else {
            fail("Add arguments of type " + type + " to this test, so that every check is tested on a secret");
        }

        arguments.add(null);

        return arguments;
    }

    private static List<Condition<Object>> conditions() {

        final Condition<Object> passes = Conditions.of(ConditionName.of("passes", "mellon"), o -> true);
        final Condition<Object> fails = Conditions.of(ConditionName.of("fails", "mellon"), o -> false);

        return List.of(
                passes,
                fails,
                Conditions.<Object>equalTo("mellon"),
                Conditions.<Object>oneOf("mellon", "friend"),
                Conditions.allOf(passes, fails, passes),
                Conditions.anyOf(fails, Conditions.allOf(passes, passes), fails),
                Conditions.noneOf(fails, fails),
                Conditions.allOf(fails, passes, Conditions.noneOf(passes)),
                subject -> {
                    throw new IllegalStateException(textOf(subject));
                }
        );
    }

    private static List<Object> numbersOf(final Class<?> type, final Secrets secrets) {

        final List<Object> numbers = new ArrayList<>();

        for (final double number : new double[]{73641, -52907, 73641.5, 27183, 113, 0, 1, -1, 6}) {
            numbers.add(number(type, number));
        }

        if (type == int.class) {
            numbers.add(secrets.first().hashCode());
        }

        return numbers;
    }

    private static Object number(final Class<?> type, final double number) {
        return switch (type.getSimpleName()) {
            case "int", "Integer" -> (int) number;
            case "long", "Long" -> (long) number;
            case "double", "Double" -> number;
            case "float", "Float" -> (float) number;
            case "short", "Short" -> (short) number;
            case "byte", "Byte" -> (byte) number;
            default -> fail("Add arguments of type " + type + " to this test, so that every check is tested on a secret");
        };
    }

    private static List<Object> arraysOf(final Class<?> component, final Secrets secrets) {

        final List<Object> arrays = new ArrayList<>();
        final List<List<?>> sources = component == Map.Entry.class ?
                List.of(List.of(Map.entry("mellon", "friend")), List.of(Map.entry("friend", "mellon")), List.of()) :
                List.of(partsOf(secrets.first()), partsOf(secrets.second()), List.of());

        for (final List<?> source : sources) {

            final Object array = Array.newInstance(component, source.size());

            for (int i = 0; i < source.size(); i++) {
                Array.set(array, i, source.get(i));
            }

            arrays.add(array);
        }

        return arrays;
    }

    /**
     * Obtains the elements, keys, and values of a secret, or the secret itself
     * if it has none.
     */
    private static List<Object> partsOf(final Object secret) {
        return switch (secret) {
            case Collection<?> c -> List.copyOf(c);
            case Map<?, ?> m -> Stream.concat(m.keySet().stream(), m.values().stream()).map(Object.class::cast).toList();
            case Iterator<?> ignored -> List.of("mellon");
            case String s -> List.of(s, s.charAt(0));
            case Object a when a.getClass().isArray() -> {

                final List<Object> parts = new ArrayList<>();

                for (int i = 0; i < Array.getLength(a); i++) {
                    parts.add(Array.get(a, i));
                }

                yield parts;
            }
            default -> List.of(secret);
        };
    }

    private static String textOf(final Object secret) {
        return partsOf(secret).toString();
    }

    // -------------------------------------------------------------------------
    // Checks
    // -------------------------------------------------------------------------

    private static BaseValue<?, ?> secret(final Secrets secrets, final Object subject) {
        try {

            final BaseValue<?, ?> value =
                    (BaseValue<?, ?>) Values.class.getMethod("value", secrets.type()).invoke(null, subject);

            value.markSecret();

            return value;
        }
        catch (final ReflectiveOperationException e) {
            return fail(e);
        }
    }

    private static List<Method> checksOf(final BaseValue<?, ?> value) {
        return Stream.of(value.getClass().getMethods())
                .filter(method -> BaseValue.class.isAssignableFrom(method.getReturnType()))
                .filter(method -> !method.isBridge() && !Modifier.isStatic(method.getModifiers()))
                .toList();
    }

    private static List<List<Object>> argumentsOf(final Method check, final Secrets secrets) {

        List<List<Object>> combinations = List.of(List.of());

        for (int i = 0; i < check.getParameterCount(); i++) {

            final boolean isLabel = check.getName().matches("satisfies|doesNotSatisfy") && check.getParameterTypes()[i] == String.class;
            final List<Object> arguments = isLabel ? List.of(LABEL) : argumentsOf(check.getParameterTypes()[i], secrets);
            final List<List<Object>> longer = new ArrayList<>();

            for (final List<Object> combination : combinations) {
                for (final Object argument : arguments) {

                    final List<Object> added = new ArrayList<>(combination);

                    added.add(argument);
                    longer.add(added);
                }
            }

            combinations = longer;
        }

        return combinations;
    }

    @Test
    void whenSecrets_thenEveryOverloadOfValueIncluded() {
        assertEquals(
                Stream.of(Values.class.getMethods())
                        .filter(method -> method.getName().equals("value"))
                        .map(method -> method.getParameterTypes()[0].getName())
                        .sorted()
                        .toList(),
                secrets().map(secrets -> secrets.type().getName()).sorted().toList()
        );
    }

    @ParameterizedTest
    @MethodSource("secrets")
    void givenSecret_whenCheck_thenNothingRevealed(final Secrets secrets) throws Exception {

        for (final Method check : checksOf(secret(secrets, null))) {

            // The same check with the same results must have the same report,
            // whatever the secret is
            final Map<String, String> reports = new HashMap<>();
            int completed = 0;

            check.setAccessible(true);

            for (final List<Object> arguments : argumentsOf(check, secrets)) {
                for (final Object subject : Arrays.asList(secrets.first(), secrets.second(), null)) {

                    final BaseValue<?, ?> passing = secret(secrets, subject);
                    final BaseValue<?, ?> skipping = secret(secrets, subject).is(Conditions.fail("fails", "Always"));

                    if (!add(check, passing, arguments, secrets) || !add(check, skipping, arguments, secrets)) {
                        continue;
                    }

                    final List<Supplier<Expression>> expressions = List.of(
                            () -> passing,
                            () -> skipping,
                            () -> passing.negated(ConditionName.of("negated"))
                    );

                    for (int i = 0; i < expressions.size(); i++) {

                        final String report = report(expressions.get(i), secrets);

                        if (report != null) {

                            final String nulls = arguments.stream().map(Objects::isNull).toList() + "" + (subject == null);
                            final String key = i + nulls + wordingOf(arguments) + results(expressions.get(i).get().evaluate(defaults()));
                            final String previous = reports.putIfAbsent(key, report);

                            assertEquals(previous == null ? report : previous, report, check + " " + key);
                            completed++;
                        }
                    }
                }
            }

            assertTrue(completed > 0, "Every evaluation of " + check + " failed with an exception");
        }
    }

    /**
     * Obtains the arguments that have their own wording, which is shown.
     */
    private static List<Object> wordingOf(final List<Object> arguments) {
        return arguments.stream().filter(Condition.class::isInstance).toList();
    }

    /**
     * Adds a check to a value, which can only fail without revealing the
     * secret.
     *
     * @return False if adding the check failed.
     */
    private static boolean add(
            final Method check,
            final BaseValue<?, ?> value,
            final List<Object> arguments,
            final Secrets secrets
    ) throws IllegalAccessException {
        try {

            check.invoke(value, arguments.toArray());

            return true;
        }
        catch (final InvocationTargetException e) {

            final Throwable thrown = e.getCause();

            // An invalid argument, such as reversed bounds, does not depend on
            // the secret, so it can be reported if the message does not show it
            if (!(thrown instanceof IllegalArgumentException)) {
                assertInstanceOf(SecretEvaluationException.class, thrown, check.toString());
            }

            assertHidden(thrown, secrets);

            return false;
        }
    }

    /**
     * Evaluates an expression and formats its evaluation.
     *
     * @return The report, or {@code null} if a check failed with an exception.
     */
    private static @Nullable String report(final Supplier<Expression> supplier, final Secrets secrets) {

        final Evaluation evaluation;

        try {

            final Expression expression = supplier.get();

            assertHidden(withoutHashCodes(expression.toString()), secrets);
            assertHidden(expression.name().toString(), secrets);

            evaluation = expression.evaluate(defaults().withTimingOn());
        }
        catch (final SecretEvaluationException e) {

            assertHidden(e, secrets);

            return null;
        }

        final String report = new TextFormatter().format(evaluation, FormatConfiguration.defaults()).text();

        assertHidden(evaluation);
        assertHidden(report, secrets);
        assertHidden(withoutHashCodes(evaluation.toString()), secrets);

        return report;
    }

    private static String withoutHashCodes(final String text) {
        // The default string of an object ends with its hash code, which may
        // include the digits of a secret by coincidence
        return text.replaceAll("@[0-9a-f]+", "");
    }

    // -------------------------------------------------------------------------
    // Assertions
    // -------------------------------------------------------------------------

    private static void assertHidden(final Throwable exception, final Secrets secrets) {
        assertHidden(exception.toString(), secrets);
        assertNull(exception.getCause());
        assertEquals(0, exception.getSuppressed().length);
    }

    private static void assertHidden(final String text, final Secrets secrets) {
        for (final String hidden : secrets.hidden()) {
            assertFalse(text.contains(hidden), text);
        }
    }

    private static void assertHidden(final Evaluation evaluation) {

        final Rationale rationale = evaluation.rationale();

        assertEquals(Optional.empty(), evaluation.duration());
        assertHidden(evaluation.name());
        assertHidden(rationale.expected());
        assertHidden(rationale.negatedExpected());
        assertHidden(rationale.actual());
        rationale.hint().ifPresent(SecretChecksIT::assertHidden);
        rationale.negatedHint().ifPresent(SecretChecksIT::assertHidden);

        if (evaluation instanceof final CompoundEvaluation compound) {
            for (final SkippableEvaluation child : compound.children()) {
                switch (child) {
                    case Evaluated(final Evaluation evaluated) -> assertHidden(evaluated);
                    case final Skipped skipped -> assertSkippedHidden(skipped);
                }
            }
        }
        else {
            assertTrue(rationale.actual().equals(SECRET) || rationale.actual().equals(NULL));
        }
    }

    private static void assertSkippedHidden(final Skipped skipped) {

        assertHidden(skipped.name());

        if (skipped instanceof final SkippedCompound compound) {
            compound.children().forEach(SecretChecksIT::assertSkippedHidden);
        }
    }

    private static void assertHidden(final Description description) {
        switch (description) {
            case Description.Null ignored -> { }
            case Description.Secret ignored -> { }
            case Description.Negated(final Description negated) -> assertHidden(negated);
            case Description.Phrase(final List<Description.Phrase.Fragment> fragments) -> {
                for (final Description.Phrase.Fragment fragment : fragments) {
                    if (fragment instanceof Description.Phrase.Value(final Description value)) {
                        assertHidden(value);
                    }
                }
            }
            case Description.ConditionName(
                    final String ignored,
                    final List<Description> arguments
            ) ->
                    arguments.forEach(SecretChecksIT::assertHidden);
            default -> fail("A value is shown: " + description);
        }
    }

    private static String results(final Evaluation evaluation) {

        final StringBuilder results = new StringBuilder(evaluation.isTrue() ? "T" : "F");

        if (evaluation instanceof final CompoundEvaluation compound) {
            results.append('(');
            for (final SkippableEvaluation child : compound.children()) {
                results.append(child instanceof Evaluated(final Evaluation evaluated) ? results(evaluated) : "-");
            }
            results.append(')');
        }

        return results.toString();
    }
}
