package com.filemanager.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CommandType 枚举测试")
class CommandTypeTest {

    @Test
    @DisplayName("测试枚举值数量")
    void testEnumValuesCount() {
        CommandType[] values = CommandType.values();
        assertEquals(6, values.length);
    }

    @Test
    @DisplayName("测试LIST枚举值")
    void testListEnumValue() {
        assertEquals("LIST", CommandType.LIST.name());
    }

    @Test
    @DisplayName("测试INFO枚举值")
    void testInfoEnumValue() {
        assertEquals("INFO", CommandType.INFO.name());
    }

    @Test
    @DisplayName("测试COPY枚举值")
    void testCopyEnumValue() {
        assertEquals("COPY", CommandType.COPY.name());
    }

    @Test
    @DisplayName("测试MOVE枚举值")
    void testMoveEnumValue() {
        assertEquals("MOVE", CommandType.MOVE.name());
    }

    @Test
    @DisplayName("测试DELETE枚举值")
    void testDeleteEnumValue() {
        assertEquals("DELETE", CommandType.DELETE.name());
    }

    @Test
    @DisplayName("测试MKDIR枚举值")
    void testMkdirEnumValue() {
        assertEquals("MKDIR", CommandType.MKDIR.name());
    }

    @Test
    @DisplayName("测试valueOf方法")
    void testValueOf() {
        assertEquals(CommandType.LIST, CommandType.valueOf("LIST"));
        assertEquals(CommandType.INFO, CommandType.valueOf("INFO"));
        assertEquals(CommandType.COPY, CommandType.valueOf("COPY"));
        assertEquals(CommandType.MOVE, CommandType.valueOf("MOVE"));
        assertEquals(CommandType.DELETE, CommandType.valueOf("DELETE"));
        assertEquals(CommandType.MKDIR, CommandType.valueOf("MKDIR"));
    }

    @Test
    @DisplayName("测试无效枚举值抛出异常")
    void testInvalidValueOf() {
        assertThrows(IllegalArgumentException.class, () -> {
            CommandType.valueOf("INVALID");
        });
    }

    @Test
    @DisplayName("测试枚举序号")
    void testEnumOrdinal() {
        assertEquals(0, CommandType.LIST.ordinal());
        assertEquals(1, CommandType.INFO.ordinal());
        assertEquals(2, CommandType.COPY.ordinal());
        assertEquals(3, CommandType.MOVE.ordinal());
        assertEquals(4, CommandType.DELETE.ordinal());
        assertEquals(5, CommandType.MKDIR.ordinal());
    }
}
