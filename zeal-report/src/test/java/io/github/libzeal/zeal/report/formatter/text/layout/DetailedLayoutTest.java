package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.report.formatter.text.layout.DetailedLayout.RootCausesConfiguration;
import io.github.libzeal.zeal.report.formatter.text.layout.DetailedLayout.TreeConfiguration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DetailedLayoutTest {

    private static final DetailedLayout DEFAULTS = DetailedLayout.defaults();

    // -------------------------------------------------------------------------
    // Settings
    // -------------------------------------------------------------------------

    @Test
    void givenDefaults_whenAccessed_thenDefaultValues() {

        final RootCausesConfiguration rootCauses = DEFAULTS.rootCauses();
        final TreeConfiguration tree = DEFAULTS.tree();

        assertEquals(9, rootCauses.maximumListed());
        assertEquals(100, rootCauses.maximumValueWidth());
        assertEquals(5, rootCauses.maximumValueLines());
        assertEquals(10, rootCauses.maximumTraceNames());
        assertEquals(2, rootCauses.traceNamesPerEnd());
        assertInstanceOf(SplitDiffFormatter.class, rootCauses.diffFormatter());
        assertEquals(10, tree.maximumChildren());
        assertEquals(100, tree.maximumRootCauses());
        assertEquals(200, tree.maximumLines());
        assertEquals(50, tree.maximumDepth());
        assertEquals(10, tree.maximumExpandedDepth());
        assertInstanceOf(DefaultTreeStyle.class, tree.style());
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
                .withMaximumRootCauses(7)
                .withMaximumChildren(3)
                .withMaximumLines(50)
                .withMaximumDepth(20)
                .withMaximumExpandedDepth(4)
                .withStyle(style);

        assertEquals(3, configuration.maximumChildren());
        assertEquals(7, configuration.maximumRootCauses());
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

        assertThrows(IllegalArgumentException.class, () -> rootCauses.withMaximumListed(0));
        assertThrows(IllegalArgumentException.class, () -> rootCauses.withMaximumValueWidth(0));
        assertThrows(IllegalArgumentException.class, () -> rootCauses.withMaximumValueLines(0));
        assertThrows(IllegalArgumentException.class, () -> rootCauses.withTraceNames(4, 0));
        assertThrows(IllegalArgumentException.class, () -> tree.withMaximumRootCauses(0));
        assertThrows(IllegalArgumentException.class, () -> tree.withMaximumChildren(-1));
        assertThrows(IllegalArgumentException.class, () -> tree.withMaximumLines(-1));
        assertThrows(IllegalArgumentException.class, () -> tree.withMaximumDepth(-1));
        assertThrows(IllegalArgumentException.class, () -> tree.withMaximumExpandedDepth(-1));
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

    // -------------------------------------------------------------------------
    // withTraceNames
    // -------------------------------------------------------------------------

    @Test
    void givenMaximumTraceNamesLessThanBothEnds_whenWithTraceNames_thenExceptionThrown() {

        final RootCausesConfiguration rootCauses = DEFAULTS.rootCauses();

        assertThrows(IllegalArgumentException.class, () -> rootCauses.withTraceNames(3, 2));
        assertThrows(IllegalArgumentException.class, () -> rootCauses.withTraceNames(10, Integer.MAX_VALUE));
        assertDoesNotThrow(() -> rootCauses.withTraceNames(4, 2));
    }

    // -------------------------------------------------------------------------
    // withRootCauses
    // -------------------------------------------------------------------------

    @Test
    void givenChanges_whenWithRootCauses_thenAppliedToCurrentSettings() {

        final RootCausesConfiguration rootCauses = DEFAULTS
                .withRootCauses(settings -> settings.withMaximumListed(3))
                .withRootCauses(settings -> settings.withMaximumValueLines(2))
                .rootCauses();

        assertEquals(3, rootCauses.maximumListed());
        assertEquals(2, rootCauses.maximumValueLines());
    }

    @Test
    void givenChangeThatReturnsNull_whenWithRootCauses_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> DEFAULTS.withRootCauses(rootCauses -> null));
    }

    // -------------------------------------------------------------------------
    // withTree
    // -------------------------------------------------------------------------

    @Test
    void givenChanges_whenWithTree_thenAppliedToCurrentSettings() {

        final TreeConfiguration tree = DEFAULTS
                .withTree(settings -> settings.withMaximumChildren(4))
                .withTree(settings -> settings.withMaximumDepth(3))
                .tree();

        assertEquals(4, tree.maximumChildren());
        assertEquals(3, tree.maximumDepth());
    }

    @Test
    void givenChangeThatReturnsNull_whenWithTree_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> DEFAULTS.withTree(tree -> null));
    }
}
