package com.filemanager.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class FileInfoTest {

    @Test
    void testConstructorAndGetters() {
        FileInfo fileInfo = new FileInfo(
                "test.txt",
                "/path/test.txt",
                "文件",
                1024,
                1617235200000L,
                true,
                true,
                false
        );

        assertEquals("test.txt", fileInfo.getName());
        assertEquals("/path/test.txt", fileInfo.getPath());
        assertEquals("文件", fileInfo.getType());
        assertEquals(1024, fileInfo.getSize());
        assertEquals(1617235200000L, fileInfo.getModifiedTime());
        assertTrue(fileInfo.isReadable());
        assertTrue(fileInfo.isWritable());
        assertFalse(fileInfo.isExecutable());
    }

    @ParameterizedTest
    @CsvSource({
            "512, '512 B'",
            "1536, '1.5 KB'",
            "1572864, '1.5 MB'",
            "1610612736, '1.5 GB'"
    })
    void testGetFormattedSize(long size, String expected) {
        FileInfo fileInfo = new FileInfo(
                "test.txt", "/path/test.txt", "文件", size,
                1617235200000L, true, true, false
        );
        assertEquals(expected, fileInfo.getFormattedSize());
    }

    @Test
    void testGetFormattedModifiedTime() {
        FileInfo fileInfo = new FileInfo(
                "test.txt", "/path/test.txt", "文件", 1024,
                1617235200000L, true, true, false
        );
        String formattedTime = fileInfo.getFormattedModifiedTime();
        assertNotNull(formattedTime);
        assertFalse(formattedTime.isEmpty());
        assertTrue(formattedTime.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"));
    }

    @Test
    void testToString() {
        FileInfo fileInfo = new FileInfo(
                "test.txt", "/path/test.txt", "文件", 1024,
                1617235200000L, true, true, false
        );
        String toString = fileInfo.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("test.txt"));
        assertTrue(toString.contains("文件"));
    }
}
