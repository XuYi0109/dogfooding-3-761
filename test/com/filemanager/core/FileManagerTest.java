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

class FileManagerTest {

    private FileManager fileManager;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        fileManager = new FileManager();
    }

    @Test
    void testGetCurrentWorkingDirectory() {
        String cwd = fileManager.getCurrentWorkingDirectory();
        assertNotNull(cwd);
        assertFalse(cwd.isEmpty());
    }

    @Test
    void testFileExists() {
        assertTrue(fileManager.fileExists(tempDir.toString()));
        assertFalse(fileManager.fileExists(tempDir.resolve("nonexistent").toString()));
    }

    @Test
    void testListFilesDirectoryNotExists() {
        assertThrows(IllegalArgumentException.class, () -> fileManager.listFiles(tempDir.resolve("nonexistent").toString()));
    }

    @Test
    void testListFilesNotDirectory() throws IOException {
        Path file = tempDir.resolve("test.txt");
        Files.createFile(file);
        assertThrows(IllegalArgumentException.class, () -> fileManager.listFiles(file.toString()));
    }

    @Test
    void testListFiles() throws IOException {
        Path file1 = tempDir.resolve("file1.txt");
        Path file2 = tempDir.resolve("file2.txt");
        Path subDir = tempDir.resolve("subdir");
        Files.createFile(file1);
        Files.createFile(file2);
        Files.createDirectory(subDir);

        List<FileInfo> files = fileManager.listFiles(tempDir.toString());

        assertEquals(3, files.size());
    }

    @Test
    void testListFilesEmptyDirectory() throws IOException {
        List<FileInfo> files = fileManager.listFiles(tempDir.toString());
        assertTrue(files.isEmpty());
    }

    @Test
    void testGetFileInfoNotExists() {
        assertThrows(IllegalArgumentException.class, () -> fileManager.getFileInfo(tempDir.resolve("nonexistent").toString()));
    }

    @Test
    void testGetFileInfo() throws IOException {
        Path file = tempDir.resolve("test.txt");
        Files.write(file, "Hello World".getBytes());

        FileInfo info = fileManager.getFileInfo(file.toString());

        assertEquals("test.txt", info.getName());
        assertEquals("文件", info.getType());
        assertTrue(info.getSize() > 0);
    }

    @Test
    void testGetFileSizeNotExists() throws IOException {
        assertEquals(0, fileManager.getFileSize(tempDir.resolve("nonexistent").toString()));
    }

    @Test
    void testGetFileSizeIsDirectory() throws IOException {
        assertEquals(0, fileManager.getFileSize(tempDir.toString()));
    }

    @Test
    void testGetFileSize() throws IOException {
        Path file = tempDir.resolve("test.txt");
        Files.write(file, "Hello World".getBytes());

        long size = fileManager.getFileSize(file.toString());
        assertEquals(11, size);
    }

    @Test
    void testCopyFileSourceNotExists() {
        assertThrows(IllegalArgumentException.class, () -> fileManager.copyFile("nonexistent", "target"));
    }

    @Test
    void testCopyDirectory() {
        assertThrows(IllegalArgumentException.class, () -> fileManager.copyFile(tempDir.toString(), "target"));
    }

    @Test
    void testCopyFile() throws IOException {
        Path source = tempDir.resolve("source.txt");
        Path target = tempDir.resolve("target.txt");
        Files.write(source, "Hello".getBytes());

        fileManager.copyFile(source.toString(), target.toString());

        assertTrue(Files.exists(target));
        assertArrayEquals("Hello".getBytes(), Files.readAllBytes(target));
    }

    @Test
    void testCopyFileToDirectory() throws IOException {
        Path source = tempDir.resolve("source.txt");
        Path targetDir = tempDir.resolve("targetDir");
        Files.createDirectory(targetDir);
        Files.write(source, "Hello".getBytes());

        fileManager.copyFile(source.toString(), targetDir.toString());

        Path targetFile = targetDir.resolve("source.txt");
        assertTrue(Files.exists(targetFile));
    }

    @Test
    void testMoveFileSourceNotExists() {
        assertThrows(IllegalArgumentException.class, () -> fileManager.moveFile("nonexistent", "target"));
    }

    @Test
    void testMoveFile() throws IOException {
        Path source = tempDir.resolve("source.txt");
        Path target = tempDir.resolve("target.txt");
        Files.write(source, "Hello".getBytes());

        fileManager.moveFile(source.toString(), target.toString());

        assertFalse(Files.exists(source));
        assertTrue(Files.exists(target));
    }

    @Test
    void testMoveFileToDirectory() throws IOException {
        Path source = tempDir.resolve("source.txt");
        Path targetDir = tempDir.resolve("targetDir");
        Files.createDirectory(targetDir);
        Files.write(source, "Hello".getBytes());

        fileManager.moveFile(source.toString(), targetDir.toString());

        assertFalse(Files.exists(source));
        assertTrue(Files.exists(targetDir.resolve("source.txt")));
    }

    @Test
    void testDeleteFileNotExists() {
        assertThrows(IllegalArgumentException.class, () -> fileManager.deleteFile("nonexistent"));
    }

    @Test
    void testDeleteDirectory() {
        assertThrows(IllegalArgumentException.class, () -> fileManager.deleteFile(tempDir.toString()));
    }

    @Test
    void testDeleteFile() throws IOException {
        Path file = tempDir.resolve("toDelete.txt");
        Files.createFile(file);

        fileManager.deleteFile(file.toString());

        assertFalse(Files.exists(file));
    }

    @Test
    void testCreateDirectoryAlreadyExists() {
        assertThrows(IllegalArgumentException.class, () -> fileManager.createDirectory(tempDir.toString()));
    }

    @Test
    void testCreateDirectory() throws IOException {
        Path newDir = tempDir.resolve("newDir");

        fileManager.createDirectory(newDir.toString());

        assertTrue(Files.exists(newDir));
        assertTrue(Files.isDirectory(newDir));
    }

    @Test
    void testCreateNestedDirectories() throws IOException {
        Path nestedDir = tempDir.resolve("level1").resolve("level2").resolve("level3");

        fileManager.createDirectory(nestedDir.toString());

        assertTrue(Files.exists(nestedDir));
    }
}
