package io.github.libzeal.zeal.assertion;

import io.github.libzeal.zeal.assertion.error.AssertionFailedError;
import io.github.libzeal.zeal.logic.config.ZealConfiguration;
import io.github.libzeal.zeal.logic.format.text.DetailedTextEvaluationFormatter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.ArgumentsProvider;
import org.junit.jupiter.params.provider.ArgumentsSource;

import java.util.stream.Stream;

import static io.github.libzeal.zeal.assertion.AssertionExpressionEvaluator.Messages.NULL_EXPRESSION;
import static io.github.libzeal.zeal.assertion.AssertionTestCases.*;
import static io.github.libzeal.zeal.assertion.test.Expressions.expression;

@SuppressWarnings("java:S2699")
class ConfiguredConfirmTest {

    private ConfiguredAssertions assertions;
    private AssertionTestCases helper;

    @BeforeEach
    void setUp() {
        assertions = Assertions.using(ZealConfiguration.defaults());
        helper = new AssertionTestCases(new DetailedTextEvaluationFormatter());
    }

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(ExceptionThrownArgumentsProvider.class)
    void whenConfirm(final AssertionTestCases.ExceptionTestCaseData testData) {
        helper.whenCall_thenExceptionThrown(
                testData,
                assertions::confirm,
                ConfiguredAssertions.Messages.ASSERTION_FAILED
        );
    }

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(ExceptionThrownArgumentsProvider.class)
    void whenConfirmWithMessage(final AssertionTestCases.ExceptionTestCaseData testData) {
        helper.whenCallWithMessage_thenExceptionThrown(
                testData,
                assertions::confirm
        );
    }

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(ExceptionThrownArgumentsProvider.class)
    void whenConfirmWithMissingMessage(final AssertionTestCases.ExceptionTestCaseData testData) {
        helper.whenCallWithMissingMessage_thenExceptionThrown(
                testData,
                assertions::confirm
        );
    }

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(SubjectReturnedArgumentsProvider.class)
    void whenConfirm_thenSubjectReturned(final SubjectReturnedDataSet testData) {
        helper.whenCall_thenSubjectReturned(
                testData,
                assertions::confirm
        );
    }

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(SubjectReturnedArgumentsProvider.class)
    void whenConfirmWithMessage_thenSubjectReturned(final SubjectReturnedDataSet testData) throws Throwable {
        helper.whenCallWithMessage_thenSubjectReturned(
                testData,
                assertions::confirm
        );
    }

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(ExpressionFailureArgumentsProvider.class)
    void whenConfirmExpression(final ExpressionExceptionTestCaseData testData) {
        helper.whenCallExpression_thenExceptionThrown(
                testData,
                assertions::confirm,
                ConfiguredAssertions.Messages.ASSERTION_FAILED
        );
    }

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(ExpressionFailureArgumentsProvider.class)
    void whenConfirmExpressionWithMessage(final ExpressionExceptionTestCaseData testData) {
        helper.whenCallExpressionWithMessage_thenExceptionThrown(
                testData,
                assertions::confirm
        );
    }

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(ExpressionFailureArgumentsProvider.class)
    void whenConfirmExpressionWithMissingMessage(final ExpressionExceptionTestCaseData testData) {
        helper.whenCallExpressionWithMissingMessage_thenExceptionThrown(
                testData,
                assertions::confirm
        );
    }

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(PassingExpressionArgumentsProvider.class)
    void whenConfirmExpression_thenNoExceptionThrown(final PassingExpressionTestCaseData testData) {
        helper.whenCallExpression_thenNoExceptionThrown(
                testData,
                assertions::confirm
        );
    }

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(PassingExpressionArgumentsProvider.class)
    void whenConfirmExpressionWithMessage_thenNoExceptionThrown(final PassingExpressionTestCaseData testData) {
        helper.whenCallExpressionWithMessage_thenNoExceptionThrown(
                testData,
                assertions::confirm
        );
    }

    static final class ExpressionFailureArgumentsProvider implements ArgumentsProvider {

        @Override
        public Stream<? extends Arguments> provideArguments(final ExtensionContext extensionContext) {
            return expressionFailureCases(AssertionFailedError.class, AssertionFailedError.class);
        }
    }

    static final class ExceptionThrownArgumentsProvider implements ArgumentsProvider {

        @Override
        public Stream<? extends Arguments> provideArguments(final ExtensionContext extensionContext) {
            return Stream.of(
                    Arguments.of(
                            new ExceptionTestCaseData(
                                    "Null expression",
                                    null,
                                    NullPointerException.class,
                                    NULL_EXPRESSION
                            )
                    ),
                    Arguments.of(
                            new ExceptionTestCaseData(
                                    "Failed evaluation and null subject",
                                    expression(false, null),
                                    AssertionFailedError.class
                            )
                    ),
                    Arguments.of(
                            new ExceptionTestCaseData(
                                    "Failed evaluation and non-null subject",
                                    expression(false, new Object()),
                                    AssertionFailedError.class
                            )
                    )
            );
        }
    }
}
