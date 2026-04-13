package com.filemanager.util;

import java.util.Arrays;

/**
 * 命令解析器类
 * 负责解析用户输入的命令字符串
 */
public class CommandParser {
    
    /**
     * 解析命令字符串
     */
    public Command parse(String input) {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("输入不能为空");
        }
        
        String[] parts = input.split("\\s+");
        String commandName = parts[0].toLowerCase();
        String[] arguments = Arrays.copyOfRange(parts, 1, parts.length);
        
        CommandType type = parseCommandType(commandName);
        return new Command(type, arguments);
    }
    
    /**
     * 解析命令类型
     */
    private CommandType parseCommandType(String commandName) {
        switch (commandName) {
            case "list":
                return CommandType.LIST;
            case "info":
                return CommandType.INFO;
            case "copy":
                return CommandType.COPY;
            case "move":
                return CommandType.MOVE;
            case "delete":
                return CommandType.DELETE;
            case "mkdir":
                return CommandType.MKDIR;
            default:
                throw new IllegalArgumentException("未知命令: " + commandName);
        }
    }
    
    /**
     * 验证命令参数数量
     */
    public void validateArguments(Command command, int expectedCount) {
        if (command.getArguments().length < expectedCount) {
            throw new IllegalArgumentException(
                String.format("命令 '%s' 需要 %d 个参数，但只提供了 %d 个",
                    command.getType(), expectedCount, command.getArguments().length));
        }
    }
}
