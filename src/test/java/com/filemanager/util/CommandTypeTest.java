package com.filemanager.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * CommandType枚举的单元测试
 */
class CommandTypeTest {

    @Test
    void testCommandTypeValues() {
        CommandType[] expectedValues = {
            CommandType.LIST,
            CommandType.INFO,
            CommandType.COPY,
            CommandType.MOVE,
            CommandType.DELETE,
            CommandType.MKDIR
        };

        CommandType[] actualValues = CommandType.values();

        assertEquals(expectedValues.length, actualValues.length);
        for (int i = 0; i < expectedValues.length; i++) {
            assertEquals(expectedValues[i], actualValues[i]);
        }
    }

    @Test
    void testCommandTypeValueOf() {
        assertEquals(CommandType.LIST, CommandType.valueOf("LIST"));
        assertEquals(CommandType.INFO, CommandType.valueOf("INFO"));
        assertEquals(CommandType.COPY, CommandType.valueOf("COPY"));
        assertEquals(CommandType.MOVE, CommandType.valueOf("MOVE"));
        assertEquals(CommandType.DELETE, CommandType.valueOf("DELETE"));
        assertEquals(CommandType.MKDIR, CommandType.valueOf("MKDIR"));
    }

    @Test
    void testCommandTypeOrdinal() {
        assertEquals(0, CommandType.LIST.ordinal());
        assertEquals(1, CommandType.INFO.ordinal());
        assertEquals(2, CommandType.COPY.ordinal());
        assertEquals(3, CommandType.MOVE.ordinal());
        assertEquals(4, CommandType.DELETE.ordinal());
        assertEquals(5, CommandType.MKDIR.ordinal());
    }

    @Test
    void testCommandTypeName() {
        assertEquals("LIST", CommandType.LIST.name());
        assertEquals("INFO", CommandType.INFO.name());
        assertEquals("COPY", CommandType.COPY.name());
        assertEquals("MOVE", CommandType.MOVE.name());
        assertEquals("DELETE", CommandType.DELETE.name());
        assertEquals("MKDIR", CommandType.MKDIR.name());
    }
}
