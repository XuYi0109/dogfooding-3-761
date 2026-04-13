package com.filemanager.app;

import com.filemanager.core.FileManager;
import com.filemanager.model.FileInfo;
import com.filemanager.util.Command;
import com.filemanager.util.CommandParser;
import com.filemanager.util.CommandType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("FileManagerApp 测试类")
class FileManagerAppTest {

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    
    @TempDir
    Path tempDir;

    @BeforeEach
    void setUpStreams() {
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void restoreStreams() {
        System.setOut(originalOut);
    }

    @Test
    @DisplayName("测试应用程序启动并显示帮助信息")
    void testStartShowsHelp() {
        String input = "exit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FileManager fileManager = new FileManager();
        CommandParser parser = new CommandParser();
        
        FileManagerApp app = new FileManagerApp(fileManager, parser, scanner);
        app.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("Java 文件管理器"));
        assertTrue(output.contains("可用命令"));
        assertTrue(output.contains("list"));
        assertTrue(output.contains("info"));
        assertTrue(output.contains("copy"));
        assertTrue(output.contains("move"));
        assertTrue(output.contains("delete"));
        assertTrue(output.contains("mkdir"));
        assertTrue(output.contains("exit"));
    }

    @Test
    @DisplayName("测试exit命令退出程序")
    void testExitCommand() {
        String input = "exit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FileManager fileManager = new FileManager();
        CommandParser parser = new CommandParser();
        
        FileManagerApp app = new FileManagerApp(fileManager, parser, scanner);
        app.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("感谢使用文件管理器"));
    }

    @Test
    @DisplayName("测试空输入继续循环")
    void testEmptyInput() {
        String input = "\n\nexit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FileManager fileManager = new FileManager();
        CommandParser parser = new CommandParser();
        
        FileManagerApp app = new FileManagerApp(fileManager, parser, scanner);
        app.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("file-manager>"));
    }

    @Test
    @DisplayName("测试list命令 - 无参数")
    void testListCommandNoArgs() throws IOException {
        String input = "list\nexit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FileManager fileManager = new FileManager();
        CommandParser parser = new CommandParser();
        
        FileManagerApp app = new FileManagerApp(fileManager, parser, scanner);
        app.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("名称") || output.contains("目录为空"));
    }

    @Test
    @DisplayName("测试list命令 - 带路径参数")
    void testListCommandWithArg() throws IOException {
        String dir = tempDir.toString();
        String input = "list " + dir + "\nexit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FileManager fileManager = new FileManager();
        CommandParser parser = new CommandParser();
        
        FileManagerApp app = new FileManagerApp(fileManager, parser, scanner);
        app.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("目录为空") || output.contains("名称"));
    }

    @Test
    @DisplayName("测试list命令 - 有文件")
    void testListCommandWithFiles() throws IOException {
        Path testFile = tempDir.resolve("test.txt");
        Files.writeString(testFile, "test content");
        
        String dir = tempDir.toString();
        String input = "list " + dir + "\nexit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FileManager fileManager = new FileManager();
        CommandParser parser = new CommandParser();
        
        FileManagerApp app = new FileManagerApp(fileManager, parser, scanner);
        app.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("test.txt"));
    }

    @Test
    @DisplayName("测试list命令 - 异常处理")
    void testListCommandException() {
        String input = "list /nonexistent/path/xyz123\nexit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FileManager fileManager = new FileManager();
        CommandParser parser = new CommandParser();
        
        FileManagerApp app = new FileManagerApp(fileManager, parser, scanner);
        app.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("列出文件失败"));
    }

    @Test
    @DisplayName("测试info命令 - 成功")
    void testInfoCommandSuccess() throws IOException {
        Path testFile = tempDir.resolve("test.txt");
        Files.writeString(testFile, "test content");
        
        String input = "info " + testFile.toString() + "\nexit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FileManager fileManager = new FileManager();
        CommandParser parser = new CommandParser();
        
        FileManagerApp app = new FileManagerApp(fileManager, parser, scanner);
        app.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("文件信息"));
        assertTrue(output.contains("test.txt"));
    }

    @Test
    @DisplayName("测试info命令 - 无参数")
    void testInfoCommandNoArgs() {
        String input = "info\nexit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FileManager fileManager = new FileManager();
        CommandParser parser = new CommandParser();
        
        FileManagerApp app = new FileManagerApp(fileManager, parser, scanner);
        app.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("请指定文件路径"));
    }

    @Test
    @DisplayName("测试info命令 - 异常处理")
    void testInfoCommandException() {
        String input = "info /nonexistent/file.txt\nexit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FileManager fileManager = new FileManager();
        CommandParser parser = new CommandParser();
        
        FileManagerApp app = new FileManagerApp(fileManager, parser, scanner);
        app.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("获取文件信息失败"));
    }

    @Test
    @DisplayName("测试copy命令 - 成功")
    void testCopyCommandSuccess() throws IOException {
        Path srcFile = tempDir.resolve("src.txt");
        Path destFile = tempDir.resolve("dest.txt");
        Files.writeString(srcFile, "test content");
        
        String input = "copy " + srcFile.toString() + " " + destFile.toString() + "\nexit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FileManager fileManager = new FileManager();
        CommandParser parser = new CommandParser();
        
        FileManagerApp app = new FileManagerApp(fileManager, parser, scanner);
        app.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("文件复制成功"));
        assertTrue(Files.exists(destFile));
    }

    @Test
    @DisplayName("测试copy命令 - 参数不足")
    void testCopyCommandInsufficientArgs() {
        String input = "copy src.txt\nexit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FileManager fileManager = new FileManager();
        CommandParser parser = new CommandParser();
        
        FileManagerApp app = new FileManagerApp(fileManager, parser, scanner);
        app.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("请指定源文件和目标文件路径"));
    }

    @Test
    @DisplayName("测试copy命令 - 异常处理")
    void testCopyCommandException() {
        String input = "copy /nonexistent/src.txt /nonexistent/dest.txt\nexit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FileManager fileManager = new FileManager();
        CommandParser parser = new CommandParser();
        
        FileManagerApp app = new FileManagerApp(fileManager, parser, scanner);
        app.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("复制文件失败"));
    }

    @Test
    @DisplayName("测试move命令 - 成功")
    void testMoveCommandSuccess() throws IOException {
        Path srcFile = tempDir.resolve("src.txt");
        Path destFile = tempDir.resolve("dest.txt");
        Files.writeString(srcFile, "test content");
        
        String input = "move " + srcFile.toString() + " " + destFile.toString() + "\nexit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FileManager fileManager = new FileManager();
        CommandParser parser = new CommandParser();
        
        FileManagerApp app = new FileManagerApp(fileManager, parser, scanner);
        app.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("文件移动成功"));
        assertTrue(Files.exists(destFile));
        assertFalse(Files.exists(srcFile));
    }

    @Test
    @DisplayName("测试move命令 - 参数不足")
    void testMoveCommandInsufficientArgs() {
        String input = "move src.txt\nexit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FileManager fileManager = new FileManager();
        CommandParser parser = new CommandParser();
        
        FileManagerApp app = new FileManagerApp(fileManager, parser, scanner);
        app.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("请指定源文件和目标文件路径"));
    }

    @Test
    @DisplayName("测试move命令 - 异常处理")
    void testMoveCommandException() {
        String input = "move /nonexistent/src.txt /nonexistent/dest.txt\nexit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FileManager fileManager = new FileManager();
        CommandParser parser = new CommandParser();
        
        FileManagerApp app = new FileManagerApp(fileManager, parser, scanner);
        app.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("移动文件失败"));
    }

    @Test
    @DisplayName("测试delete命令 - 确认删除")
    void testDeleteCommandConfirmed() throws IOException {
        Path testFile = tempDir.resolve("test.txt");
        Files.writeString(testFile, "test content");
        
        String input = "delete " + testFile.toString() + "\ny\nexit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FileManager fileManager = new FileManager();
        CommandParser parser = new CommandParser();
        
        FileManagerApp app = new FileManagerApp(fileManager, parser, scanner);
        app.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("文件删除成功"));
        assertFalse(Files.exists(testFile));
    }

    @Test
    @DisplayName("测试delete命令 - 取消删除")
    void testDeleteCommandCancelled() throws IOException {
        Path testFile = tempDir.resolve("test.txt");
        Files.writeString(testFile, "test content");
        
        String input = "delete " + testFile.toString() + "\nn\nexit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FileManager fileManager = new FileManager();
        CommandParser parser = new CommandParser();
        
        FileManagerApp app = new FileManagerApp(fileManager, parser, scanner);
        app.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("删除操作已取消"));
        assertTrue(Files.exists(testFile));
    }

    @Test
    @DisplayName("测试delete命令 - 无参数")
    void testDeleteCommandNoArgs() {
        String input = "delete\nexit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FileManager fileManager = new FileManager();
        CommandParser parser = new CommandParser();
        
        FileManagerApp app = new FileManagerApp(fileManager, parser, scanner);
        app.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("请指定要删除的文件路径"));
    }

    @Test
    @DisplayName("测试delete命令 - 异常处理")
    void testDeleteCommandException() {
        String input = "delete /nonexistent/file.txt\ny\nexit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FileManager fileManager = new FileManager();
        CommandParser parser = new CommandParser();
        
        FileManagerApp app = new FileManagerApp(fileManager, parser, scanner);
        app.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("删除文件失败"));
    }

    @Test
    @DisplayName("测试mkdir命令 - 成功")
    void testMkdirCommandSuccess() {
        Path newDir = tempDir.resolve("newdir");
        
        String input = "mkdir " + newDir.toString() + "\nexit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FileManager fileManager = new FileManager();
        CommandParser parser = new CommandParser();
        
        FileManagerApp app = new FileManagerApp(fileManager, parser, scanner);
        app.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("目录创建成功"));
        assertTrue(Files.exists(newDir));
    }

    @Test
    @DisplayName("测试mkdir命令 - 无参数")
    void testMkdirCommandNoArgs() {
        String input = "mkdir\nexit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FileManager fileManager = new FileManager();
        CommandParser parser = new CommandParser();
        
        FileManagerApp app = new FileManagerApp(fileManager, parser, scanner);
        app.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("请指定要创建的目录路径"));
    }

    @Test
    @DisplayName("测试无效命令解析异常")
    void testInvalidCommandParse() {
        String input = "invalidcmd\nexit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FileManager fileManager = new FileManager();
        CommandParser parser = new CommandParser();
        
        FileManagerApp app = new FileManagerApp(fileManager, parser, scanner);
        app.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("错误"));
    }

    @Test
    @DisplayName("测试delete命令 - yes确认")
    void testDeleteCommandConfirmedWithYes() throws IOException {
        Path testFile = tempDir.resolve("test.txt");
        Files.writeString(testFile, "test content");
        
        String input = "delete " + testFile.toString() + "\nyes\nexit\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FileManager fileManager = new FileManager();
        CommandParser parser = new CommandParser();
        
        FileManagerApp app = new FileManagerApp(fileManager, parser, scanner);
        app.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("文件删除成功"));
        assertFalse(Files.exists(testFile));
    }

    @Test
    @DisplayName("测试exit命令大小写不敏感")
    void testExitCommandCaseInsensitive() {
        String input = "EXIT\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));
        FileManager fileManager = new FileManager();
        CommandParser parser = new CommandParser();
        
        FileManagerApp app = new FileManagerApp(fileManager, parser, scanner);
        app.start();
        
        String output = outContent.toString();
        assertTrue(output.contains("感谢使用文件管理器"));
    }

    @Test
    @DisplayName("测试默认构造函数")
    void testDefaultConstructor() {
        FileManagerApp app = new FileManagerApp();
        assertNotNull(app);
    }
}
