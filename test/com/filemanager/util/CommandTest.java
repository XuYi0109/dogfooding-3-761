package com.filemanager.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Command 测试类")
class CommandTest {

    @Test
    @DisplayName("测试构造函数和getter方法")
    void testConstructorAndGetters() {
        String[] args = {"arg1", "arg2"};
        Command command = new Command(CommandType.LIST, args);
        
        assertEquals(CommandType.LIST, command.getType());
        assertArrayEquals(args, command.getArguments());
    }

    @Test
    @DisplayName("测试空参数数组")
    void testEmptyArguments() {
        String[] emptyArgs = new String[0];
        Command command = new Command(CommandType.INFO, emptyArgs);
        
        assertEquals(CommandType.INFO, command.getType());
        assertEquals(0, command.getArguments().length);
    }

    @Test
    @DisplayName("测试null参数转换为空数组")
    void testNullArguments() {
        Command command = new Command(CommandType.COPY, null);
        
        assertEquals(CommandType.COPY, command.getType());
        assertNotNull(command.getArguments());
        assertEquals(0, command.getArguments().length);
    }

    @Test
    @DisplayName("测试单个参数")
    void testSingleArgument() {
        String[] args = {"singleArg"};
        Command command = new Command(CommandType.DELETE, args);
        
        assertEquals(CommandType.DELETE, command.getType());
        assertEquals(1, command.getArguments().length);
        assertEquals("singleArg", command.getArguments()[0]);
    }

    @Test
    @DisplayName("测试多个参数")
    void testMultipleArguments() {
        String[] args = {"path1", "path2", "path3"};
        Command command = new Command(CommandType.MOVE, args);
        
        assertEquals(CommandType.MOVE, command.getType());
        assertEquals(3, command.getArguments().length);
        assertEquals("path1", command.getArguments()[0]);
        assertEquals("path2", command.getArguments()[1]);
        assertEquals("path3", command.getArguments()[2]);
    }

    @Test
    @DisplayName("测试toString方法")
    void testToString() {
        String[] args = {"arg1", "arg2"};
        Command command = new Command(CommandType.LIST, args);
        String result = command.toString();
        
        assertTrue(result.contains("LIST"));
        assertTrue(result.contains("arg1"));
        assertTrue(result.contains("arg2"));
        assertTrue(result.contains("Command"));
    }

    @Test
    @DisplayName("测试toString方法 - 空参数")
    void testToStringEmptyArgs() {
        Command command = new Command(CommandType.MKDIR, new String[0]);
        String result = command.toString();
        
        assertTrue(result.contains("MKDIR"));
        assertTrue(result.contains("[]"));
    }

    @Test
    @DisplayName("测试所有命令类型")
    void testAllCommandTypes() {
        Command listCmd = new Command(CommandType.LIST, null);
        Command infoCmd = new Command(CommandType.INFO, null);
        Command copyCmd = new Command(CommandType.COPY, null);
        Command moveCmd = new Command(CommandType.MOVE, null);
        Command deleteCmd = new Command(CommandType.DELETE, null);
        Command mkdirCmd = new Command(CommandType.MKDIR, null);
        
        assertEquals(CommandType.LIST, listCmd.getType());
        assertEquals(CommandType.INFO, infoCmd.getType());
        assertEquals(CommandType.COPY, copyCmd.getType());
        assertEquals(CommandType.MOVE, moveCmd.getType());
        assertEquals(CommandType.DELETE, deleteCmd.getType());
        assertEquals(CommandType.MKDIR, mkdirCmd.getType());
    }

    @Test
    @DisplayName("测试参数数组不被修改")
    void testArgumentsArrayNotModified() {
        String[] originalArgs = {"original"};
        Command command = new Command(CommandType.LIST, originalArgs);
        
        originalArgs[0] = "modified";
        
        assertEquals("original", command.getArguments()[0]);
    }
}
