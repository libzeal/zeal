package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.format.text.TextConfiguration.RootCausesConfiguration;
import io.github.libzeal.zeal.logic.format.text.TextConfiguration.TreeConfiguration;
import org.junit.jupiter.api.Test;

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
        assertInstanceOf(GitBracketDiffFormatter.class, rootCauses.diffFormatter());
        assertEquals(10, tree.maximumChildren());
        assertEquals(200, tree.maximumLines());
        assertEquals(50, tree.maximumDepth());
        assertEquals(10, tree.maximumExpandedDepth());
        assertInstanceOf(DefaultTreeStyle.class, tree.style());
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
    void givenRootCausesWithers_whenAccessed_thenOnlyThoseSettingsChanged() {

        final DiffFormatter brackets = new GitBracketDiffFormatter(5);
        final RootCausesConfiguration configuration = DEFAULTS.rootCauses()
                .withMaximumListed(3)
                .withMaximumValueWidth(40)
                .withMaximumValueLines(2)
                .withTraceNames(4, 1)
                .withDiffFormatter(brackets);

        assertEquals(3, configuration.maximumListed());
        assertEquals(40, configuration.maximumValueWidth());
        assertEquals(2, configuration.maximumValueLines());
        assertEquals(4, configuration.maximumTraceNames());
        assertEquals(1, configuration.traceNamesPerEnd());
        assertSame(brackets, configuration.diffFormatter());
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

        assertThrows(NullPointerException.class, () -> DEFAULTS.withRootCauses((RootCausesConfiguration) null));
        assertThrows(NullPointerException.class, () -> DEFAULTS.withTree((TreeConfiguration) null));
        assertThrows(NullPointerException.class, () -> rootCauses.withDiffFormatter(null));
        assertThrows(NullPointerException.class, () -> tree.withStyle(null));
    }
}
