package com.filemanager.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CommandParser 测试类")
class CommandParserTest {

    private final CommandParser parser = new CommandParser();

    @Test
    @DisplayName("测试解析list命令")
    void testParseListCommand() {
        Command command = parser.parse("list");
        assertEquals(CommandType.LIST, command.getType());
        assertEquals(0, command.getArguments().length);
    }

    @Test
    @DisplayName("测试解析list命令带参数")
    void testParseListCommandWithArg() {
        Command command = parser.parse("list /home/user");
        assertEquals(CommandType.LIST, command.getType());
        assertEquals(1, command.getArguments().length);
        assertEquals("/home/user", command.getArguments()[0]);
    }

    @Test
    @DisplayName("测试解析info命令")
    void testParseInfoCommand() {
        Command command = parser.parse("info test.txt");
        assertEquals(CommandType.INFO, command.getType());
        assertEquals(1, command.getArguments().length);
        assertEquals("test.txt", command.getArguments()[0]);
    }

    @Test
    @DisplayName("测试解析copy命令")
    void testParseCopyCommand() {
        Command command = parser.parse("copy source.txt dest.txt");
        assertEquals(CommandType.COPY, command.getType());
        assertEquals(2, command.getArguments().length);
        assertEquals("source.txt", command.getArguments()[0]);
        assertEquals("dest.txt", command.getArguments()[1]);
    }

    @Test
    @DisplayName("测试解析move命令")
    void testParseMoveCommand() {
        Command command = parser.parse("move old.txt new.txt");
        assertEquals(CommandType.MOVE, command.getType());
        assertEquals(2, command.getArguments().length);
        assertEquals("old.txt", command.getArguments()[0]);
        assertEquals("new.txt", command.getArguments()[1]);
    }

    @Test
    @DisplayName("测试解析delete命令")
    void testParseDeleteCommand() {
        Command command = parser.parse("delete file.txt");
        assertEquals(CommandType.DELETE, command.getType());
        assertEquals(1, command.getArguments().length);
        assertEquals("file.txt", command.getArguments()[0]);
    }

    @Test
    @DisplayName("测试解析mkdir命令")
    void testParseMkdirCommand() {
        Command command = parser.parse("mkdir newdir");
        assertEquals(CommandType.MKDIR, command.getType());
        assertEquals(1, command.getArguments().length);
        assertEquals("newdir", command.getArguments()[0]);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "\t", "\n"})
    @DisplayName("测试空输入抛出异常")
    void testParseEmptyInput(String input) {
        assertThrows(IllegalArgumentException.class, () -> {
            parser.parse(input);
        });
    }

    @Test
    @DisplayName("测试未知命令抛出异常")
    void testParseUnknownCommand() {
        assertThrows(IllegalArgumentException.class, () -> {
            parser.parse("unknown");
        });
    }

    @Test
    @DisplayName("测试命令大小写不敏感")
    void testParseCommandCaseInsensitive() {
        Command command1 = parser.parse("LIST");
        Command command2 = parser.parse("List");
        Command command3 = parser.parse("LiSt");
        
        assertEquals(CommandType.LIST, command1.getType());
        assertEquals(CommandType.LIST, command2.getType());
        assertEquals(CommandType.LIST, command3.getType());
    }

    @Test
    @DisplayName("测试命令带多余空格")
    void testParseCommandWithExtraSpaces() {
        Command command = parser.parse("list   /home/user");
        assertEquals(CommandType.LIST, command.getType());
        assertEquals(1, command.getArguments().length);
        assertEquals("/home/user", command.getArguments()[0]);
    }

    @Test
    @DisplayName("测试验证参数数量 - 足够参数")
    void testValidateArgumentsSufficient() {
        Command command = parser.parse("copy src dest");
        assertDoesNotThrow(() -> {
            parser.validateArguments(command, 2);
        });
    }

    @Test
    @DisplayName("测试验证参数数量 - 更多参数")
    void testValidateArgumentsMore() {
        Command command = parser.parse("copy src dest extra");
        assertDoesNotThrow(() -> {
            parser.validateArguments(command, 2);
        });
    }

    @Test
    @DisplayName("测试验证参数数量 - 不足参数")
    void testValidateArgumentsInsufficient() {
        Command command = parser.parse("copy src");
        assertThrows(IllegalArgumentException.class, () -> {
            parser.validateArguments(command, 2);
        });
    }

    @Test
    @DisplayName("测试验证参数数量 - 零参数")
    void testValidateArgumentsZero() {
        Command command = parser.parse("list");
        assertDoesNotThrow(() -> {
            parser.validateArguments(command, 0);
        });
    }

    @Test
    @DisplayName("测试验证参数数量错误消息")
    void testValidateArgumentsErrorMessage() {
        Command command = parser.parse("copy src");
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            parser.validateArguments(command, 2);
        });
        assertTrue(exception.getMessage().contains("需要 2 个参数"));
        assertTrue(exception.getMessage().contains("只提供了 1 个"));
    }

    @Test
    @DisplayName("测试带路径参数的命令")
    void testParseCommandWithPathArgs() {
        Command command = parser.parse("copy C:\\Users\\test.txt D:\\backup\\test.txt");
        assertEquals(CommandType.COPY, command.getType());
        assertEquals(2, command.getArguments().length);
    }

    @Test
    @DisplayName("测试带特殊字符参数的命令")
    void testParseCommandWithSpecialChars() {
        Command command = parser.parse("info file-name_test.txt");
        assertEquals(CommandType.INFO, command.getType());
        assertEquals("file-name_test.txt", command.getArguments()[0]);
    }
}
