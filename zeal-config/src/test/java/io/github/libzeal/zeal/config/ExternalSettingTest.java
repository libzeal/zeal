package io.github.libzeal.zeal.config;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExternalSettingTest {

    private static final SettingHandler<String> HANDLER = String::concat;

    private final TestEnvironment environment = new TestEnvironment();

    // -------------------------------------------------------------------------
    // of
    // -------------------------------------------------------------------------

    @Test
    void givenNullProperty_whenOf_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> ExternalSetting.of(null, HANDLER));
    }

    @Test
    void givenNullHandler_whenOf_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> ExternalSetting.of("ring", null));
    }

    @Test
    void givenProperty_whenOf_thenVariableIsUppercaseWithUnderscores() {

        environment.variables().put("RING_BEARER_FIRST_NAME", "Frodo");

        assertEquals(
                List.of(new FoundSetting.Value("RING_BEARER_FIRST_NAME", "Frodo")),
                ExternalSetting.of("ring.bearer.first-name", HANDLER).findIn(environment).values()
        );
    }

    // -------------------------------------------------------------------------
    // ofVariable
    // -------------------------------------------------------------------------

    @Test
    void givenNullVariable_whenOfVariable_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> ExternalSetting.ofVariable(null, HANDLER));
    }

    @Test
    void givenPropertyWithSameName_whenOfVariable_thenOnlyVariableFound() {

        environment.properties().put("NO_RING", "property");
        environment.variables().put("NO_RING", "variable");

        assertEquals(
                List.of(new FoundSetting.Value("NO_RING", "variable")),
                ExternalSetting.ofVariable("NO_RING", HANDLER).findIn(environment).values()
        );
    }

    // -------------------------------------------------------------------------
    // findIn
    // -------------------------------------------------------------------------

    @Test
    void givenPropertyAndVariable_whenFindIn_thenPropertyFirst() {

        environment.properties().put("ring", "Frodo");
        environment.variables().put("RING", "Sam");

        assertEquals(
                List.of(new FoundSetting.Value("ring", "Frodo"), new FoundSetting.Value("RING", "Sam")),
                ExternalSetting.of("ring", HANDLER).findIn(environment).values()
        );
    }

    @Test
    void givenNothingSet_whenFindIn_thenNoValues() {
        assertEquals(List.of(), ExternalSetting.of("ring", HANDLER).findIn(environment).values());
    }

    @Test
    void givenHandler_whenFindIn_thenHandlerKept() {
        assertSame(HANDLER, ExternalSetting.of("ring", HANDLER).findIn(environment).handler());
    }
}
