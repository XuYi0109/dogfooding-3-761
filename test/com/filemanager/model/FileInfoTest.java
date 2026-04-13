package com.filemanager.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("FileInfo 测试类")
class FileInfoTest {

    @Test
    @DisplayName("测试构造函数和getter方法")
    void testConstructorAndGetters() {
        FileInfo fileInfo = new FileInfo("test.txt", "/path/test.txt", "文件", 
                1024, 1609459200000L, true, false, true);
        
        assertEquals("test.txt", fileInfo.getName());
        assertEquals("/path/test.txt", fileInfo.getPath());
        assertEquals("文件", fileInfo.getType());
        assertEquals(1024, fileInfo.getSize());
        assertEquals(1609459200000L, fileInfo.getModifiedTime());
        assertTrue(fileInfo.isReadable());
        assertFalse(fileInfo.isWritable());
        assertTrue(fileInfo.isExecutable());
    }

    @Test
    @DisplayName("测试格式化大小 - 字节")
    void testGetFormattedSizeBytes() {
        FileInfo fileInfo = new FileInfo("test.txt", "/path/test.txt", "文件", 
                512, 1609459200000L, true, true, false);
        assertEquals("512 B", fileInfo.getFormattedSize());
    }

    @Test
    @DisplayName("测试格式化大小 - KB")
    void testGetFormattedSizeKB() {
        FileInfo fileInfo = new FileInfo("test.txt", "/path/test.txt", "文件", 
                2048, 1609459200000L, true, true, false);
        assertEquals("2.0 KB", fileInfo.getFormattedSize());
    }

    @Test
    @DisplayName("测试格式化大小 - MB")
    void testGetFormattedSizeMB() {
        FileInfo fileInfo = new FileInfo("test.txt", "/path/test.txt", "文件", 
                3 * 1024 * 1024, 1609459200000L, true, true, false);
        assertEquals("3.0 MB", fileInfo.getFormattedSize());
    }

    @Test
    @DisplayName("测试格式化大小 - GB")
    void testGetFormattedSizeGB() {
        FileInfo fileInfo = new FileInfo("test.txt", "/path/test.txt", "文件", 
                2L * 1024 * 1024 * 1024, 1609459200000L, true, true, false);
        assertEquals("2.0 GB", fileInfo.getFormattedSize());
    }

    @Test
    @DisplayName("测试格式化大小 - 边界值1023字节")
    void testGetFormattedSizeBoundary1023() {
        FileInfo fileInfo = new FileInfo("test.txt", "/path/test.txt", "文件", 
                1023, 1609459200000L, true, true, false);
        assertEquals("1023 B", fileInfo.getFormattedSize());
    }

    @Test
    @DisplayName("测试格式化大小 - 边界值1024字节")
    void testGetFormattedSizeBoundary1024() {
        FileInfo fileInfo = new FileInfo("test.txt", "/path/test.txt", "文件", 
                1024, 1609459200000L, true, true, false);
        assertEquals("1.0 KB", fileInfo.getFormattedSize());
    }

    @Test
    @DisplayName("测试格式化大小 - 边界值1MB-1")
    void testGetFormattedSizeBoundary1MB() {
        FileInfo fileInfo = new FileInfo("test.txt", "/path/test.txt", "文件", 
                1024 * 1024 - 1, 1609459200000L, true, true, false);
        String formattedSize = fileInfo.getFormattedSize();
        assertTrue(formattedSize.contains("KB"));
    }

    @Test
    @DisplayName("测试格式化修改时间")
    void testGetFormattedModifiedTime() {
        FileInfo fileInfo = new FileInfo("test.txt", "/path/test.txt", "文件", 
                1024, 1609459200000L, true, true, false);
        String formattedTime = fileInfo.getFormattedModifiedTime();
        assertNotNull(formattedTime);
        assertTrue(formattedTime.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"));
    }

    @Test
    @DisplayName("测试toString方法")
    void testToString() {
        FileInfo fileInfo = new FileInfo("test.txt", "/path/test.txt", "文件", 
                1024, 1609459200000L, true, true, false);
        String result = fileInfo.toString();
        assertTrue(result.contains("test.txt"));
        assertTrue(result.contains("文件"));
        assertTrue(result.contains("FileInfo"));
    }

    @Test
    @DisplayName("测试零大小文件")
    void testZeroSize() {
        FileInfo fileInfo = new FileInfo("empty.txt", "/path/empty.txt", "文件", 
                0, 1609459200000L, true, true, false);
        assertEquals("0 B", fileInfo.getFormattedSize());
    }

    @Test
    @DisplayName("测试目录类型")
    void testDirectoryType() {
        FileInfo fileInfo = new FileInfo("mydir", "/path/mydir", "目录", 
                0, 1609459200000L, true, true, true);
        assertEquals("目录", fileInfo.getType());
        assertEquals("0 B", fileInfo.getFormattedSize());
    }

    @Test
    @DisplayName("测试所有权限为false")
    void testAllPermissionsFalse() {
        FileInfo fileInfo = new FileInfo("test.txt", "/path/test.txt", "文件", 
                100, 1609459200000L, false, false, false);
        assertFalse(fileInfo.isReadable());
        assertFalse(fileInfo.isWritable());
        assertFalse(fileInfo.isExecutable());
    }

    @Test
    @DisplayName("测试所有权限为true")
    void testAllPermissionsTrue() {
        FileInfo fileInfo = new FileInfo("test.txt", "/path/test.txt", "文件", 
                100, 1609459200000L, true, true, true);
        assertTrue(fileInfo.isReadable());
        assertTrue(fileInfo.isWritable());
        assertTrue(fileInfo.isExecutable());
    }
}
