package io.github.libzeal.zeal.logic.describe;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TypeNamesTest {

    @Test
    void givenListSetOrMap_whenOf_thenNameOfInterface() {
        assertEquals("List", TypeNames.of(LinkedList.class));
        assertEquals("Set", TypeNames.of(LinkedHashSet.class));
        assertEquals("Map", TypeNames.of(HashMap.class));
    }

    @Test
    void givenOtherType_whenOf_thenSimpleName() {
        assertEquals("Integer", TypeNames.of(Integer.class));
        assertEquals("int[]", TypeNames.of(int[].class));
    }

    @Test
    void givenAnonymousType_whenOf_thenFullName() {

        final Object anonymous = new Object() { };

        assertEquals(anonymous.getClass().getName(), TypeNames.of(anonymous.getClass()));
    }
}
