package io.github.libzeal.zeal.config;

import java.util.List;

record FoundSetting<C>(SettingsHandler<C> handler, List<Value> values) {

    record Value(String name, String text) {
    }
}
