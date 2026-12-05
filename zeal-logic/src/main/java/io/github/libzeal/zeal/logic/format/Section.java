package io.github.libzeal.zeal.logic.format;

import java.util.List;

sealed interface Section permits Summary, RootCauses, Tree {

    List<String> lines();
}
