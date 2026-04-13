package com.filemanager.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * CommandParser类的单元测试
 */
class CommandParserTest {

    private CommandParser parser;

    @BeforeEach
    void setUp() {
        parser = new CommandParser();
    }

    @Test
    void testParseListCommand() {
        Command command = parser.parse("list");
        assertEquals(CommandType.LIST, command.getType());
        assertEquals(0, command.getArguments().length);
    }

    @Test
    void testParseListCommandWithPath() {
        Command command = parser.parse("list /home/user");
        assertEquals(CommandType.LIST, command.getType());
        assertEquals(1, command.getArguments().length);
        assertEquals("/home/user", command.getArguments()[0]);
    }

    @Test
    void testParseInfoCommand() {
        Command command = parser.parse("info /path/to/file.txt");
        assertEquals(CommandType.INFO, command.getType());
        assertEquals(1, command.getArguments().length);
        assertEquals("/path/to/file.txt", command.getArguments()[0]);
    }

    @Test
    void testParseCopyCommand() {
        Command command = parser.parse("copy /source/file.txt /dest/file.txt");
        assertEquals(CommandType.COPY, command.getType());
        assertEquals(2, command.getArguments().length);
        assertEquals("/source/file.txt", command.getArguments()[0]);
        assertEquals("/dest/file.txt", command.getArguments()[1]);
    }

    @Test
    void testParseMoveCommand() {
        Command command = parser.parse("move /source/file.txt /dest/file.txt");
        assertEquals(CommandType.MOVE, command.getType());
        assertEquals(2, command.getArguments().length);
        assertEquals("/source/file.txt", command.getArguments()[0]);
        assertEquals("/dest/file.txt", command.getArguments()[1]);
    }

    @Test
    void testParseDeleteCommand() {
        Command command = parser.parse("delete /path/to/file.txt");
        assertEquals(CommandType.DELETE, command.getType());
        assertEquals(1, command.getArguments().length);
        assertEquals("/path/to/file.txt", command.getArguments()[0]);
    }

    @Test
    void testParseMkdirCommand() {
        Command command = parser.parse("mkdir /path/to/newdir");
        assertEquals(CommandType.MKDIR, command.getType());
        assertEquals(1, command.getArguments().length);
        assertEquals("/path/to/newdir", command.getArguments()[0]);
    }

    @Test
    void testParseCommandWithMultipleSpaces() {
        Command command = parser.parse("list   /home/user   /another/path");
        assertEquals(CommandType.LIST, command.getType());
        assertEquals(2, command.getArguments().length);
        assertEquals("/home/user", command.getArguments()[0]);
        assertEquals("/another/path", command.getArguments()[1]);
    }

    @Test
    void testParseCommandWithLeadingAndTrailingSpaces() {
        Command command = parser.parse("  list /home/user  ");
        assertEquals(CommandType.LIST, command.getType());
        assertEquals(1, command.getArguments().length);
        assertEquals("/home/user", command.getArguments()[0]);
    }

    @Test
    void testParseCommandCaseInsensitive() {
        Command command1 = parser.parse("LIST /home");
        assertEquals(CommandType.LIST, command1.getType());

        Command command2 = parser.parse("List /home");
        assertEquals(CommandType.LIST, command2.getType());

        Command command3 = parser.parse("lIsT /home");
        assertEquals(CommandType.LIST, command3.getType());
    }

    @Test
    void testParseNullInput() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> parser.parse(null)
        );
        assertEquals("输入不能为空", exception.getMessage());
    }

    @Test
    void testParseEmptyInput() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> parser.parse("")
        );
        assertEquals("输入不能为空", exception.getMessage());
    }

    @Test
    void testParseWhitespaceOnlyInput() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> parser.parse("   ")
        );
        assertEquals("输入不能为空", exception.getMessage());
    }

    @Test
    void testParseUnknownCommand() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> parser.parse("unknown")
        );
        assertEquals("未知命令: unknown", exception.getMessage());
    }

    @Test
    void testParseAnotherUnknownCommand() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> parser.parse("help")
        );
        assertEquals("未知命令: help", exception.getMessage());
    }

    @Test
    void testValidateArgumentsWithSufficientArgs() {
        Command command = new Command(CommandType.COPY, new String[]{"arg1", "arg2"});
        assertDoesNotThrow(() -> parser.validateArguments(command, 2));
    }

    @Test
    void testValidateArgumentsWithMoreThanExpected() {
        Command command = new Command(CommandType.COPY, new String[]{"arg1", "arg2", "arg3"});
        assertDoesNotThrow(() -> parser.validateArguments(command, 2));
    }

    @Test
    void testValidateArgumentsWithInsufficientArgs() {
        Command command = new Command(CommandType.COPY, new String[]{"arg1"});
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> parser.validateArguments(command, 2)
        );
        assertTrue(exception.getMessage().contains("需要 2 个参数"));
        assertTrue(exception.getMessage().contains("只提供了 1 个"));
    }

    @Test
    void testValidateArgumentsWithZeroArgs() {
        Command command = new Command(CommandType.LIST, new String[]{});
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> parser.validateArguments(command, 1)
        );
        assertTrue(exception.getMessage().contains("需要 1 个参数"));
        assertTrue(exception.getMessage().contains("只提供了 0 个"));
    }

    @Test
    void testValidateArgumentsWithEmptyArgsArray() {
        Command command = new Command(CommandType.INFO, new String[]{});
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> parser.validateArguments(command, 1)
        );
        assertTrue(exception.getMessage().contains("INFO"));
    }
}
