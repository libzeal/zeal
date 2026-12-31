package io.github.libzeal.zeal.report.formatter.text.theme;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PaletteTest {

    private static final Palette DEFAULTS = Palette.defaults();
    private static final Style YELLOW = Style.color("33").withMuted("38;5;136");

    private static String colored(final Palette palette, final Role... roles) {
        return palette.color(Set.of(roles), "Frodo").replace("\u001B", "ESC");
    }

    // -------------------------------------------------------------------------
    // color
    // -------------------------------------------------------------------------

    @Test
    void givenChangedRole_whenColor_thenCombinedWithOtherRoles() {

        final Palette palette = DEFAULTS.with(Role.FAILED, YELLOW);

        assertEquals("ESC[33mFrodoESC[0m", colored(palette, Role.FAILED));
        assertEquals("ESC[1;33mFrodoESC[0m", colored(palette, Role.FAILED, Role.DECISIVE));
        assertEquals("ESC[38;5;136mFrodoESC[0m", colored(palette, Role.FAILED, Role.NONCONTRIBUTOR));
    }

    @Test
    void givenChangedRole_whenColor_thenOtherRolesAndDefaultsKept() {

        final Palette palette = DEFAULTS.with(Role.FAILED, YELLOW);

        for (final Role role : Role.values()) {
            if (role != Role.FAILED) {
                assertEquals(colored(DEFAULTS, role), colored(palette, role));
            }
        }

        assertEquals("ESC[31mFrodoESC[0m", colored(DEFAULTS, Role.FAILED));
    }

    @Test
    void givenNoStyle_whenColor_thenNoCodes() {
        assertEquals("Frodo", colored(DEFAULTS.with(Role.FAILED, Style.none()), Role.FAILED));
    }

    @Test
    void givenCombinedStyle_whenColor_thenAllPartsUsed() {

        final Palette palette = DEFAULTS
                .with(Role.LABEL, YELLOW.with(Style.bold()))
                .with(Role.CAPTION, Style.bold().with(Style.muted()).with(YELLOW));

        assertEquals("ESC[1;33mFrodoESC[0m", colored(palette, Role.LABEL));
        assertEquals("ESC[1;38;5;136mFrodoESC[0m", colored(palette, Role.CAPTION));
    }

    // -------------------------------------------------------------------------
    // Style.muted
    // -------------------------------------------------------------------------

    @Test
    void givenColorWithoutMutedVersion_whenMuted_thenSameColor() {

        final Palette palette = DEFAULTS.with(Role.FAILED, Style.color("33"));

        assertEquals("ESC[33mFrodoESC[0m", colored(palette, Role.FAILED, Role.NONCONTRIBUTOR));
    }

    @Test
    void givenStyleWithoutColor_whenWithMuted_thenExceptionThrown() {

        final Style bold = Style.bold();

        assertThrows(IllegalStateException.class, () -> bold.withMuted("33"));
    }

    // -------------------------------------------------------------------------
    // Style.color
    // -------------------------------------------------------------------------

    @ParameterizedTest
    @ValueSource(strings = {"", "yellow", "\u001B[33m", "33m", "33;", ";33", "38;;5"})
    void givenInvalidCode_whenCreateStyle_thenExceptionThrown(final String code) {
        assertThrows(IllegalArgumentException.class, () -> Style.color(code));
        assertThrows(IllegalArgumentException.class, () -> YELLOW.withMuted(code));
    }

    @Test
    @SuppressWarnings("DataFlowIssue")
    void givenNull_whenCreate_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Style.color(null));
        assertThrows(NullPointerException.class, () -> YELLOW.withMuted(null));
        assertThrows(NullPointerException.class, () -> YELLOW.with(null));
        assertThrows(NullPointerException.class, () -> DEFAULTS.with(null, YELLOW));
        assertThrows(NullPointerException.class, () -> DEFAULTS.with(Role.FAILED, null));
    }
}
