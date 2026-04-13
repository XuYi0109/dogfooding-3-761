package com.filemanager.app;

import com.filemanager.core.FileManager;
import com.filemanager.model.FileInfo;
import com.filemanager.util.CommandParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class FileManagerAppTest {

    @Mock
    private FileManager mockFileManager;

    @Mock
    private CommandParser mockParser;

    private FileManagerApp app;
    private final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        System.setOut(new PrintStream(outputStream));
        app = new FileManagerApp();

        Field fileManagerField = FileManagerApp.class.getDeclaredField("fileManager");
        fileManagerField.setAccessible(true);
        fileManagerField.set(app, mockFileManager);

        Field commandParserField = FileManagerApp.class.getDeclaredField("commandParser");
        commandParserField.setAccessible(true);
        commandParserField.set(app, mockParser);
    }

    @Test
    void testMainMethod() {
        String input = "exit\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        assertDoesNotThrow(() -> FileManagerApp.main(new String[]{}));
    }

    @Test
    void testStartWithExit() throws Exception {
        String input = "\nexit\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));

        Field scannerField = FileManagerApp.class.getDeclaredField("scanner");
        scannerField.setAccessible(true);
        scannerField.set(app, new Scanner(System.in));

        assertDoesNotThrow(() -> app.start());
    }

    @Test
    void testHandleListCommandWithPath() throws Exception {
        List<FileInfo> files = new ArrayList<>();
        files.add(new FileInfo("test.txt", "/test.txt", "文件", 1024, 1617235200000L, true, true, false));
        when(mockFileManager.listFiles(anyString())).thenReturn(files);

        String[] args = {"/path"};
        com.filemanager.util.Command command = new com.filemanager.util.Command(com.filemanager.util.CommandType.LIST, args);

        Method method = FileManagerApp.class.getDeclaredMethod("handleListCommand", com.filemanager.util.Command.class);
        method.setAccessible(true);
        method.invoke(app, command);

        verify(mockFileManager, times(1)).listFiles("/path");
    }

    @Test
    void testHandleListCommandDefaultPath() throws Exception {
        List<FileInfo> files = new ArrayList<>();
        files.add(new FileInfo("test.txt", "/test.txt", "文件", 1024, 1617235200000L, true, true, false));
        when(mockFileManager.listFiles(anyString())).thenReturn(files);

        String[] args = {};
        com.filemanager.util.Command command = new com.filemanager.util.Command(com.filemanager.util.CommandType.LIST, args);

        Method method = FileManagerApp.class.getDeclaredMethod("handleListCommand", com.filemanager.util.Command.class);
        method.setAccessible(true);
        method.invoke(app, command);

        verify(mockFileManager, times(1)).listFiles(".");
    }

    @Test
    void testHandleListCommandEmpty() throws Exception {
        when(mockFileManager.listFiles(anyString())).thenReturn(new ArrayList<>());

        String[] args = {};
        com.filemanager.util.Command command = new com.filemanager.util.Command(com.filemanager.util.CommandType.LIST, args);

        Method method = FileManagerApp.class.getDeclaredMethod("handleListCommand", com.filemanager.util.Command.class);
        method.setAccessible(true);
        method.invoke(app, command);

        String output = outputStream.toString();
        assertTrue(output.contains("目录为空"));
    }

    @Test
    void testHandleListCommandException() throws Exception {
        when(mockFileManager.listFiles(anyString())).thenThrow(new RuntimeException("Error"));

        String[] args = {};
        com.filemanager.util.Command command = new com.filemanager.util.Command(com.filemanager.util.CommandType.LIST, args);

        Method method = FileManagerApp.class.getDeclaredMethod("handleListCommand", com.filemanager.util.Command.class);
        method.setAccessible(true);
        method.invoke(app, command);

        String output = outputStream.toString();
        assertTrue(output.contains("列出文件失败"));
    }

    @Test
    void testHandleInfoCommandNoArgs() throws Exception {
        String[] args = {};
        com.filemanager.util.Command command = new com.filemanager.util.Command(com.filemanager.util.CommandType.INFO, args);

        Method method = FileManagerApp.class.getDeclaredMethod("handleInfoCommand", com.filemanager.util.Command.class);
        method.setAccessible(true);
        method.invoke(app, command);

        String output = outputStream.toString();
        assertTrue(output.contains("请指定文件路径"));
    }

    @Test
    void testHandleInfoCommandSuccess() throws Exception {
        FileInfo fileInfo = new FileInfo("test.txt", "/test.txt", "文件", 1024, 1617235200000L, true, true, false);
        when(mockFileManager.getFileInfo(anyString())).thenReturn(fileInfo);

        String[] args = {"/path/file.txt"};
        com.filemanager.util.Command command = new com.filemanager.util.Command(com.filemanager.util.CommandType.INFO, args);

        Method method = FileManagerApp.class.getDeclaredMethod("handleInfoCommand", com.filemanager.util.Command.class);
        method.setAccessible(true);
        method.invoke(app, command);

        verify(mockFileManager, times(1)).getFileInfo("/path/file.txt");
        String output = outputStream.toString();
        assertTrue(output.contains("文件信息"));
    }

    @Test
    void testHandleInfoCommandException() throws Exception {
        when(mockFileManager.getFileInfo(anyString())).thenThrow(new RuntimeException("Error"));

        String[] args = {"/path/file.txt"};
        com.filemanager.util.Command command = new com.filemanager.util.Command(com.filemanager.util.CommandType.INFO, args);

        Method method = FileManagerApp.class.getDeclaredMethod("handleInfoCommand", com.filemanager.util.Command.class);
        method.setAccessible(true);
        method.invoke(app, command);

        String output = outputStream.toString();
        assertTrue(output.contains("获取文件信息失败"));
    }

    @Test
    void testHandleCopyCommandNoArgs() throws Exception {
        String[] args = {};
        com.filemanager.util.Command command = new com.filemanager.util.Command(com.filemanager.util.CommandType.COPY, args);

        Method method = FileManagerApp.class.getDeclaredMethod("handleCopyCommand", com.filemanager.util.Command.class);
        method.setAccessible(true);
        method.invoke(app, command);

        String output = outputStream.toString();
        assertTrue(output.contains("请指定源文件和目标文件路径"));
    }

    @Test
    void testHandleCopyCommandSuccess() throws Exception {
        doNothing().when(mockFileManager).copyFile(anyString(), anyString());

        String[] args = {"source.txt", "target.txt"};
        com.filemanager.util.Command command = new com.filemanager.util.Command(com.filemanager.util.CommandType.COPY, args);

        Method method = FileManagerApp.class.getDeclaredMethod("handleCopyCommand", com.filemanager.util.Command.class);
        method.setAccessible(true);
        method.invoke(app, command);

        verify(mockFileManager, times(1)).copyFile("source.txt", "target.txt");
        String output = outputStream.toString();
        assertTrue(output.contains("文件复制成功"));
    }

    @Test
    void testHandleCopyCommandException() throws Exception {
        doThrow(new RuntimeException("Error")).when(mockFileManager).copyFile(anyString(), anyString());

        String[] args = {"source.txt", "target.txt"};
        com.filemanager.util.Command command = new com.filemanager.util.Command(com.filemanager.util.CommandType.COPY, args);

        Method method = FileManagerApp.class.getDeclaredMethod("handleCopyCommand", com.filemanager.util.Command.class);
        method.setAccessible(true);
        method.invoke(app, command);

        String output = outputStream.toString();
        assertTrue(output.contains("复制文件失败"));
    }

    @Test
    void testHandleMoveCommandNoArgs() throws Exception {
        String[] args = {};
        com.filemanager.util.Command command = new com.filemanager.util.Command(com.filemanager.util.CommandType.MOVE, args);

        Method method = FileManagerApp.class.getDeclaredMethod("handleMoveCommand", com.filemanager.util.Command.class);
        method.setAccessible(true);
        method.invoke(app, command);

        String output = outputStream.toString();
        assertTrue(output.contains("请指定源文件和目标文件路径"));
    }

    @Test
    void testHandleMoveCommandSuccess() throws Exception {
        doNothing().when(mockFileManager).moveFile(anyString(), anyString());

        String[] args = {"source.txt", "target.txt"};
        com.filemanager.util.Command command = new com.filemanager.util.Command(com.filemanager.util.CommandType.MOVE, args);

        Method method = FileManagerApp.class.getDeclaredMethod("handleMoveCommand", com.filemanager.util.Command.class);
        method.setAccessible(true);
        method.invoke(app, command);

        verify(mockFileManager, times(1)).moveFile("source.txt", "target.txt");
        String output = outputStream.toString();
        assertTrue(output.contains("文件移动成功"));
    }

    @Test
    void testHandleMoveCommandException() throws Exception {
        doThrow(new RuntimeException("Error")).when(mockFileManager).moveFile(anyString(), anyString());

        String[] args = {"source.txt", "target.txt"};
        com.filemanager.util.Command command = new com.filemanager.util.Command(com.filemanager.util.CommandType.MOVE, args);

        Method method = FileManagerApp.class.getDeclaredMethod("handleMoveCommand", com.filemanager.util.Command.class);
        method.setAccessible(true);
        method.invoke(app, command);

        String output = outputStream.toString();
        assertTrue(output.contains("移动文件失败"));
    }

    @Test
    void testHandleDeleteCommandNoArgs() throws Exception {
        String[] args = {};
        com.filemanager.util.Command command = new com.filemanager.util.Command(com.filemanager.util.CommandType.DELETE, args);

        Method method = FileManagerApp.class.getDeclaredMethod("handleDeleteCommand", com.filemanager.util.Command.class);
        method.setAccessible(true);
        method.invoke(app, command);

        String output = outputStream.toString();
        assertTrue(output.contains("请指定要删除的文件路径"));
    }

    @Test
    void testHandleDeleteCommandConfirmed() throws Exception {
        doNothing().when(mockFileManager).deleteFile(anyString());

        String[] args = {"file.txt"};
        com.filemanager.util.Command command = new com.filemanager.util.Command(com.filemanager.util.CommandType.DELETE, args);

        System.setIn(new ByteArrayInputStream("y\n".getBytes()));
        Field scannerField = FileManagerApp.class.getDeclaredField("scanner");
        scannerField.setAccessible(true);
        scannerField.set(app, new Scanner(System.in));

        Method method = FileManagerApp.class.getDeclaredMethod("handleDeleteCommand", com.filemanager.util.Command.class);
        method.setAccessible(true);
        method.invoke(app, command);

        verify(mockFileManager, times(1)).deleteFile("file.txt");
        String output = outputStream.toString();
        assertTrue(output.contains("文件删除成功"));
    }

    @Test
    void testHandleDeleteCommandCancelled() throws Exception {
        String[] args = {"file.txt"};
        com.filemanager.util.Command command = new com.filemanager.util.Command(com.filemanager.util.CommandType.DELETE, args);

        System.setIn(new ByteArrayInputStream("n\n".getBytes()));
        Field scannerField = FileManagerApp.class.getDeclaredField("scanner");
        scannerField.setAccessible(true);
        scannerField.set(app, new Scanner(System.in));

        Method method = FileManagerApp.class.getDeclaredMethod("handleDeleteCommand", com.filemanager.util.Command.class);
        method.setAccessible(true);
        method.invoke(app, command);

        verify(mockFileManager, never()).deleteFile(anyString());
        String output = outputStream.toString();
        assertTrue(output.contains("删除操作已取消"));
    }

    @Test
    void testHandleDeleteCommandException() throws Exception {
        doThrow(new RuntimeException("Error")).when(mockFileManager).deleteFile(anyString());

        String[] args = {"file.txt"};
        com.filemanager.util.Command command = new com.filemanager.util.Command(com.filemanager.util.CommandType.DELETE, args);

        System.setIn(new ByteArrayInputStream("y\n".getBytes()));
        Field scannerField = FileManagerApp.class.getDeclaredField("scanner");
        scannerField.setAccessible(true);
        scannerField.set(app, new Scanner(System.in));

        Method method = FileManagerApp.class.getDeclaredMethod("handleDeleteCommand", com.filemanager.util.Command.class);
        method.setAccessible(true);
        method.invoke(app, command);

        String output = outputStream.toString();
        assertTrue(output.contains("删除文件失败"));
    }

    @Test
    void testHandleMkdirCommandNoArgs() throws Exception {
        String[] args = {};
        com.filemanager.util.Command command = new com.filemanager.util.Command(com.filemanager.util.CommandType.MKDIR, args);

        Method method = FileManagerApp.class.getDeclaredMethod("handleMkdirCommand", com.filemanager.util.Command.class);
        method.setAccessible(true);
        method.invoke(app, command);

        String output = outputStream.toString();
        assertTrue(output.contains("请指定要创建的目录路径"));
    }

    @Test
    void testHandleMkdirCommandSuccess() throws Exception {
        doNothing().when(mockFileManager).createDirectory(anyString());

        String[] args = {"/newdir"};
        com.filemanager.util.Command command = new com.filemanager.util.Command(com.filemanager.util.CommandType.MKDIR, args);

        Method method = FileManagerApp.class.getDeclaredMethod("handleMkdirCommand", com.filemanager.util.Command.class);
        method.setAccessible(true);
        method.invoke(app, command);

        verify(mockFileManager, times(1)).createDirectory("/newdir");
        String output = outputStream.toString();
        assertTrue(output.contains("目录创建成功"));
    }

    @Test
    void testHandleMkdirCommandException() throws Exception {
        doThrow(new RuntimeException("Error")).when(mockFileManager).createDirectory(anyString());

        String[] args = {"/newdir"};
        com.filemanager.util.Command command = new com.filemanager.util.Command(com.filemanager.util.CommandType.MKDIR, args);

        Method method = FileManagerApp.class.getDeclaredMethod("handleMkdirCommand", com.filemanager.util.Command.class);
        method.setAccessible(true);
        method.invoke(app, command);

        String output = outputStream.toString();
        assertTrue(output.contains("创建目录失败"));
    }

    @Test
    void testExecuteCommandDefaultCase() throws Exception {
        String[] args = {};
        com.filemanager.util.Command command = new com.filemanager.util.Command(null, args);

        Method method = FileManagerApp.class.getDeclaredMethod("executeCommand", com.filemanager.util.Command.class);
        method.setAccessible(true);
        method.invoke(app, command);

        String output = outputStream.toString();
        assertTrue(output.contains("未知命令类型"));
    }
}
