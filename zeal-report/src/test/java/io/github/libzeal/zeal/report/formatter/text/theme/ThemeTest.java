package io.github.libzeal.zeal.report.formatter.text.theme;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.report.formatter.FormatConfiguration;
import io.github.libzeal.zeal.report.formatter.text.TextFormatter;
import org.junit.jupiter.api.Test;

import static io.github.libzeal.zeal.report.test.NamedExpressions.t;
import static org.junit.jupiter.api.Assertions.*;

class ThemeTest {

    private static String formatted(final Theme theme, final FormatConfiguration output) {

        final Evaluation evaluation = t("t").evaluate(EvaluationConfiguration.defaults());

        return new TextFormatter(theme).format(evaluation, output).text();
    }

    // -------------------------------------------------------------------------
    // symbolsFor and colorsFor
    // -------------------------------------------------------------------------

    @Test
    void givenTheme_whenFormat_thenColorSettingDecidesWhichPartsAreUsed() {

        final Theme theme = new HeadingTheme();
        final FormatConfiguration output = FormatConfiguration.defaults();

        assertTrue(formatted(theme, output).contains("\n* Evaluation\n"));
        assertTrue(formatted(theme, output.withColorOn()).contains("\n<> ><Evaluation>\n"));
    }

    @Test
    void givenThemeWithoutOverrides_whenFormat_thenSameAsDefault() {

        final Theme theme = new Theme() {};
        final FormatConfiguration plain = FormatConfiguration.defaults();
        final FormatConfiguration color = plain.withColorOn();

        assertEquals(formatted(Theme.defaults(), plain), formatted(theme, plain));
        assertEquals(formatted(Theme.defaults(), color), formatted(theme, color));
    }

    @Test
    void givenThemeWithOnlyColors_whenColorOff_thenDefaultSymbolsWithoutColors() {

        final Theme theme = new Theme() {

            @Override
            public Colors colors() {
                return (roles, text) -> "<" + text + ">";
            }
        };
        final FormatConfiguration output = FormatConfiguration.defaults();

        assertEquals(formatted(Theme.defaults(), output), formatted(theme, output));
    }

    // -------------------------------------------------------------------------
    // symbolsFor
    // -------------------------------------------------------------------------

    @Test
    void givenColorOff_whenSymbolsFor_thenSymbolsOfTheme() {
    
        final Theme theme = Theme.defaults();

        assertSame(theme.plainSymbols(), theme.symbolsFor(FormatConfiguration.defaults()));
    }

    @Test
    void givenColorOn_whenSymbolsFor_thenColorSymbolsOfTheme() {

        final Theme theme = Theme.defaults();

        assertSame(theme.colorSymbols(), theme.symbolsFor(FormatConfiguration.defaults().withColorOn()));
    }

    // -------------------------------------------------------------------------
    // colorsFor
    // -------------------------------------------------------------------------

    @Test
    void givenColorOff_whenColorsFor_thenNoColors() {
        assertSame(Colors.none(), Theme.defaults().colorsFor(FormatConfiguration.defaults()));
    }

    @Test
    void givenColorOn_whenColorsFor_thenColorsOfTheme() {

        final Theme theme = Theme.defaults();

        assertSame(theme.colors(), theme.colorsFor(FormatConfiguration.defaults().withColorOn()));
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static final class HeadingTheme implements Theme {

        @Override
        public Symbols plainSymbols() {
            return role -> role == Role.HEADING ? new Symbols.Pair("* ", "") : Symbols.Pair.NONE;
        }

        @Override
        public Symbols colorSymbols() {
            return role -> role == Role.HEADING ? new Symbols.Pair("> ", "") : Symbols.Pair.NONE;
        }

        @Override
        public Colors colors() {
            return (roles, text) -> roles.contains(Role.HEADING) ? "<" + text + ">" : text;
        }
    }
}
