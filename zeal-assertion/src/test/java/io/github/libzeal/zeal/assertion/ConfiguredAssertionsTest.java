package io.github.libzeal.zeal.assertion;

import io.github.libzeal.zeal.assertion.config.AssertionConfiguration;
import io.github.libzeal.zeal.report.formatter.text.TextFormatter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.ArgumentsSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static io.github.libzeal.zeal.assertion.AssertionTestCases.*;
import static io.github.libzeal.zeal.assertion.ConfiguredAssertions.Messages.*;

@SuppressWarnings("java:S2699")
class ConfiguredAssertionsTest {

    private static final String CUSTOM_MESSAGE = "The Ring needs a bearer";
    private static final String CASES = "io.github.libzeal.zeal.assertion.AssertionTestCases#";

    private static final ConfiguredAssertions ASSERTIONS = Assertions.using(AssertionConfiguration.defaults());

    private AssertionTestCases helper;

    @BeforeEach
    void setUp() {
        helper = new AssertionTestCases(new TextFormatter());
    }

    // -------------------------------------------------------------------------
    // require
    // -------------------------------------------------------------------------

    @ParameterizedTest(name = "{0}")
    @MethodSource(CASES + "requireCases")
    void whenRequire(final ExceptionTestCaseData testData) {
        helper.whenCall_thenExceptionThrown(
                testData,
                ASSERTIONS::require,
                ConfiguredAssertions.Messages.PRECONDITION_FAILED
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource(CASES + "requireCases")
    void whenRequireWithMessage(final ExceptionTestCaseData testData) {
        helper.whenCallWithMessage_thenExceptionThrown(
                testData,
                ASSERTIONS::require
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource(CASES + "requireCases")
    void whenRequireWithMissingMessage(final ExceptionTestCaseData testData) {
        helper.whenCallWithMissingMessage_thenExceptionThrown(
                testData,
                ASSERTIONS::require
        );
    }

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(SubjectReturnedArgumentsProvider.class)
    void whenRequire_thenSubjectReturned(final SubjectReturnedDataSet testData) {
        helper.whenCall_thenSubjectReturned(
                testData,
                ASSERTIONS::require
        );
    }

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(SubjectReturnedArgumentsProvider.class)
    void whenRequireWithMessage_thenSubjectReturned(final SubjectReturnedDataSet testData) throws Throwable {
        helper.whenCallWithMessage_thenSubjectReturned(
                testData,
                ASSERTIONS::require
        );
    }

    // -------------------------------------------------------------------------
    // require (expression)
    // -------------------------------------------------------------------------

    @ParameterizedTest(name = "{0}")
    @MethodSource(CASES + "requireExpressionCases")
    void whenRequireExpression(final ExpressionExceptionTestCaseData testData) {
        helper.whenCallExpression_thenExceptionThrown(
                testData,
                ASSERTIONS::require,
                ConfiguredAssertions.Messages.PRECONDITION_FAILED
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource(CASES + "requireExpressionCases")
    void whenRequireExpressionWithMessage(final ExpressionExceptionTestCaseData testData) {
        helper.whenCallExpressionWithMessage_thenExceptionThrown(
                testData,
                ASSERTIONS::require
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource(CASES + "requireExpressionCases")
    void whenRequireExpressionWithMissingMessage(final ExpressionExceptionTestCaseData testData) {
        helper.whenCallExpressionWithMissingMessage_thenExceptionThrown(
                testData,
                ASSERTIONS::require
        );
    }

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(PassingExpressionArgumentsProvider.class)
    void whenRequireExpression_thenNoExceptionThrown(final PassingExpressionTestCaseData testData) {
        helper.whenCallExpression_thenNoExceptionThrown(
                testData,
                ASSERTIONS::require
        );
    }

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(PassingExpressionArgumentsProvider.class)
    void whenRequireExpressionWithMessage_thenNoExceptionThrown(final PassingExpressionTestCaseData testData) {
        helper.whenCallExpressionWithMessage_thenNoExceptionThrown(
                testData,
                ASSERTIONS::require
        );
    }

    // -------------------------------------------------------------------------
    // confirm
    // -------------------------------------------------------------------------

    @ParameterizedTest(name = "{0}")
    @MethodSource(CASES + "confirmCases")
    void whenConfirm(final ExceptionTestCaseData testData) {
        helper.whenCall_thenExceptionThrown(
                testData,
                ASSERTIONS::confirm,
                ConfiguredAssertions.Messages.ASSERTION_FAILED
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource(CASES + "confirmCases")
    void whenConfirmWithMessage(final ExceptionTestCaseData testData) {
        helper.whenCallWithMessage_thenExceptionThrown(
                testData,
                ASSERTIONS::confirm
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource(CASES + "confirmCases")
    void whenConfirmWithMissingMessage(final ExceptionTestCaseData testData) {
        helper.whenCallWithMissingMessage_thenExceptionThrown(
                testData,
                ASSERTIONS::confirm
        );
    }

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(SubjectReturnedArgumentsProvider.class)
    void whenConfirm_thenSubjectReturned(final SubjectReturnedDataSet testData) {
        helper.whenCall_thenSubjectReturned(
                testData,
                ASSERTIONS::confirm
        );
    }

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(SubjectReturnedArgumentsProvider.class)
    void whenConfirmWithMessage_thenSubjectReturned(final SubjectReturnedDataSet testData) throws Throwable {
        helper.whenCallWithMessage_thenSubjectReturned(
                testData,
                ASSERTIONS::confirm
        );
    }

    // -------------------------------------------------------------------------
    // confirm (expression)
    // -------------------------------------------------------------------------

    @ParameterizedTest(name = "{0}")
    @MethodSource(CASES + "confirmExpressionCases")
    void whenConfirmExpression(final ExpressionExceptionTestCaseData testData) {
        helper.whenCallExpression_thenExceptionThrown(
                testData,
                ASSERTIONS::confirm,
                ConfiguredAssertions.Messages.ASSERTION_FAILED
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource(CASES + "confirmExpressionCases")
    void whenConfirmExpressionWithMessage(final ExpressionExceptionTestCaseData testData) {
        helper.whenCallExpressionWithMessage_thenExceptionThrown(
                testData,
                ASSERTIONS::confirm
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource(CASES + "confirmExpressionCases")
    void whenConfirmExpressionWithMissingMessage(final ExpressionExceptionTestCaseData testData) {
        helper.whenCallExpressionWithMissingMessage_thenExceptionThrown(
                testData,
                ASSERTIONS::confirm
        );
    }

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(PassingExpressionArgumentsProvider.class)
    void whenConfirmExpression_thenNoExceptionThrown(final PassingExpressionTestCaseData testData) {
        helper.whenCallExpression_thenNoExceptionThrown(
                testData,
                ASSERTIONS::confirm
        );
    }

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(PassingExpressionArgumentsProvider.class)
    void whenConfirmExpressionWithMessage_thenNoExceptionThrown(final PassingExpressionTestCaseData testData) {
        helper.whenCallExpressionWithMessage_thenNoExceptionThrown(
                testData,
                ASSERTIONS::confirm
        );
    }

    // -------------------------------------------------------------------------
    // ensure (expression)
    // -------------------------------------------------------------------------

    @ParameterizedTest(name = "{0}")
    @MethodSource(CASES + "ensureExpressionCases")
    void whenEnsureExpression(final ExpressionExceptionTestCaseData testData) {
        helper.whenCallExpression_thenExceptionThrown(
                testData,
                ASSERTIONS::ensure,
                ConfiguredAssertions.Messages.POSTCONDITION_FAILED
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource(CASES + "ensureExpressionCases")
    void whenEnsureExpressionWithMessage(final ExpressionExceptionTestCaseData testData) {
        helper.whenCallExpressionWithMessage_thenExceptionThrown(
                testData,
                ASSERTIONS::ensure
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource(CASES + "ensureExpressionCases")
    void whenEnsureExpressionWithMissingMessage(final ExpressionExceptionTestCaseData testData) {
        helper.whenCallExpressionWithMissingMessage_thenExceptionThrown(
                testData,
                ASSERTIONS::ensure
        );
    }

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(PassingExpressionArgumentsProvider.class)
    void whenEnsureExpression_thenNoExceptionThrown(final PassingExpressionTestCaseData testData) {
        helper.whenCallExpression_thenNoExceptionThrown(
                testData,
                ASSERTIONS::ensure
        );
    }

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(PassingExpressionArgumentsProvider.class)
    void whenEnsureExpressionWithMessage_thenNoExceptionThrown(final PassingExpressionTestCaseData testData) {
        helper.whenCallExpressionWithMessage_thenNoExceptionThrown(
                testData,
                ASSERTIONS::ensure
        );
    }

    // -------------------------------------------------------------------------
    // ensure
    // -------------------------------------------------------------------------

    @ParameterizedTest(name = "{0}")
    @MethodSource(CASES + "ensureCases")
    void whenEnsure_thenExceptionThrown(final ExceptionTestCaseData testData) {
        helper.whenCall_thenExceptionThrown(
                testData,
                ASSERTIONS::ensure,
                ConfiguredAssertions.Messages.POSTCONDITION_FAILED
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource(CASES + "ensureCases")
    void whenEnsureWithMessage_thenExceptionThrown(final ExceptionTestCaseData testData) {
        helper.whenCallWithMessage_thenExceptionThrown(
                testData,
                ASSERTIONS::ensure
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource(CASES + "ensureCases")
    void whenEnsureWithMissingMessage_thenExceptionThrown(final ExceptionTestCaseData testData) {
        helper.whenCallWithMissingMessage_thenExceptionThrown(
                testData,
                ASSERTIONS::ensure
        );
    }

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(SubjectReturnedArgumentsProvider.class)
    void whenEnsure_thenSubjectReturned(final SubjectReturnedDataSet testData) {
        helper.whenCall_thenSubjectReturned(
                testData,
                ASSERTIONS::ensure
        );
    }

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(SubjectReturnedArgumentsProvider.class)
    void whenEnsureWithMessage_thenSubjectReturned(final SubjectReturnedDataSet testData) throws Throwable {
        helper.whenCallWithMessage_thenSubjectReturned(
                testData,
                ASSERTIONS::ensure
        );
    }

    // -------------------------------------------------------------------------
    // Message suppliers
    // -------------------------------------------------------------------------

    static Stream<Arguments> supplierActions() {
        return Stream.of(
                supplierAction("require", ASSERTIONS::require),
                expressionSupplierAction("require", ASSERTIONS::require),
                supplierAction("requireOrThrow", (e, m) -> ASSERTIONS.requireOrThrow(e, m, IllegalStateException::new)),
                expressionSupplierAction("requireOrThrow", (e, m) -> ASSERTIONS.requireOrThrow(e, m, IllegalStateException::new)),
                supplierAction("confirm", ASSERTIONS::confirm),
                expressionSupplierAction("confirm", ASSERTIONS::confirm),
                supplierAction("confirmOrThrow", (e, m) -> ASSERTIONS.confirmOrThrow(e, m, IllegalStateException::new)),
                expressionSupplierAction("confirmOrThrow", (e, m) -> ASSERTIONS.confirmOrThrow(e, m, IllegalStateException::new)),
                supplierAction("ensure", ASSERTIONS::ensure),
                expressionSupplierAction("ensure", ASSERTIONS::ensure),
                supplierAction("ensureOrThrow", (e, m) -> ASSERTIONS.ensureOrThrow(e, m, IllegalStateException::new)),
                expressionSupplierAction("ensureOrThrow", (e, m) -> ASSERTIONS.ensureOrThrow(e, m, IllegalStateException::new))
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("supplierActions")
    void givenFailingExpression_whenAssertWithSupplier_thenSuppliedMessageUsed(final String name, final UnarySupplierAction action) {
        AssertionTestCases.whenFailsWithMessageSupplier_thenSuppliedMessageUsed(action);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("supplierActions")
    void givenPassingExpression_whenAssertWithSupplier_thenSupplierNotCalled(final String name, final UnarySupplierAction action) {
        AssertionTestCases.whenPassesWithMessageSupplier_thenSupplierNotCalled(action);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("supplierActions")
    void givenSupplierOfNull_whenAssertWithSupplier_thenNoMessageIncluded(final String name, final UnarySupplierAction action) {
        AssertionTestCases.whenFailsWithSupplierOfNull_thenNoMessageIncluded(action);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("supplierActions")
    void givenNullExpressionOrSupplier_whenAssertWithSupplier_thenExceptionThrown(final String name, final UnarySupplierAction action) {
        AssertionTestCases.whenNullExpressionOrSupplier_thenExceptionThrown(action);
    }

    // -------------------------------------------------------------------------
    // requireOrThrow, confirmOrThrow, and ensureOrThrow
    // -------------------------------------------------------------------------

    static Stream<Arguments> throwingActions() {
        return Stream.of(
                throwingAction("requireOrThrow", PRECONDITION_FAILED, ASSERTIONS::requireOrThrow),
                throwingAction(
                        "requireOrThrow with message", CUSTOM_MESSAGE,
                        (e, x) -> ASSERTIONS.requireOrThrow(e, CUSTOM_MESSAGE, x)
                ),
                expressionThrowingAction("requireOrThrow", PRECONDITION_FAILED, ASSERTIONS::requireOrThrow),
                expressionThrowingAction(
                        "requireOrThrow with message", CUSTOM_MESSAGE,
                        (e, x) -> ASSERTIONS.requireOrThrow(e, CUSTOM_MESSAGE, x)
                ),
                throwingAction("confirmOrThrow", ASSERTION_FAILED, ASSERTIONS::confirmOrThrow),
                throwingAction(
                        "confirmOrThrow with message", CUSTOM_MESSAGE,
                        (e, x) -> ASSERTIONS.confirmOrThrow(e, CUSTOM_MESSAGE, x)
                ),
                expressionThrowingAction("confirmOrThrow", ASSERTION_FAILED, ASSERTIONS::confirmOrThrow),
                expressionThrowingAction(
                        "confirmOrThrow with message", CUSTOM_MESSAGE,
                        (e, x) -> ASSERTIONS.confirmOrThrow(e, CUSTOM_MESSAGE, x)
                ),
                throwingAction("ensureOrThrow", POSTCONDITION_FAILED, ASSERTIONS::ensureOrThrow),
                throwingAction(
                        "ensureOrThrow with message", CUSTOM_MESSAGE,
                        (e, x) -> ASSERTIONS.ensureOrThrow(e, CUSTOM_MESSAGE, x)
                ),
                expressionThrowingAction("ensureOrThrow", POSTCONDITION_FAILED, ASSERTIONS::ensureOrThrow),
                expressionThrowingAction(
                        "ensureOrThrow with message", CUSTOM_MESSAGE,
                        (e, x) -> ASSERTIONS.ensureOrThrow(e, CUSTOM_MESSAGE, x)
                )
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("throwingActions")
    void givenFailingExpression_whenAssertOrThrow_thenCustomExceptionThrown(
            final String name,
            final String message,
            final UnaryThrowingAction action
    ) {
        AssertionTestCases.whenFails_thenCustomExceptionThrown(message, action);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("throwingActions")
    void givenPassingExpression_whenAssertOrThrow_thenSubjectReturned(
            final String name,
            final String message,
            final UnaryThrowingAction action
    ) {
        AssertionTestCases.whenPasses_thenSubjectReturned(action);
    }
}
