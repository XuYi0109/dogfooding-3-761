package com.filemanager.app;

import com.filemanager.core.FileManager;
import com.filemanager.util.CommandParser;
import com.filemanager.util.Command;
import com.filemanager.util.CommandType;
import com.filemanager.model.FileInfo;

import java.util.Scanner;

/**
 * 文件管理器应用程序主类
 * 提供命令行界面进行文件操作
 */
public class FileManagerApp {
    private FileManager fileManager;
    private CommandParser commandParser;
    private Scanner scanner;
    
    public FileManagerApp() {
        this.fileManager = new FileManager();
        this.commandParser = new CommandParser();
        this.scanner = new Scanner(System.in);
    }
    
    public FileManagerApp(FileManager fileManager, CommandParser commandParser, Scanner scanner) {
        this.fileManager = fileManager;
        this.commandParser = commandParser;
        this.scanner = scanner;
    }
    
    /**
     * 启动应用程序
     */
    public void start() {
        System.out.println("=== Java 文件管理器 ===");
        System.out.println("可用命令:");
        System.out.println("  list [目录路径] - 列出文件");
        System.out.println("  info <文件路径> - 显示文件信息");
        System.out.println("  copy <源文件> <目标文件> - 复制文件");
        System.out.println("  move <源文件> <目标文件> - 移动文件");
        System.out.println("  delete <文件路径> - 删除文件");
        System.out.println("  mkdir <目录路径> - 创建目录");
        System.out.println("  exit - 退出程序");
        System.out.println();
        
        boolean running = true;
        while (running) {
            System.out.print("file-manager> ");
            String input = scanner.nextLine().trim();
            
            if (input.isEmpty()) {
                continue;
            }
            
            if (input.equalsIgnoreCase("exit")) {
                running = false;
                System.out.println("感谢使用文件管理器！");
                continue;
            }
            
            try {
                Command command = commandParser.parse(input);
                executeCommand(command);
            } catch (IllegalArgumentException e) {
                System.out.println("错误: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("执行命令时发生错误: " + e.getMessage());
            }
        }
        
        scanner.close();
    }
    
    /**
     * 执行命令
     */
    private void executeCommand(Command command) {
        switch (command.getType()) {
            case LIST:
                handleListCommand(command);
                break;
            case INFO:
                handleInfoCommand(command);
                break;
            case COPY:
                handleCopyCommand(command);
                break;
            case MOVE:
                handleMoveCommand(command);
                break;
            case DELETE:
                handleDeleteCommand(command);
                break;
            case MKDIR:
                handleMkdirCommand(command);
                break;
            default:
                System.out.println("未知命令类型");
        }
    }
    
    private void handleListCommand(Command command) {
        String path = command.getArguments().length > 0 ? command.getArguments()[0] : ".";
        try {
            java.util.List<FileInfo> files = fileManager.listFiles(path);
            if (files.isEmpty()) {
                System.out.println("目录为空");
            } else {
                System.out.printf("%-20s %-10s %-20s %s%n", "名称", "类型", "大小", "修改时间");
                System.out.println("-".repeat(80));
                for (FileInfo file : files) {
                    System.out.printf("%-20s %-10s %-20s %s%n",
                            file.getName(),
                            file.getType(),
                            file.getFormattedSize(),
                            file.getFormattedModifiedTime());
                }
            }
        } catch (Exception e) {
            System.out.println("列出文件失败: " + e.getMessage());
        }
    }
    
    private void handleInfoCommand(Command command) {
        if (command.getArguments().length == 0) {
            System.out.println("错误: 请指定文件路径");
            return;
        }
        
        try {
            FileInfo fileInfo = fileManager.getFileInfo(command.getArguments()[0]);
            System.out.println("文件信息:");
            System.out.println("  名称: " + fileInfo.getName());
            System.out.println("  路径: " + fileInfo.getPath());
            System.out.println("  类型: " + fileInfo.getType());
            System.out.println("  大小: " + fileInfo.getFormattedSize());
            System.out.println("  修改时间: " + fileInfo.getFormattedModifiedTime());
            System.out.println("  可读: " + fileInfo.isReadable());
            System.out.println("  可写: " + fileInfo.isWritable());
            System.out.println("  可执行: " + fileInfo.isExecutable());
        } catch (Exception e) {
            System.out.println("获取文件信息失败: " + e.getMessage());
        }
    }
    
    private void handleCopyCommand(Command command) {
        if (command.getArguments().length < 2) {
            System.out.println("错误: 请指定源文件和目标文件路径");
            return;
        }
        
        try {
            fileManager.copyFile(command.getArguments()[0], command.getArguments()[1]);
            System.out.println("文件复制成功");
        } catch (Exception e) {
            System.out.println("复制文件失败: " + e.getMessage());
        }
    }
    
    private void handleMoveCommand(Command command) {
        if (command.getArguments().length < 2) {
            System.out.println("错误: 请指定源文件和目标文件路径");
            return;
        }
        
        try {
            fileManager.moveFile(command.getArguments()[0], command.getArguments()[1]);
            System.out.println("文件移动成功");
        } catch (Exception e) {
            System.out.println("移动文件失败: " + e.getMessage());
        }
    }
    
    private void handleDeleteCommand(Command command) {
        if (command.getArguments().length == 0) {
            System.out.println("错误: 请指定要删除的文件路径");
            return;
        }
        
        System.out.print("确定要删除文件 '" + command.getArguments()[0] + "' 吗？(y/n): ");
        String confirmation = scanner.nextLine().trim().toLowerCase();
        
        if (confirmation.equals("y") || confirmation.equals("yes")) {
            try {
                fileManager.deleteFile(command.getArguments()[0]);
                System.out.println("文件删除成功");
            } catch (Exception e) {
                System.out.println("删除文件失败: " + e.getMessage());
            }
        } else {
            System.out.println("删除操作已取消");
        }
    }
    
    private void handleMkdirCommand(Command command) {
        if (command.getArguments().length == 0) {
            System.out.println("错误: 请指定要创建的目录路径");
            return;
        }
        
        try {
            fileManager.createDirectory(command.getArguments()[0]);
            System.out.println("目录创建成功");
        } catch (Exception e) {
            System.out.println("创建目录失败: " + e.getMessage());
        }
    }
    
    /**
     * 应用程序入口点
     */
    public static void main(String[] args) {
        FileManagerApp app = new FileManagerApp();
        app.start();
    }
}
