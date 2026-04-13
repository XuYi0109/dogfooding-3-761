package com.filemanager.util;

/**
 * 命令类
 * 封装命令类型和参数
 */
public class Command {
    private CommandType type;
    private String[] arguments;
    
    public Command(CommandType type, String[] arguments) {
        this.type = type;
        this.arguments = arguments != null ? arguments.clone() : new String[0];
    }
    
    public CommandType getType() {
        return type;
    }
    
    public String[] getArguments() {
        return arguments;
    }
    
    @Override
    public String toString() {
        return String.format("Command{type=%s, arguments=%s}", 
                type, java.util.Arrays.toString(arguments));
    }
}
