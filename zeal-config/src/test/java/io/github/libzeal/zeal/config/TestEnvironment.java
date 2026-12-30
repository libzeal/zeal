package io.github.libzeal.zeal.config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

record TestEnvironment(
        Map<String, String> properties,
        Map<String, String> variables,
        List<String> warnings
) implements Environment {

    TestEnvironment() {
        this(new HashMap<>(), new HashMap<>(), new ArrayList<>());
    }

    @Override
    public String property(final String name) {
        return properties.get(name);
    }

    @Override
    public String variable(final String name) {
        return variables.get(name);
    }

    @Override
    public void warn(final String warning) {
        warnings.add(warning);
    }
}
