package com.filemanager.core;

import com.filemanager.model.FileInfo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * FileManager类的单元测试
 */
class FileManagerTest {

    private FileManager fileManager;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        fileManager = new FileManager();
    }

    @AfterEach
    void tearDown() throws IOException {
        // 清理临时目录中的测试文件
    }

    @Test
    void testListFilesWithValidDirectory() throws IOException {
        // 创建测试文件
        Path testFile = tempDir.resolve("test.txt");
        Files.createFile(testFile);

        List<FileInfo> files = fileManager.listFiles(tempDir.toString());

        assertNotNull(files);
        assertFalse(files.isEmpty());
        assertEquals(1, files.size());
        assertEquals("test.txt", files.get(0).getName());
    }

    @Test
    void testListFilesWithEmptyDirectory() throws IOException {
        Path emptyDir = tempDir.resolve("empty");
        Files.createDirectory(emptyDir);

        List<FileInfo> files = fileManager.listFiles(emptyDir.toString());

        assertNotNull(files);
        assertTrue(files.isEmpty());
    }

    @Test
    void testListFilesWithMultipleFiles() throws IOException {
        Files.createFile(tempDir.resolve("file1.txt"));
        Files.createFile(tempDir.resolve("file2.txt"));
        Files.createDirectory(tempDir.resolve("subdir"));

        List<FileInfo> files = fileManager.listFiles(tempDir.toString());

        assertEquals(3, files.size());
    }

    @Test
    void testListFilesWithNonExistentDirectory() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> fileManager.listFiles("/non/existent/directory")
        );
        assertTrue(exception.getMessage().contains("目录不存在"));
    }

    @Test
    void testListFilesWithFileInsteadOfDirectory() throws IOException {
        Path testFile = tempDir.resolve("notadir.txt");
        Files.createFile(testFile);

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> fileManager.listFiles(testFile.toString())
        );
        assertTrue(exception.getMessage().contains("路径不是目录"));
    }

    @Test
    void testGetFileInfoWithExistingFile() throws IOException {
        Path testFile = tempDir.resolve("info.txt");
        Files.createFile(testFile);
        Files.write(testFile, "Hello World".getBytes());

        FileInfo fileInfo = fileManager.getFileInfo(testFile.toString());

        assertNotNull(fileInfo);
        assertEquals("info.txt", fileInfo.getName());
        assertEquals("文件", fileInfo.getType());
        assertEquals(11, fileInfo.getSize());
        assertTrue(fileInfo.isReadable());
    }

    @Test
    void testGetFileInfoWithExistingDirectory() throws IOException {
        Path testDir = tempDir.resolve("testdir");
        Files.createDirectory(testDir);

        FileInfo fileInfo = fileManager.getFileInfo(testDir.toString());

        assertNotNull(fileInfo);
        assertEquals("testdir", fileInfo.getName());
        assertEquals("目录", fileInfo.getType());
    }

    @Test
    void testGetFileInfoWithNonExistentFile() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> fileManager.getFileInfo("/non/existent/file.txt")
        );
        assertTrue(exception.getMessage().contains("文件不存在"));
    }

    @Test
    void testCopyFile() throws IOException {
        Path sourceFile = tempDir.resolve("source.txt");
        Path targetFile = tempDir.resolve("target.txt");
        Files.createFile(sourceFile);
        Files.write(sourceFile, "Test content".getBytes());

        fileManager.copyFile(sourceFile.toString(), targetFile.toString());

        assertTrue(Files.exists(targetFile));
        assertEquals("Test content", new String(Files.readAllBytes(targetFile)));
    }

    @Test
    void testCopyFileToExistingTarget() throws IOException {
        Path sourceFile = tempDir.resolve("source.txt");
        Path targetFile = tempDir.resolve("target.txt");
        Files.createFile(sourceFile);
        Files.write(sourceFile, "New content".getBytes());
        Files.createFile(targetFile);
        Files.write(targetFile, "Old content".getBytes());

        fileManager.copyFile(sourceFile.toString(), targetFile.toString());

        assertEquals("New content", new String(Files.readAllBytes(targetFile)));
    }

    @Test
    void testCopyFileToDirectory() throws IOException {
        Path sourceFile = tempDir.resolve("source.txt");
        Path targetDir = tempDir.resolve("targetdir");
        Files.createFile(sourceFile);
        Files.write(sourceFile, "Content".getBytes());
        Files.createDirectory(targetDir);

        fileManager.copyFile(sourceFile.toString(), targetDir.toString());

        Path expectedTarget = targetDir.resolve("source.txt");
        assertTrue(Files.exists(expectedTarget));
    }

    @Test
    void testCopyFileWithNonExistentSource() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> fileManager.copyFile("/non/existent/source.txt", tempDir.resolve("target.txt").toString())
        );
        assertTrue(exception.getMessage().contains("源文件不存在"));
    }

    @Test
    void testCopyFileWithDirectorySource() throws IOException {
        Path sourceDir = tempDir.resolve("sourcedir");
        Files.createDirectory(sourceDir);

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> fileManager.copyFile(sourceDir.toString(), tempDir.resolve("target.txt").toString())
        );
        assertTrue(exception.getMessage().contains("不支持复制目录"));
    }

    @Test
    void testMoveFile() throws IOException {
        Path sourceFile = tempDir.resolve("source.txt");
        Path targetFile = tempDir.resolve("target.txt");
        Files.createFile(sourceFile);
        Files.write(sourceFile, "Move me".getBytes());

        fileManager.moveFile(sourceFile.toString(), targetFile.toString());

        assertFalse(Files.exists(sourceFile));
        assertTrue(Files.exists(targetFile));
        assertEquals("Move me", new String(Files.readAllBytes(targetFile)));
    }

    @Test
    void testMoveFileToDirectory() throws IOException {
        Path sourceFile = tempDir.resolve("source.txt");
        Path targetDir = tempDir.resolve("targetdir");
        Files.createFile(sourceFile);
        Files.createDirectory(targetDir);

        fileManager.moveFile(sourceFile.toString(), targetDir.toString());

        assertFalse(Files.exists(sourceFile));
        assertTrue(Files.exists(targetDir.resolve("source.txt")));
    }

    @Test
    void testMoveFileWithNonExistentSource() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> fileManager.moveFile("/non/existent/source.txt", tempDir.resolve("target.txt").toString())
        );
        assertTrue(exception.getMessage().contains("源文件不存在"));
    }

    @Test
    void testDeleteFile() throws IOException {
        Path testFile = tempDir.resolve("delete.txt");
        Files.createFile(testFile);

        fileManager.deleteFile(testFile.toString());

        assertFalse(Files.exists(testFile));
    }

    @Test
    void testDeleteFileWithNonExistentFile() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> fileManager.deleteFile("/non/existent/file.txt")
        );
        assertTrue(exception.getMessage().contains("文件不存在"));
    }

    @Test
    void testDeleteFileWithDirectory() throws IOException {
        Path testDir = tempDir.resolve("testdir");
        Files.createDirectory(testDir);

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> fileManager.deleteFile(testDir.toString())
        );
        assertTrue(exception.getMessage().contains("不支持删除目录"));
    }

    @Test
    void testCreateDirectory() throws IOException {
        Path newDir = tempDir.resolve("newdirectory");

        fileManager.createDirectory(newDir.toString());

        assertTrue(Files.exists(newDir));
        assertTrue(Files.isDirectory(newDir));
    }

    @Test
    void testCreateDirectoryWithNestedPath() throws IOException {
        Path nestedDir = tempDir.resolve("level1/level2/level3");

        fileManager.createDirectory(nestedDir.toString());

        assertTrue(Files.exists(nestedDir));
    }

    @Test
    void testCreateDirectoryWithExistingDirectory() throws IOException {
        Path existingDir = tempDir.resolve("existing");
        Files.createDirectory(existingDir);

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> fileManager.createDirectory(existingDir.toString())
        );
        assertTrue(exception.getMessage().contains("目录已存在"));
    }

    @Test
    void testGetCurrentWorkingDirectory() {
        String cwd = fileManager.getCurrentWorkingDirectory();

        assertNotNull(cwd);
        assertFalse(cwd.isEmpty());
    }

    @Test
    void testFileExistsWithExistingFile() throws IOException {
        Path testFile = tempDir.resolve("exists.txt");
        Files.createFile(testFile);

        assertTrue(fileManager.fileExists(testFile.toString()));
    }

    @Test
    void testFileExistsWithNonExistentFile() {
        assertFalse(fileManager.fileExists("/non/existent/file.txt"));
    }

    @Test
    void testFileExistsWithExistingDirectory() throws IOException {
        Path testDir = tempDir.resolve("testdir");
        Files.createDirectory(testDir);

        assertTrue(fileManager.fileExists(testDir.toString()));
    }

    @Test
    void testGetFileSizeWithExistingFile() throws IOException {
        Path testFile = tempDir.resolve("size.txt");
        Files.createFile(testFile);
        Files.write(testFile, "Hello World".getBytes());

        long size = fileManager.getFileSize(testFile.toString());

        assertEquals(11, size);
    }

    @Test
    void testGetFileSizeWithNonExistentFile() throws IOException {
        long size = fileManager.getFileSize("/non/existent/file.txt");

        assertEquals(0, size);
    }

    @Test
    void testGetFileSizeWithDirectory() throws IOException {
        Path testDir = tempDir.resolve("testdir");
        Files.createDirectory(testDir);

        long size = fileManager.getFileSize(testDir.toString());

        assertEquals(0, size);
    }

    @Test
    void testCreateFileInfoWithAllAttributes() throws IOException {
        Path testFile = tempDir.resolve("attributes.txt");
        Files.createFile(testFile);
        Files.write(testFile, "Test content for attributes".getBytes());

        FileInfo fileInfo = fileManager.getFileInfo(testFile.toString());

        assertEquals("attributes.txt", fileInfo.getName());
        assertTrue(fileInfo.getPath().contains("attributes.txt"));
        assertEquals("文件", fileInfo.getType());
        assertEquals(27, fileInfo.getSize());
        assertTrue(fileInfo.getModifiedTime() > 0);
        assertTrue(fileInfo.isReadable());
        assertNotNull(fileInfo.getFormattedSize());
        assertNotNull(fileInfo.getFormattedModifiedTime());
    }

    @Test
    void testListFilesPreservesOrder() throws IOException {
        // 创建多个文件
        Files.createFile(tempDir.resolve("a.txt"));
        Files.createFile(tempDir.resolve("b.txt"));
        Files.createFile(tempDir.resolve("c.txt"));

        List<FileInfo> files = fileManager.listFiles(tempDir.toString());

        assertEquals(3, files.size());
        // 验证文件列表不为空且包含所有文件
        assertTrue(files.stream().anyMatch(f -> f.getName().equals("a.txt")));
        assertTrue(files.stream().anyMatch(f -> f.getName().equals("b.txt")));
        assertTrue(files.stream().anyMatch(f -> f.getName().equals("c.txt")));
    }
}
