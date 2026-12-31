package io.github.libzeal.zeal.config;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExternalSettingsTest {

    private static final ExternalSetting<String> BEARER = ExternalSetting.of(
            "ring.bearer.first-name",
            (configuration, value) -> {

                if (value.equals("Sauron")) {
                    throw new IllegalArgumentException("Not a hobbit");
                }

                return configuration + value;
            }
    );

    private final TestEnvironment environment = new TestEnvironment();

    private String applyTo(final String code) {
        return ExternalSettings.read(List.of(BEARER), environment).applyTo(code);
    }

    // -------------------------------------------------------------------------
    // apply
    // -------------------------------------------------------------------------

    @Test
    void givenNothingSet_whenApply_thenCodeUnchanged() {

        final String code = "Bearer: ";

        assertSame(code, applyTo(code));
        assertEquals(List.of(), environment.warnings());
    }

    @Test
    void givenVariable_whenApply_thenNameIsUppercaseWithUnderscores() {

        environment.variables().put("RING_BEARER_FIRST_NAME", "Sam");

        assertEquals("Bearer: Sam", applyTo("Bearer: "));
    }

    @Test
    void givenPropertyAndVariable_whenApply_thenOnlyPropertyApplied() {

        environment.properties().put("ring.bearer.first-name", "Frodo");
        environment.variables().put("RING_BEARER_FIRST_NAME", "Sam");

        assertEquals("Bearer: Frodo", applyTo("Bearer: "));
    }

    @Test
    void givenEmptyProperty_whenApply_thenStillSet() {

        environment.properties().put("ring.bearer.first-name", "");
        environment.variables().put("RING_BEARER_FIRST_NAME", "Sam");

        assertEquals("Bearer: ", applyTo("Bearer: "));
    }

    @Test
    void givenInvalidProperty_whenApply_thenVariableAppliedWithWarning() {

        environment.properties().put("ring.bearer.first-name", "Sauron");
        environment.variables().put("RING_BEARER_FIRST_NAME", "Sam");

        assertEquals("Bearer: Sam", applyTo("Bearer: "));
        assertEquals(List.of("Ignoring ring.bearer.first-name: Not a hobbit"), environment.warnings());
    }

    @Test
    void givenBothInvalid_whenApplyTwice_thenCodeUnchangedAndEachWarnedOnce() {

        environment.properties().put("ring.bearer.first-name", "Sauron");
        environment.variables().put("RING_BEARER_FIRST_NAME", "Sauron");

        final ExternalSettings<String> settings = ExternalSettings.read(List.of(BEARER), environment);

        assertEquals("Bearer: ", settings.applyTo("Bearer: "));
        assertEquals("Ring-bearer: ", settings.applyTo("Ring-bearer: "));
        assertEquals(
                List.of(
                        "Ignoring ring.bearer.first-name: Not a hobbit",
                        "Ignoring RING_BEARER_FIRST_NAME: Not a hobbit"
                ),
                environment.warnings()
        );
    }

    @Test
    void givenSettingOfVariable_whenApply_thenPropertyIgnored() {

        environment.properties().put("NO_RING", "property");
        environment.variables().put("NO_RING", "variable");

        final ExternalSetting<String> setting = ExternalSetting.ofVariable("NO_RING", String::concat);

        assertEquals("From variable", ExternalSettings.read(List.of(setting), environment).applyTo("From "));
    }

    @Test
    void givenSeveralSettings_whenApply_thenAppliedInOrder() {

        environment.properties().put("first", "Frodo");
        environment.properties().put("second", "Sam");

        final List<ExternalSetting<String>> settings = List.of(
                ExternalSetting.of("second", String::concat),
                ExternalSetting.of("first", String::concat)
        );

        assertEquals("SamFrodo", ExternalSettings.read(settings, environment).applyTo(""));
    }

    @Test
    void givenValueChangedAfterRead_whenApply_thenFirstValueUsed() {

        environment.properties().put("ring.bearer.first-name", "Frodo");

        final ExternalSettings<String> settings = ExternalSettings.read(List.of(BEARER), environment);

        environment.properties().put("ring.bearer.first-name", "Sam");

        assertEquals("Frodo", settings.applyTo(""));
    }

    @Test
    void givenHandlerWithBug_whenApply_thenNotTreatedAsInvalidValue() {

        environment.properties().put("ring", "Frodo");

        final ExternalSettings<String> returnsNull = ExternalSettings.read(
                List.of(ExternalSetting.of("ring", (configuration, value) -> null)), environment
        );
        final ExternalSettings<String> fails = ExternalSettings.read(
                List.of(ExternalSetting.of("ring", (configuration, value) -> {
                    throw new IllegalStateException();
                })),
                environment
        );

        assertThrows(NullPointerException.class, () -> returnsNull.applyTo(""));
        assertThrows(IllegalStateException.class, () -> fails.applyTo(""));
    }

    // -------------------------------------------------------------------------
    // read
    // -------------------------------------------------------------------------

    @Test
    void givenSystemEnvironment_whenRead_thenJvmPropertyUsed() {

        final String property = "zeal.test.external.settings";

        System.setProperty(property, "Frodo");

        try {
            assertEquals(
                    "Frodo",
                    ExternalSettings.read(List.of(ExternalSetting.of(property, String::concat))).applyTo("")
            );
        }
        finally {
            System.clearProperty(property);
        }
    }

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNull_whenCreate_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> ExternalSetting.of(null, String::concat));
        assertThrows(NullPointerException.class, () -> ExternalSetting.of("ring", null));
        assertThrows(NullPointerException.class, () -> ExternalSetting.ofVariable(null, String::concat));
        assertThrows(NullPointerException.class, () -> ExternalSettings.read(null, environment));
        assertThrows(NullPointerException.class, () -> ExternalSettings.read(List.of(BEARER), null));
        assertThrows(NullPointerException.class, () -> applyTo(null));
    }
}
