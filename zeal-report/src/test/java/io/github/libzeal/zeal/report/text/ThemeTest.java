package io.github.libzeal.zeal.report.text;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.report.ReportConfiguration;
import io.github.libzeal.zeal.report.TextReportConfiguration;
import io.github.libzeal.zeal.report.text.block.Colors;
import io.github.libzeal.zeal.report.text.block.Role;
import io.github.libzeal.zeal.report.text.block.Symbols;
import org.junit.jupiter.api.Test;

import static io.github.libzeal.zeal.report.test.NamedExpressions.t;
import static org.junit.jupiter.api.Assertions.*;

class ThemeTest {

    private static String formatted(final Theme theme, final ReportConfiguration output) {

        final Evaluation evaluation = t("t").evaluate(EvaluationConfiguration.defaults());

        return new TextFormatter(theme).format(evaluation, output).text();
    }

    @Test
    void givenTheme_whenFormat_thenColorSettingDecidesWhichPartsAreUsed() {

        final Theme theme = new HeadingTheme();
        final ReportConfiguration output = ReportConfiguration.defaults();

        assertTrue(formatted(theme, output).contains("\n* Evaluation\n"));
        assertTrue(formatted(theme, output.withText(text -> text.withColorOn())).contains("\n<> ><Evaluation>\n"));
    }

    @Test
    void givenThemeWithoutOverrides_whenFormat_thenSameAsDefault() {

        final Theme theme = new Theme() {};
        final ReportConfiguration plain = ReportConfiguration.defaults();
        final ReportConfiguration color = plain.withText(text -> text.withColorOn());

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
        final ReportConfiguration output = ReportConfiguration.defaults();

        assertEquals(formatted(Theme.defaults(), output), formatted(theme, output));
    }

    @Test
    void givenColorSetting_whenSymbolsForAndColorsFor_thenMatchingPartsOfTheme() {

        final Theme theme = Theme.defaults();
        final TextReportConfiguration plain = TextReportConfiguration.defaults();
        final TextReportConfiguration color = plain.withColorOn();

        assertEquals("[-", theme.symbolsFor(plain).around(Role.REMOVED).opening());
        assertSame(Colors.none(), theme.colorsFor(plain));
        assertSame(theme.colorSymbols(), theme.symbolsFor(color));
        assertSame(theme.colors(), theme.colorsFor(color));
    }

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
