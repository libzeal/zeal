package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.config.OutputConfiguration;
import io.github.libzeal.zeal.logic.config.ZealConfiguration;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.format.text.TextConfiguration.RootCausesConfiguration;
import io.github.libzeal.zeal.logic.format.text.TextConfiguration.TreeConfiguration;
import io.github.libzeal.zeal.logic.format.text.layout.Colors;
import io.github.libzeal.zeal.logic.format.text.layout.Role;
import io.github.libzeal.zeal.logic.format.text.layout.Symbols;
import org.junit.jupiter.api.Test;

import static io.github.libzeal.zeal.logic.test.NamedExpressions.t;
import static org.junit.jupiter.api.Assertions.*;

class TextConfigurationTest {

    private static final TextConfiguration DEFAULTS = TextConfiguration.defaults();

    @Test
    void givenDefaults_whenAccessed_thenDefaultValues() {

        final RootCausesConfiguration rootCauses = DEFAULTS.rootCauses();
        final TreeConfiguration tree = DEFAULTS.tree();

        assertEquals(120, DEFAULTS.maximumLineWidth());
        assertEquals(9, rootCauses.maximumListed());
        assertEquals(100, rootCauses.maximumValueWidth());
        assertEquals(5, rootCauses.maximumValueLines());
        assertEquals(10, rootCauses.maximumTraceNames());
        assertEquals(2, rootCauses.traceNamesPerEnd());
        assertInstanceOf(SplitDiffFormatter.class, rootCauses.diffFormatter());
        assertEquals(10, tree.maximumChildren());
        assertEquals(200, tree.maximumLines());
        assertEquals(50, tree.maximumDepth());
        assertEquals(10, tree.maximumExpandedDepth());
        assertInstanceOf(DefaultTreeStyle.class, tree.style());
        assertSame(Theme.plain(), DEFAULTS.plainTheme());
        assertSame(Theme.color(), DEFAULTS.colorTheme());
    }

    @Test
    void givenWithMaximumLineWidth_whenAccessed_thenOnlyThatSettingChanged() {

        final TextConfiguration configuration = DEFAULTS.withMaximumLineWidth(80);

        assertEquals(80, configuration.maximumLineWidth());
        assertSame(DEFAULTS.rootCauses(), configuration.rootCauses());
        assertSame(DEFAULTS.tree(), configuration.tree());
        assertEquals(120, DEFAULTS.maximumLineWidth());
    }

    @Test
    void givenThemes_whenOtherSettingsChanged_thenThemesKept() {

        final Theme plain = new TestTheme("* ", Colors.none());
        final Theme color = new TestTheme("", (roles, text) -> text);
        final TextConfiguration configuration = DEFAULTS
                .withPlainTheme(plain)
                .withColorTheme(color)
                .withMaximumLineWidth(80)
                .withRootCauses(rootCauses -> rootCauses.withMaximumListed(3))
                .withTree(tree -> tree.withMaximumChildren(4));

        assertSame(plain, configuration.plainTheme());
        assertSame(color, configuration.colorTheme());
        assertEquals(80, configuration.maximumLineWidth());
        assertEquals(3, configuration.rootCauses().maximumListed());
        assertEquals(4, configuration.tree().maximumChildren());
    }

    @Test
    void givenThemes_whenFormat_thenColorSettingDecidesWhichIsUsed() {

        final TextConfiguration configuration = DEFAULTS
                .withPlainTheme(new TestTheme("* ", Colors.none()))
                .withColorTheme(new TestTheme("", (roles, text) ->
                        roles.contains(Role.HEADING) ? "<" + text + ">" : text));
        final DetailedTextEvaluationFormatter formatter = new DetailedTextEvaluationFormatter(configuration);
        final Evaluation evaluation = t("t").evaluate(ZealConfiguration.defaults());
        final OutputConfiguration output = OutputConfiguration.defaults();

        assertTrue(formatter.format(evaluation, output).contains("\n* Evaluation\n"));
        assertTrue(formatter.format(evaluation, output.withColorOn()).contains("\n<Evaluation>\n"));
    }

    private record TestTheme(String headingStart, Colors colors) implements Theme {

        @Override
        public Symbols symbols() {
            return role -> role == Role.HEADING ? new Symbols.Pair(headingStart, "") : Symbols.Pair.NONE;
        }
    }

    @Test
    void givenRootCausesWithers_whenAccessed_thenOnlyThoseSettingsChanged() {

        final DiffFormatter diffFormatter = new SplitDiffFormatter(5);
        final RootCausesConfiguration configuration = DEFAULTS.rootCauses()
                .withMaximumListed(3)
                .withMaximumValueWidth(40)
                .withMaximumValueLines(2)
                .withTraceNames(4, 1)
                .withDiffFormatter(diffFormatter);

        assertEquals(3, configuration.maximumListed());
        assertEquals(40, configuration.maximumValueWidth());
        assertEquals(2, configuration.maximumValueLines());
        assertEquals(4, configuration.maximumTraceNames());
        assertEquals(1, configuration.traceNamesPerEnd());
        assertSame(diffFormatter, configuration.diffFormatter());
        assertEquals(9, DEFAULTS.rootCauses().maximumListed());
    }

    @Test
    void givenTreeWithers_whenAccessed_thenOnlyThoseSettingsChanged() {

        final TreeStyle style = new DefaultTreeStyle(2, 5, 8);
        final TreeConfiguration configuration = DEFAULTS.tree()
                .withMaximumChildren(3)
                .withMaximumLines(50)
                .withMaximumDepth(20)
                .withMaximumExpandedDepth(4)
                .withStyle(style);

        assertEquals(3, configuration.maximumChildren());
        assertEquals(50, configuration.maximumLines());
        assertEquals(20, configuration.maximumDepth());
        assertEquals(4, configuration.maximumExpandedDepth());
        assertSame(style, configuration.style());
        assertEquals(10, DEFAULTS.tree().maximumChildren());
    }

    @Test
    void givenInvalidValues_whenWith_thenExceptionThrown() {

        final RootCausesConfiguration rootCauses = DEFAULTS.rootCauses();
        final TreeConfiguration tree = DEFAULTS.tree();

        assertThrows(IllegalArgumentException.class, () -> DEFAULTS.withMaximumLineWidth(0));
        assertThrows(IllegalArgumentException.class, () -> rootCauses.withMaximumListed(0));
        assertThrows(IllegalArgumentException.class, () -> rootCauses.withMaximumValueWidth(0));
        assertThrows(IllegalArgumentException.class, () -> rootCauses.withMaximumValueLines(0));
        assertThrows(IllegalArgumentException.class, () -> rootCauses.withTraceNames(4, 0));
        assertThrows(IllegalArgumentException.class, () -> tree.withMaximumChildren(-1));
        assertThrows(IllegalArgumentException.class, () -> tree.withMaximumLines(-1));
        assertThrows(IllegalArgumentException.class, () -> tree.withMaximumDepth(-1));
        assertThrows(IllegalArgumentException.class, () -> tree.withMaximumExpandedDepth(-1));
    }

    @Test
    void givenMaximumTraceNamesLessThanBothEnds_whenWithTraceNames_thenExceptionThrown() {

        final RootCausesConfiguration rootCauses = DEFAULTS.rootCauses();

        assertThrows(IllegalArgumentException.class, () -> rootCauses.withTraceNames(3, 2));
        assertThrows(IllegalArgumentException.class, () -> rootCauses.withTraceNames(10, Integer.MAX_VALUE));
        assertDoesNotThrow(() -> rootCauses.withTraceNames(4, 2));
    }

    @Test
    void givenChanges_whenWithRootCausesAndWithTree_thenAppliedToCurrentSettings() {

        final TextConfiguration configuration = DEFAULTS
                .withRootCauses(rootCauses -> rootCauses.withMaximumListed(3))
                .withRootCauses(rootCauses -> rootCauses.withMaximumValueLines(2))
                .withTree(tree -> tree.withMaximumChildren(4));

        assertEquals(3, configuration.rootCauses().maximumListed());
        assertEquals(2, configuration.rootCauses().maximumValueLines());
        assertEquals(4, configuration.tree().maximumChildren());
        assertEquals(DEFAULTS.maximumLineWidth(), configuration.maximumLineWidth());
    }

    @Test
    void givenChangesThatReturnNull_whenWithRootCausesAndWithTree_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> DEFAULTS.withRootCauses(rootCauses -> null));
        assertThrows(NullPointerException.class, () -> DEFAULTS.withTree(tree -> null));
    }

    @Test
    void givenNull_whenWith_thenExceptionThrown() {

        final RootCausesConfiguration rootCauses = DEFAULTS.rootCauses();
        final TreeConfiguration tree = DEFAULTS.tree();

        assertThrows(NullPointerException.class, () -> DEFAULTS.withRootCauses(null));
        assertThrows(NullPointerException.class, () -> DEFAULTS.withTree(null));
        assertThrows(NullPointerException.class, () -> rootCauses.withDiffFormatter(null));
        assertThrows(NullPointerException.class, () -> tree.withStyle(null));
    }
}
