package com.filemanager.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CommandTest {

    @Test
    void testConstructorWithArguments() {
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
    void testToString() {
        String[] args = {"/path"};
        Command command = new Command(CommandType.LIST, args);
        String toString = command.toString();

        assertNotNull(toString);
        assertTrue(toString.contains("LIST"));
        assertTrue(toString.contains("/path"));
    }
}
