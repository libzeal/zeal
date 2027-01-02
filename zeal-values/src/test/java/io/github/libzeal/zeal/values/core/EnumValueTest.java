package io.github.libzeal.zeal.values.core;

import io.github.libzeal.zeal.values.core.test.Case;
import io.github.libzeal.zeal.values.core.test.MockEnum;
import io.github.libzeal.zeal.values.core.test.ValueTestCaseBuilder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static io.github.libzeal.zeal.values.core.test.Case.fails;
import static io.github.libzeal.zeal.values.core.test.Case.passes;

@SuppressWarnings("java:S2187")
class EnumValueTest extends BaseEnumValueTest<MockEnum> {

    @Override
    protected EnumValue<MockEnum> expression(MockEnum value) {
        return new EnumValue<>(value);
    }

    @Override
    protected MockEnum nonNullValueA() {
        return MockEnum.YES;
    }

    @Override
    protected MockEnum nonNullValueB() {
        return MockEnum.NO;
    }

    // -------------------------------------------------------------------------
    // isLessThan
    // -------------------------------------------------------------------------

    private static Stream<Case<Meal>> isLessThanCases() {
        return Stream.of(
                passes(Meal.ELEVENSES, "ELEVENSES"),
                fails(Meal.LUNCHEON, "LUNCHEON"),
                fails(Meal.TEA, "TEA"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isLessThanCases")
    void whenIsLessThan_thenOutcomeIsCorrect(final Case<Meal> testCase) {
        ValueTestCaseBuilder.forValue((Meal meal) -> new EnumValue<>(meal))
                .subject(testCase.subject())
                .result(testCase.result())
                .actual(testCase.actual())
                .hint(testCase.hint())
                .expression(value -> value.isLessThan(Meal.LUNCHEON))
                .name("isLessThan[LUNCHEON]")
                .expected("< LUNCHEON")
                .run();
    }

    // -------------------------------------------------------------------------
    // isLessThanOrEqualTo
    // -------------------------------------------------------------------------

    private static Stream<Case<Meal>> isLessThanOrEqualToCases() {
        return Stream.of(
                passes(Meal.ELEVENSES, "ELEVENSES"),
                passes(Meal.LUNCHEON, "LUNCHEON"),
                fails(Meal.TEA, "TEA"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isLessThanOrEqualToCases")
    void whenIsLessThanOrEqualTo_thenOutcomeIsCorrect(final Case<Meal> testCase) {
        ValueTestCaseBuilder.forValue((Meal meal) -> new EnumValue<>(meal))
                .subject(testCase.subject())
                .result(testCase.result())
                .actual(testCase.actual())
                .hint(testCase.hint())
                .expression(value -> value.isLessThanOrEqualTo(Meal.LUNCHEON))
                .name("isLessThanOrEqualTo[LUNCHEON]")
                .expected("<= LUNCHEON")
                .run();
    }

    // -------------------------------------------------------------------------
    // isGreaterThan
    // -------------------------------------------------------------------------

    private static Stream<Case<Meal>> isGreaterThanCases() {
        return Stream.of(
                fails(Meal.ELEVENSES, "ELEVENSES"),
                fails(Meal.LUNCHEON, "LUNCHEON"),
                passes(Meal.TEA, "TEA"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isGreaterThanCases")
    void whenIsGreaterThan_thenOutcomeIsCorrect(final Case<Meal> testCase) {
        ValueTestCaseBuilder.forValue((Meal meal) -> new EnumValue<>(meal))
                .subject(testCase.subject())
                .result(testCase.result())
                .actual(testCase.actual())
                .hint(testCase.hint())
                .expression(value -> value.isGreaterThan(Meal.LUNCHEON))
                .name("isGreaterThan[LUNCHEON]")
                .expected("> LUNCHEON")
                .run();
    }

    // -------------------------------------------------------------------------
    // isGreaterThanOrEqualTo
    // -------------------------------------------------------------------------

    private static Stream<Case<Meal>> isGreaterThanOrEqualToCases() {
        return Stream.of(
                fails(Meal.ELEVENSES, "ELEVENSES"),
                passes(Meal.LUNCHEON, "LUNCHEON"),
                passes(Meal.TEA, "TEA"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isGreaterThanOrEqualToCases")
    void whenIsGreaterThanOrEqualTo_thenOutcomeIsCorrect(final Case<Meal> testCase) {
        ValueTestCaseBuilder.forValue((Meal meal) -> new EnumValue<>(meal))
                .subject(testCase.subject())
                .result(testCase.result())
                .actual(testCase.actual())
                .hint(testCase.hint())
                .expression(value -> value.isGreaterThanOrEqualTo(Meal.LUNCHEON))
                .name("isGreaterThanOrEqualTo[LUNCHEON]")
                .expected(">= LUNCHEON")
                .run();
    }

    // -------------------------------------------------------------------------
    // isBetween
    // -------------------------------------------------------------------------

    private static Stream<Case<Meal>> isBetweenCases() {

        final String within = " is between the lower bound of ELEVENSES and the upper bound of TEA";

        return Stream.of(
                fails(Meal.BREAKFAST, "BREAKFAST", "BREAKFAST is less than the lower bound of ELEVENSES"),
                passes(Meal.ELEVENSES, "ELEVENSES", "ELEVENSES" + within),
                passes(Meal.LUNCHEON, "LUNCHEON", "LUNCHEON" + within),
                passes(Meal.TEA, "TEA", "TEA" + within),
                fails(Meal.SUPPER, "SUPPER", "SUPPER is greater than the upper bound of TEA"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isBetweenCases")
    void whenIsBetween_thenOutcomeIsCorrect(final Case<Meal> testCase) {
        ValueTestCaseBuilder.forValue((Meal meal) -> new EnumValue<>(meal))
                .subject(testCase.subject())
                .result(testCase.result())
                .actual(testCase.actual())
                .hint(testCase.hint())
                .expression(value -> value.isBetween(Meal.ELEVENSES, Meal.TEA))
                .name("isBetween[ELEVENSES, TEA]")
                .expected("ELEVENSES to TEA")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotBetween
    // -------------------------------------------------------------------------

    private static Stream<Case<Meal>> isNotBetweenCases() {

        final String within = " is between the lower bound of ELEVENSES and the upper bound of TEA";

        return Stream.of(
                passes(Meal.BREAKFAST, "BREAKFAST", "BREAKFAST is less than the lower bound of ELEVENSES"),
                fails(Meal.ELEVENSES, "ELEVENSES", "ELEVENSES" + within),
                fails(Meal.LUNCHEON, "LUNCHEON", "LUNCHEON" + within),
                fails(Meal.TEA, "TEA", "TEA" + within),
                passes(Meal.SUPPER, "SUPPER", "SUPPER is greater than the upper bound of TEA"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotBetweenCases")
    void whenIsNotBetween_thenOutcomeIsCorrect(final Case<Meal> testCase) {
        ValueTestCaseBuilder.forValue((Meal meal) -> new EnumValue<>(meal))
                .subject(testCase.subject())
                .result(testCase.result())
                .actual(testCase.actual())
                .hint(testCase.hint())
                .expression(value -> value.isNotBetween(Meal.ELEVENSES, Meal.TEA))
                .name("isNotBetween[ELEVENSES, TEA]")
                .expected("not[ELEVENSES to TEA]")
                .run();
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private enum Meal { BREAKFAST, ELEVENSES, LUNCHEON, TEA, SUPPER }
}
