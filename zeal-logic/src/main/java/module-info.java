import org.jspecify.annotations.NullMarked;

/**
 * The logic module that contains the logical constructed used by the rest of
 * Zeal, including expressions, operators, and conditions. This logic is
 * intended for use as both a standalone logic library and the foundation for
 * the other Zeal modules, such as the assertion methods and value types.
 *
 * @author Justin Albano
 */
@NullMarked
module zeal.logic {

    requires static transitive org.jspecify;
    exports io.github.libzeal.zeal.logic;
    exports io.github.libzeal.zeal.logic.config;
    exports io.github.libzeal.zeal.logic.evaluation;
    exports io.github.libzeal.zeal.logic.describe;
    exports io.github.libzeal.zeal.logic.format;
    exports io.github.libzeal.zeal.logic.format.text;
    exports io.github.libzeal.zeal.logic.format.text.layout;
    exports io.github.libzeal.zeal.logic.operator;
    exports io.github.libzeal.zeal.logic.unary;

}