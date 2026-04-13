package com.filemanager.core;

import com.filemanager.model.FileInfo;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 文件管理器类
 * 提供文件操作的核心功能
 */
public class FileManager {
    
    /**
     * 列出指定目录下的所有文件和目录
     */
    public List<FileInfo> listFiles(String directoryPath) throws IOException {
        Path path = Paths.get(directoryPath);
        
        if (!Files.exists(path)) {
            throw new IllegalArgumentException("目录不存在: " + directoryPath);
        }
        
        if (!Files.isDirectory(path)) {
            throw new IllegalArgumentException("路径不是目录: " + directoryPath);
        }
        
        List<FileInfo> fileList = new ArrayList<>();
        
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(path)) {
            for (Path filePath : stream) {
                fileList.add(createFileInfo(filePath));
            }
        }
        
        return fileList;
    }
    
    /**
     * 获取文件详细信息
     */
    public FileInfo getFileInfo(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        
        if (!Files.exists(path)) {
            throw new IllegalArgumentException("文件不存在: " + filePath);
        }
        
        return createFileInfo(path);
    }
    
    /**
     * 复制文件
     */
    public void copyFile(String sourcePath, String targetPath) throws IOException {
        Path source = Paths.get(sourcePath);
        Path target = Paths.get(targetPath);
        
        if (!Files.exists(source)) {
            throw new IllegalArgumentException("源文件不存在: " + sourcePath);
        }
        
        if (Files.isDirectory(source)) {
            throw new IllegalArgumentException("不支持复制目录: " + sourcePath);
        }
        
        if (Files.exists(target) && Files.isDirectory(target)) {
            target = target.resolve(source.getFileName());
        }
        
        Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
    }
    
    /**
     * 移动文件
     */
    public void moveFile(String sourcePath, String targetPath) throws IOException {
        Path source = Paths.get(sourcePath);
        Path target = Paths.get(targetPath);
        
        if (!Files.exists(source)) {
            throw new IllegalArgumentException("源文件不存在: " + sourcePath);
        }
        
        if (Files.exists(target) && Files.isDirectory(target)) {
            target = target.resolve(source.getFileName());
        }
        
        Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
    }
    
    /**
     * 删除文件
     */
    public void deleteFile(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        
        if (!Files.exists(path)) {
            throw new IllegalArgumentException("文件不存在: " + filePath);
        }
        
        if (Files.isDirectory(path)) {
            throw new IllegalArgumentException("不支持删除目录，请使用专门的目录删除方法: " + filePath);
        }
        
        Files.delete(path);
    }
    
    /**
     * 创建目录
     */
    public void createDirectory(String directoryPath) throws IOException {
        Path path = Paths.get(directoryPath);
        
        if (Files.exists(path)) {
            throw new IllegalArgumentException("目录已存在: " + directoryPath);
        }
        
        Files.createDirectories(path);
    }
    
    /**
     * 创建文件信息对象
     */
    private FileInfo createFileInfo(Path path) throws IOException {
        BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class);
        
        String name = path.getFileName().toString();
        String type = Files.isDirectory(path) ? "目录" : "文件";
        long size = attrs.size();
        long modifiedTime = attrs.lastModifiedTime().toMillis();
        boolean readable = Files.isReadable(path);
        boolean writable = Files.isWritable(path);
        boolean executable = Files.isExecutable(path);
        
        return new FileInfo(name, path.toString(), type, size, modifiedTime, readable, writable, executable);
    }
    
    /**
     * 获取当前工作目录
     */
    public String getCurrentWorkingDirectory() {
        return Paths.get(".").toAbsolutePath().normalize().toString();
    }
    
    /**
     * 检查文件是否存在
     */
    public boolean fileExists(String filePath) {
        return Files.exists(Paths.get(filePath));
    }
    
    /**
     * 获取文件大小（字节）
     */
    public long getFileSize(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        if (!Files.exists(path) || Files.isDirectory(path)) {
            return 0;
        }
        return Files.size(path);
    }
}