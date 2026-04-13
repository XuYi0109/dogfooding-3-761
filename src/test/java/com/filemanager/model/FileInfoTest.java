package com.filemanager.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * FileInfo类的单元测试
 */
class FileInfoTest {

    @Test
    void testConstructor() {
        FileInfo fileInfo = new FileInfo(
            "test.txt",
            "/home/user/test.txt",
            "文件",
            1024,
            1234567890L,
            true,
            true,
            false
        );

        assertEquals("test.txt", fileInfo.getName());
        assertEquals("/home/user/test.txt", fileInfo.getPath());
        assertEquals("文件", fileInfo.getType());
        assertEquals(1024, fileInfo.getSize());
        assertEquals(1234567890L, fileInfo.getModifiedTime());
        assertTrue(fileInfo.isReadable());
        assertTrue(fileInfo.isWritable());
        assertFalse(fileInfo.isExecutable());
    }

    @Test
    void testGetName() {
        FileInfo fileInfo = new FileInfo("document.pdf", "/docs/document.pdf", "文件", 0, 0, false, false, false);
        assertEquals("document.pdf", fileInfo.getName());
    }

    @Test
    void testGetPath() {
        FileInfo fileInfo = new FileInfo("file.txt", "/path/to/file.txt", "文件", 0, 0, false, false, false);
        assertEquals("/path/to/file.txt", fileInfo.getPath());
    }

    @Test
    void testGetType() {
        FileInfo fileInfo = new FileInfo("folder", "/path/folder", "目录", 0, 0, false, false, false);
        assertEquals("目录", fileInfo.getType());
    }

    @Test
    void testGetSize() {
        FileInfo fileInfo = new FileInfo("large.bin", "/path/large.bin", "文件", 1073741824L, 0, false, false, false);
        assertEquals(1073741824L, fileInfo.getSize());
    }

    @Test
    void testGetModifiedTime() {
        long currentTime = System.currentTimeMillis();
        FileInfo fileInfo = new FileInfo("test.txt", "/test.txt", "文件", 0, currentTime, false, false, false);
        assertEquals(currentTime, fileInfo.getModifiedTime());
    }

    @Test
    void testIsReadable() {
        FileInfo readableFile = new FileInfo("readable.txt", "/readable.txt", "文件", 0, 0, true, false, false);
        assertTrue(readableFile.isReadable());

        FileInfo nonReadableFile = new FileInfo("nonreadable.txt", "/nonreadable.txt", "文件", 0, 0, false, false, false);
        assertFalse(nonReadableFile.isReadable());
    }

    @Test
    void testIsWritable() {
        FileInfo writableFile = new FileInfo("writable.txt", "/writable.txt", "文件", 0, 0, false, true, false);
        assertTrue(writableFile.isWritable());

        FileInfo nonWritableFile = new FileInfo("nonwritable.txt", "/nonwritable.txt", "文件", 0, 0, false, false, false);
        assertFalse(nonWritableFile.isWritable());
    }

    @Test
    void testIsExecutable() {
        FileInfo executableFile = new FileInfo("script.sh", "/script.sh", "文件", 0, 0, false, false, true);
        assertTrue(executableFile.isExecutable());

        FileInfo nonExecutableFile = new FileInfo("doc.txt", "/doc.txt", "文件", 0, 0, false, false, false);
        assertFalse(nonExecutableFile.isExecutable());
    }

    @Test
    void testGetFormattedSizeBytes() {
        FileInfo fileInfo = new FileInfo("small.txt", "/small.txt", "文件", 512, 0, false, false, false);
        assertEquals("512 B", fileInfo.getFormattedSize());
    }

    @Test
    void testGetFormattedSizeExactly1023Bytes() {
        FileInfo fileInfo = new FileInfo("file.txt", "/file.txt", "文件", 1023, 0, false, false, false);
        assertEquals("1023 B", fileInfo.getFormattedSize());
    }

    @Test
    void testGetFormattedSizeExactly1024Bytes() {
        FileInfo fileInfo = new FileInfo("file.txt", "/file.txt", "文件", 1024, 0, false, false, false);
        assertEquals("1.0 KB", fileInfo.getFormattedSize());
    }

    @Test
    void testGetFormattedSizeKilobytes() {
        FileInfo fileInfo = new FileInfo("medium.txt", "/medium.txt", "文件", 15360, 0, false, false, false);
        assertEquals("15.0 KB", fileInfo.getFormattedSize());
    }

    @Test
    void testGetFormattedSizeExactlyOneKB() {
        FileInfo fileInfo = new FileInfo("file.txt", "/file.txt", "文件", 1024, 0, false, false, false);
        assertEquals("1.0 KB", fileInfo.getFormattedSize());
    }

    @Test
    void testGetFormattedSizeAlmostOneMB() {
        FileInfo fileInfo = new FileInfo("file.txt", "/file.txt", "文件", 1048575, 0, false, false, false);
        assertEquals("1024.0 KB", fileInfo.getFormattedSize());
    }

    @Test
    void testGetFormattedSizeExactlyOneMB() {
        FileInfo fileInfo = new FileInfo("file.txt", "/file.txt", "文件", 1048576, 0, false, false, false);
        assertEquals("1.0 MB", fileInfo.getFormattedSize());
    }

    @Test
    void testGetFormattedSizeMegabytes() {
        FileInfo fileInfo = new FileInfo("large.zip", "/large.zip", "文件", 5242880, 0, false, false, false);
        assertEquals("5.0 MB", fileInfo.getFormattedSize());
    }

    @Test
    void testGetFormattedSizeExactlyOneGB() {
        FileInfo fileInfo = new FileInfo("file.txt", "/file.txt", "文件", 1073741824L, 0, false, false, false);
        assertEquals("1.0 GB", fileInfo.getFormattedSize());
    }

    @Test
    void testGetFormattedSizeGigabytes() {
        FileInfo fileInfo = new FileInfo("huge.iso", "/huge.iso", "文件", 2147483648L, 0, false, false, false);
        assertEquals("2.0 GB", fileInfo.getFormattedSize());
    }

    @Test
    void testGetFormattedSizeZero() {
        FileInfo fileInfo = new FileInfo("empty.txt", "/empty.txt", "文件", 0, 0, false, false, false);
        assertEquals("0 B", fileInfo.getFormattedSize());
    }

    @Test
    void testGetFormattedModifiedTime() {
        long epochMillis = 1609459200000L; // 2021-01-01 00:00:00 UTC
        FileInfo fileInfo = new FileInfo("test.txt", "/test.txt", "文件", 0, epochMillis, false, false, false);
        String formattedTime = fileInfo.getFormattedModifiedTime();
        assertNotNull(formattedTime);
        assertTrue(formattedTime.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"));
    }

    @Test
    void testGetFormattedModifiedTimeWithCurrentTime() {
        long currentTime = System.currentTimeMillis();
        FileInfo fileInfo = new FileInfo("test.txt", "/test.txt", "文件", 0, currentTime, false, false, false);
        String formattedTime = fileInfo.getFormattedModifiedTime();
        assertNotNull(formattedTime);
        assertTrue(formattedTime.contains("-"));
        assertTrue(formattedTime.contains(":"));
    }

    @Test
    void testToString() {
        FileInfo fileInfo = new FileInfo(
            "document.pdf",
            "/docs/document.pdf",
            "文件",
            2048,
            1609459200000L,
            true,
            true,
            false
        );

        String result = fileInfo.toString();
        assertTrue(result.contains("document.pdf"));
        assertTrue(result.contains("文件"));
        assertTrue(result.contains("2.0 KB"));
    }

    @Test
    void testToStringWithDirectory() {
        FileInfo fileInfo = new FileInfo(
            "projects",
            "/home/user/projects",
            "目录",
            4096,
            1609459200000L,
            true,
            true,
            true
        );

        String result = fileInfo.toString();
        assertTrue(result.contains("projects"));
        assertTrue(result.contains("目录"));
    }

    @Test
    void testAllPermissionCombinations() {
        FileInfo file1 = new FileInfo("f1", "/f1", "文件", 0, 0, true, true, true);
        assertTrue(file1.isReadable() && file1.isWritable() && file1.isExecutable());

        FileInfo file2 = new FileInfo("f2", "/f2", "文件", 0, 0, false, false, false);
        assertFalse(file2.isReadable() || file2.isWritable() || file2.isExecutable());

        FileInfo file3 = new FileInfo("f3", "/f3", "文件", 0, 0, true, false, true);
        assertTrue(file3.isReadable() && file3.isExecutable());
        assertFalse(file3.isWritable());

        FileInfo file4 = new FileInfo("f4", "/f4", "文件", 0, 0, false, true, false);
        assertFalse(file4.isReadable() || file4.isExecutable());
        assertTrue(file4.isWritable());
    }
}
