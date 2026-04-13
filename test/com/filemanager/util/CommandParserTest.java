package com.filemanager.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class CommandParserTest {

    private CommandParser parser;

    @BeforeEach
    void setUp() {
        parser = new CommandParser();
    }

    @Test
    void testParseNullInput() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> parser.parse(null));
        assertEquals("输入不能为空", exception.getMessage());
    }

    @Test
    void testParseEmptyInput() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> parser.parse("   "));
        assertEquals("输入不能为空", exception.getMessage());
    }

    @ParameterizedTest
    @CsvSource({
            "list, LIST",
            "info, INFO",
            "copy, COPY",
            "move, MOVE",
            "delete, DELETE",
            "mkdir, MKDIR",
            "LIST, LIST",
            "Info, INFO"
    })
    void testParseValidCommands(String input, CommandType expectedType) {
        Command command = parser.parse(input);
        assertEquals(expectedType, command.getType());
        assertEquals(0, command.getArguments().length);
    }

    @Test
    void testParseCommandWithArguments() {
        Command command = parser.parse("copy /source /target");

        assertEquals(CommandType.COPY, command.getType());
        assertEquals(2, command.getArguments().length);
        assertEquals("/source", command.getArguments()[0]);
        assertEquals("/target", command.getArguments()[1]);
    }

    @Test
    void testParseUnknownCommand() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> parser.parse("unknown"));
        assertTrue(exception.getMessage().contains("未知命令"));
    }

    @Test
    void testValidateArgumentsSuccess() {
        Command command = new Command(CommandType.COPY, new String[]{"src", "dst"});
        assertDoesNotThrow(() -> parser.validateArguments(command, 2));
    }

    @Test
    void testValidateArgumentsMoreThanExpected() {
        Command command = new Command(CommandType.COPY, new String[]{"src", "dst", "extra"});
        assertDoesNotThrow(() -> parser.validateArguments(command, 2));
    }

    @Test
    void testValidateArgumentsFailure() {
        Command command = new Command(CommandType.COPY, new String[]{"src"});
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> parser.validateArguments(command, 2));
        assertTrue(exception.getMessage().contains("需要 2 个参数"));
    }
}
