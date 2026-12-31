package io.github.libzeal.zeal.report.formatter.text.theme;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NoColorsTest {

    @Test
    void givenRoles_whenColor_thenTextKept() {
        assertEquals("Frodo", NoColors.INSTANCE.color(Set.of(Role.FAILED, Role.DECISIVE), "Frodo"));
    }
}
