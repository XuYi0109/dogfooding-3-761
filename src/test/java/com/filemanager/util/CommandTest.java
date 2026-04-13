package com.filemanager.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Command类的单元测试
 */
class CommandTest {

    @Test
    void testConstructorWithValidArguments() {
        String[] args = {"arg1", "arg2"};
        Command command = new Command(CommandType.LIST, args);

        assertEquals(CommandType.LIST, command.getType());
        assertArrayEquals(args, command.getArguments());
    }

    @Test
    void testConstructorWithNullArguments() {
        Command command = new Command(CommandType.INFO, null);

        assertEquals(CommandType.INFO, command.getType());
        assertNotNull(command.getArguments());
        assertEquals(0, command.getArguments().length);
    }

    @Test
    void testConstructorWithEmptyArguments() {
        String[] args = {};
        Command command = new Command(CommandType.COPY, args);

        assertEquals(CommandType.COPY, command.getType());
        assertArrayEquals(args, command.getArguments());
    }

    @Test
    void testGetType() {
        Command command = new Command(CommandType.MOVE, new String[]{});
        assertEquals(CommandType.MOVE, command.getType());

        command = new Command(CommandType.DELETE, new String[]{});
        assertEquals(CommandType.DELETE, command.getType());

        command = new Command(CommandType.MKDIR, new String[]{});
        assertEquals(CommandType.MKDIR, command.getType());
    }

    @Test
    void testGetArguments() {
        String[] args1 = {"path1"};
        Command command1 = new Command(CommandType.LIST, args1);
        assertArrayEquals(args1, command1.getArguments());

        String[] args2 = {"source", "destination"};
        Command command2 = new Command(CommandType.COPY, args2);
        assertArrayEquals(args2, command2.getArguments());

        String[] args3 = {"file1", "file2", "file3"};
        Command command3 = new Command(CommandType.DELETE, args3);
        assertArrayEquals(args3, command3.getArguments());
    }

    @Test
    void testToString() {
        String[] args = {"arg1", "arg2"};
        Command command = new Command(CommandType.LIST, args);

        String result = command.toString();
        assertTrue(result.contains("LIST"));
        assertTrue(result.contains("arg1"));
        assertTrue(result.contains("arg2"));
    }

    @Test
    void testToStringWithEmptyArguments() {
        Command command = new Command(CommandType.INFO, new String[]{});

        String result = command.toString();
        assertTrue(result.contains("INFO"));
        assertTrue(result.contains("[]"));
    }

    @Test
    void testToStringWithNullArgumentsHandled() {
        Command command = new Command(CommandType.COPY, null);

        String result = command.toString();
        assertTrue(result.contains("COPY"));
        assertTrue(result.contains("[]"));
    }
}
