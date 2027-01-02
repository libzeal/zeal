package io.github.libzeal.zeal.values.core;

import io.github.libzeal.zeal.values.core.test.MockEnum;

@SuppressWarnings("java:S2187")
class EnumValueTest extends BaseEnumValueTest<MockEnum> {

    @Override
    protected EnumValue<MockEnum> expression(MockEnum value) {
        return new EnumValue<>(value);
    }

    @Override
    protected MockEnum nonNullValueA() {
        return MockEnum.YES;
    }

    @Override
    protected MockEnum nonNullValueB() {
        return MockEnum.NO;
    }
}
