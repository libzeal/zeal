package io.github.libzeal.zeal.report.formatter.text.theme;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ColorsTest {

    @Test
    void whenNone_thenTextKept() {
        assertEquals("Frodo", Colors.none().color(Set.of(Role.FAILED), "Frodo"));
    }
}
