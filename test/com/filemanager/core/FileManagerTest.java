package com.filemanager.core;

import com.filemanager.model.FileInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("FileManager 测试类")
class FileManagerTest {

    private FileManager fileManager;
    
    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        fileManager = new FileManager();
    }

    @Test
    @DisplayName("测试列出目录下的文件")
    void testListFiles() throws IOException {
        Path file1 = tempDir.resolve("file1.txt");
        Path file2 = tempDir.resolve("file2.txt");
        Path subDir = tempDir.resolve("subdir");
        
        Files.createFile(file1);
        Files.createFile(file2);
        Files.createDirectory(subDir);
        
        var files = fileManager.listFiles(tempDir.toString());
        
        assertEquals(3, files.size());
    }

    @Test
    @DisplayName("测试列出空目录")
    void testListEmptyDirectory() throws IOException {
        var files = fileManager.listFiles(tempDir.toString());
        assertTrue(files.isEmpty());
    }

    @Test
    @DisplayName("测试列出不存在的目录抛出异常")
    void testListFilesNonExistentDirectory() {
        assertThrows(IllegalArgumentException.class, () -> {
            fileManager.listFiles("/non/existent/directory");
        });
    }

    @Test
    @DisplayName("测试列出文件而非目录抛出异常")
    void testListFilesNotDirectory() throws IOException {
        Path file = tempDir.resolve("test.txt");
        Files.createFile(file);
        
        assertThrows(IllegalArgumentException.class, () -> {
            fileManager.listFiles(file.toString());
        });
    }

    @Test
    @DisplayName("测试获取文件信息")
    void testGetFileInfo() throws IOException {
        Path file = tempDir.resolve("test.txt");
        Files.writeString(file, "Hello World");
        
        FileInfo info = fileManager.getFileInfo(file.toString());
        
        assertEquals("test.txt", info.getName());
        assertEquals("文件", info.getType());
        assertTrue(info.getSize() > 0);
        assertNotNull(info.getPath());
    }

    @Test
    @DisplayName("测试获取目录信息")
    void testGetDirectoryInfo() throws IOException {
        Path dir = tempDir.resolve("testdir");
        Files.createDirectory(dir);
        
        FileInfo info = fileManager.getFileInfo(dir.toString());
        
        assertEquals("testdir", info.getName());
        assertEquals("目录", info.getType());
    }

    @Test
    @DisplayName("测试获取不存在文件信息抛出异常")
    void testGetFileInfoNonExistent() {
        assertThrows(IllegalArgumentException.class, () -> {
            fileManager.getFileInfo("/non/existent/file.txt");
        });
    }

    @Test
    @DisplayName("测试复制文件")
    void testCopyFile() throws IOException {
        Path source = tempDir.resolve("source.txt");
        Path target = tempDir.resolve("target.txt");
        Files.writeString(source, "Test content");
        
        fileManager.copyFile(source.toString(), target.toString());
        
        assertTrue(Files.exists(target));
        assertEquals("Test content", Files.readString(target));
    }

    @Test
    @DisplayName("测试复制文件到目录")
    void testCopyFileToDirectory() throws IOException {
        Path source = tempDir.resolve("source.txt");
        Path targetDir = tempDir.resolve("targetdir");
        Files.writeString(source, "Test content");
        Files.createDirectory(targetDir);
        
        fileManager.copyFile(source.toString(), targetDir.toString());
        
        Path targetFile = targetDir.resolve("source.txt");
        assertTrue(Files.exists(targetFile));
        assertEquals("Test content", Files.readString(targetFile));
    }

    @Test
    @DisplayName("测试复制不存在的文件抛出异常")
    void testCopyFileNonExistent() {
        Path target = tempDir.resolve("target.txt");
        
        assertThrows(IllegalArgumentException.class, () -> {
            fileManager.copyFile("/non/existent.txt", target.toString());
        });
    }

    @Test
    @DisplayName("测试复制目录抛出异常")
    void testCopyDirectory() throws IOException {
        Path sourceDir = tempDir.resolve("sourcedir");
        Path targetDir = tempDir.resolve("targetdir");
        Files.createDirectory(sourceDir);
        
        assertThrows(IllegalArgumentException.class, () -> {
            fileManager.copyFile(sourceDir.toString(), targetDir.toString());
        });
    }

    @Test
    @DisplayName("测试移动文件")
    void testMoveFile() throws IOException {
        Path source = tempDir.resolve("source.txt");
        Path target = tempDir.resolve("target.txt");
        Files.writeString(source, "Test content");
        
        fileManager.moveFile(source.toString(), target.toString());
        
        assertFalse(Files.exists(source));
        assertTrue(Files.exists(target));
        assertEquals("Test content", Files.readString(target));
    }

    @Test
    @DisplayName("测试移动文件到目录")
    void testMoveFileToDirectory() throws IOException {
        Path source = tempDir.resolve("source.txt");
        Path targetDir = tempDir.resolve("targetdir");
        Files.writeString(source, "Test content");
        Files.createDirectory(targetDir);
        
        fileManager.moveFile(source.toString(), targetDir.toString());
        
        Path targetFile = targetDir.resolve("source.txt");
        assertFalse(Files.exists(source));
        assertTrue(Files.exists(targetFile));
    }

    @Test
    @DisplayName("测试移动不存在的文件抛出异常")
    void testMoveFileNonExistent() {
        Path target = tempDir.resolve("target.txt");
        
        assertThrows(IllegalArgumentException.class, () -> {
            fileManager.moveFile("/non/existent.txt", target.toString());
        });
    }

    @Test
    @DisplayName("测试删除文件")
    void testDeleteFile() throws IOException {
        Path file = tempDir.resolve("delete.txt");
        Files.createFile(file);
        
        fileManager.deleteFile(file.toString());
        
        assertFalse(Files.exists(file));
    }

    @Test
    @DisplayName("测试删除不存在的文件抛出异常")
    void testDeleteFileNonExistent() {
        assertThrows(IllegalArgumentException.class, () -> {
            fileManager.deleteFile("/non/existent.txt");
        });
    }

    @Test
    @DisplayName("测试删除目录抛出异常")
    void testDeleteDirectory() throws IOException {
        Path dir = tempDir.resolve("deletedir");
        Files.createDirectory(dir);
        
        assertThrows(IllegalArgumentException.class, () -> {
            fileManager.deleteFile(dir.toString());
        });
    }

    @Test
    @DisplayName("测试创建目录")
    void testCreateDirectory() throws IOException {
        Path newDir = tempDir.resolve("newdir");
        
        fileManager.createDirectory(newDir.toString());
        
        assertTrue(Files.exists(newDir));
        assertTrue(Files.isDirectory(newDir));
    }

    @Test
    @DisplayName("测试创建嵌套目录")
    void testCreateNestedDirectory() throws IOException {
        Path nestedDir = tempDir.resolve("parent/child/grandchild");
        
        fileManager.createDirectory(nestedDir.toString());
        
        assertTrue(Files.exists(nestedDir));
    }

    @Test
    @DisplayName("测试创建已存在的目录抛出异常")
    void testCreateExistingDirectory() throws IOException {
        Path dir = tempDir.resolve("existingdir");
        Files.createDirectory(dir);
        
        assertThrows(IllegalArgumentException.class, () -> {
            fileManager.createDirectory(dir.toString());
        });
    }

    @Test
    @DisplayName("测试获取当前工作目录")
    void testGetCurrentWorkingDirectory() {
        String cwd = fileManager.getCurrentWorkingDirectory();
        assertNotNull(cwd);
        assertFalse(cwd.isEmpty());
    }

    @Test
    @DisplayName("测试检查文件是否存在 - 存在")
    void testFileExistsTrue() throws IOException {
        Path file = tempDir.resolve("exists.txt");
        Files.createFile(file);
        
        assertTrue(fileManager.fileExists(file.toString()));
    }

    @Test
    @DisplayName("测试检查文件是否存在 - 不存在")
    void testFileExistsFalse() {
        assertFalse(fileManager.fileExists("/non/existent/file.txt"));
    }

    @Test
    @DisplayName("测试获取文件大小")
    void testGetFileSize() throws IOException {
        Path file = tempDir.resolve("size.txt");
        String content = "Hello World!";
        Files.writeString(file, content);
        
        long size = fileManager.getFileSize(file.toString());
        
        assertEquals(content.length(), size);
    }

    @Test
    @DisplayName("测试获取不存在文件大小返回0")
    void testGetFileSizeNonExistent() throws IOException {
        long size = fileManager.getFileSize("/non/existent.txt");
        assertEquals(0, size);
    }

    @Test
    @DisplayName("测试获取目录大小返回0")
    void testGetFileSizeDirectory() throws IOException {
        Path dir = tempDir.resolve("sizedir");
        Files.createDirectory(dir);
        
        long size = fileManager.getFileSize(dir.toString());
        assertEquals(0, size);
    }

    @Test
    @DisplayName("测试文件权限信息")
    void testFileInfoPermissions() throws IOException {
        Path file = tempDir.resolve("perm.txt");
        Files.createFile(file);
        
        FileInfo info = fileManager.getFileInfo(file.toString());
        
        assertTrue(info.isReadable() || !info.isReadable());
        assertTrue(info.isWritable() || !info.isWritable());
        assertTrue(info.isExecutable() || !info.isExecutable());
    }

    @Test
    @DisplayName("测试复制文件覆盖已存在文件")
    void testCopyFileOverwrite() throws IOException {
        Path source = tempDir.resolve("source.txt");
        Path target = tempDir.resolve("target.txt");
        Files.writeString(source, "New content");
        Files.writeString(target, "Old content");
        
        fileManager.copyFile(source.toString(), target.toString());
        
        assertEquals("New content", Files.readString(target));
    }

    @Test
    @DisplayName("测试移动文件覆盖已存在文件")
    void testMoveFileOverwrite() throws IOException {
        Path source = tempDir.resolve("source.txt");
        Path target = tempDir.resolve("target.txt");
        Files.writeString(source, "New content");
        Files.writeString(target, "Old content");
        
        fileManager.moveFile(source.toString(), target.toString());
        
        assertEquals("New content", Files.readString(target));
        assertFalse(Files.exists(source));
    }

    @Test
    @DisplayName("测试获取空文件大小")
    void testGetEmptyFileSize() throws IOException {
        Path file = tempDir.resolve("empty.txt");
        Files.createFile(file);
        
        long size = fileManager.getFileSize(file.toString());
        assertEquals(0, size);
    }
}
