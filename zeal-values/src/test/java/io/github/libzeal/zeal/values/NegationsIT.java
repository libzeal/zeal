package io.github.libzeal.zeal.values;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Checks that every condition of every value has a negation, which is either
 * named after the condition (such as isBlank and isNotBlank) or is a condition
 * that is its exact opposite (such as isEven and isOdd).
 */
class NegationsIT {

    // Any condition is accepted by this one, including one that is negated
    private static final Set<String> WITHOUT_NEGATION = Set.of("is");

    // Each condition is the opposite of the other. Comparisons are not opposites
    // for NaN, which fails all of them
    private static final Map<String, String> OPPOSITES = withReversed(Map.ofEntries(
            Map.entry("isTrue", "isFalse"),
            Map.entry("isEven", "isOdd"),
            Map.entry("isLessThan", "isGreaterThanOrEqualTo"),
            Map.entry("isGreaterThan", "isLessThanOrEqualTo"),
            Map.entry("lt", "gte"),
            Map.entry("gt", "lte"),
            Map.entry("isLongerThan", "isShorterThanOrEqualTo"),
            Map.entry("isShorterThan", "isLongerThanOrEqualTo"),
            Map.entry("includesMoreThan", "includesLessThanOrEqualTo"),
            Map.entry("includesLessThan", "includesMoreThanOrEqualTo"),
            Map.entry("includesValueMoreThan", "includesValueLessThanOrEqualTo"),
            Map.entry("includesValueLessThan", "includesValueMoreThanOrEqualTo"),
            Map.entry("anySatisfies", "noneSatisfies"),
            Map.entry("anyEntrySatisfies", "noEntrySatisfies"),
            Map.entry("anyKeySatisfies", "noKeySatisfies"),
            Map.entry("anyValueSatisfies", "noValueSatisfies")
    ));

    // The rules for naming a negation, such as from hasSizeOf to doesNotHaveSizeOf
    private static final List<Rule> RULES = List.of(
            new Rule("is([A-Z].*)", "isNot$1"),
            new Rule("has([A-Z].*)", "doesNotHave$1"),
            new Rule("includes(.*)", "excludes$1"),
            new Rule("includes(.*)", "doesNotInclude$1"),
            new Rule("satisfies", "doesNotSatisfy"),
            new Rule("exactlySatisfy", "doesNotExactlySatisfy"),
            new Rule("matches", "doesNotMatch"),
            new Rule("startsWith(.*)", "doesNotStartWith$1"),
            new Rule("endsWith(.*)", "doesNotEndWith$1"),
            new Rule("(.+)Is", "$1IsNot"),
            new Rule("all(.*)Satisfy", "notAll$1Satisfy")
    );

    private static Stream<Class<?>> values() {
        return Stream.of(Values.class.getMethods())
                .filter(method -> method.getName().equals("value"))
                .map(Method::getReturnType);
    }

    @ParameterizedTest
    @MethodSource("values")
    void givenValue_whenConditions_thenEachOneHasNegation(final Class<?> value) {

        final Set<Signature> conditions = Stream.of(value.getMethods())
                .filter(method -> BaseValue.class.isAssignableFrom(method.getReturnType()))
                .filter(method -> !method.isBridge() && !Modifier.isStatic(method.getModifiers()))
                .map(Signature::of)
                .collect(Collectors.toSet());

        final Set<Signature> paired = conditions.stream()
                .flatMap(condition -> negationOf(condition, conditions)
                        .stream()
                        .flatMap(negation -> Stream.of(condition, negation)))
                .collect(Collectors.toSet());

        final Set<String> unpaired = conditions.stream()
                .filter(condition -> !paired.contains(condition) && !WITHOUT_NEGATION.contains(condition.name()))
                .map(Signature::toString)
                .collect(Collectors.toCollection(TreeSet::new));

        assertEquals(Set.of(), unpaired, "Add a negation of each condition, or its exact opposite to this test");
    }

    @Test
    void whenNegationOf_thenOnlySameParametersMatch() {

        final Signature blank = new Signature("isBlank", List.of());
        final Signature notBlank = new Signature("isNotBlank", List.of());
        final Signature notBlankWithArgument = new Signature("isNotBlank", List.of(int.class));

        assertEquals(Optional.of(notBlank), negationOf(blank, Set.of(blank, notBlank)));
        assertEquals(Optional.empty(), negationOf(blank, Set.of(blank, notBlankWithArgument)));
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private record Signature(String name, List<Class<?>> parameters) {

        private static Signature of(final Method method) {
            return new Signature(method.getName(), Arrays.asList(method.getParameterTypes()));
        }

        private Signature withName(final String name) {
            return new Signature(name, parameters);
        }

        @Override
        public String toString() {
            return name + parameters.stream().map(Class::getSimpleName).collect(Collectors.joining(", ", "(", ")"));
        }
    }

    private record Rule(Pattern condition, String negation) {

        private Rule(final String condition, final String negation) {
            this(Pattern.compile(condition), negation);
        }

        private Optional<String> apply(final String name) {

            final Matcher matcher = condition.matcher(name);

            return matcher.matches() ? Optional.of(matcher.replaceFirst(negation)) : Optional.empty();
        }
    }

    private static Map<String, String> withReversed(final Map<String, String> opposites) {
        return opposites.entrySet()
                .stream()
                .flatMap(pair -> Stream.of(pair, Map.entry(pair.getValue(), pair.getKey())))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    private static Optional<Signature> negationOf(final Signature condition, final Set<Signature> conditions) {

        final Stream<String> opposite = Stream.ofNullable(OPPOSITES.get(condition.name()));
        final Stream<String> negations = RULES.stream().flatMap(rule -> rule.apply(condition.name()).stream());

        return Stream.concat(opposite, negations)
                .map(condition::withName)
                .filter(conditions::contains)
                .findFirst();
    }
}
