package io.github.libzeal.zeal.logic.evaluation;

import io.github.libzeal.zeal.logic.describe.Names;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SecretEvaluationExceptionTest {

    private static final String SECRET = "mellon";

    @Test
    void givenException_whenOf_thenOnlyTypeAndStackTraceKept() {

        final Exception thrown = new IllegalStateException(SECRET, new IllegalArgumentException(SECRET));
        thrown.addSuppressed(new IllegalArgumentException(SECRET));

        final SecretEvaluationException exception =
                SecretEvaluationException.of(Names.of("isEqualTo", SECRET), thrown);

        assertEquals(
                "Evaluating 'isEqualTo[(secret)]' failed with java.lang.IllegalStateException "
                        + "(its message is hidden because the value is secret)",
                exception.getMessage()
        );
        assertNull(exception.getCause());
        assertEquals(0, exception.getSuppressed().length);
        assertArrayEquals(thrown.getStackTrace(), exception.getStackTrace());
    }

    @Test
    void givenSecretEvaluationException_whenOf_thenSameExceptionObtained() {

        final SecretEvaluationException thrown =
                SecretEvaluationException.of(Names.of("inner"), new IllegalStateException());

        assertSame(thrown, SecretEvaluationException.of(Names.of("outer"), thrown));
    }
}
