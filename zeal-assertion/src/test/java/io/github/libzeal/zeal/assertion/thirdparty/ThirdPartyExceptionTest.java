package io.github.libzeal.zeal.assertion.thirdparty;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.github.libzeal.zeal.assertion.Assertions.ensureOrThrow;
import static io.github.libzeal.zeal.assertion.Assertions.requireOrThrow;
import static io.github.libzeal.zeal.assertion.test.Expressions.expression;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Throws exceptions the way an application would, to check that its own
 * exceptions can be used, including checked ones and ones that need more than
 * the report.
 */
class ThirdPartyExceptionTest {

    /**
     * Has several constructors, so {@code IllegalNameException::new} only
     * compiles if the right one can be found.
     */
    private static final class IllegalNameException extends RuntimeException {

        private IllegalNameException() {
        }

        private IllegalNameException(final String message) {
            super(message);
        }

        private IllegalNameException(final Throwable cause) {
            super(cause);
        }
    }

    private static final class RingLostException extends Exception {

        private final int ringId;

        private RingLostException(final String message, final int ringId) {
            super(message);
            this.ringId = ringId;
        }
    }

    private static final class RingRegistry {

        private static final int THE_ONE_RING = 1;

        private final Map<String, Boolean> bearers = Map.of("Frodo", true, "Boromir", false);

        private Object verifyBearer(final String name) throws RingLostException {

            requireOrThrow(expression(!name.isBlank(), name), IllegalNameException::new);

            return ensureOrThrow(
                    expression(bearers.getOrDefault(name, false), name),
                    () -> name + " does not have the Ring",
                    report -> new RingLostException(report, THE_ONE_RING)
            );
        }
    }

    private final RingRegistry registry = new RingRegistry();

    @Test
    void givenBearer_whenVerify_thenReturned() throws RingLostException {
        assertEquals("Frodo", registry.verifyBearer("Frodo"));
    }

    @Test
    void givenOverloadedException_whenVerify_thenThrown() {
        assertThrows(IllegalNameException.class, () -> registry.verifyBearer(" "));
    }

    @Test
    void givenCheckedExceptionWithMoreData_whenVerify_thenThrown() {

        final RingLostException thrown = assertThrows(
                RingLostException.class,
                () -> registry.verifyBearer("Boromir")
        );

        assertEquals(RingRegistry.THE_ONE_RING, thrown.ringId);
        assertTrue(thrown.getMessage().startsWith("Boromir does not have the Ring\n\n"), thrown.getMessage());
    }
}
