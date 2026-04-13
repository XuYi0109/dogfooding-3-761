package com.filemanager.model;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * 文件信息类
 * 封装文件的详细信息
 */
public class FileInfo {
    private String name;
    private String path;
    private String type;
    private long size;
    private long modifiedTime;
    private boolean readable;
    private boolean writable;
    private boolean executable;
    
    public FileInfo(String name, String path, String type, long size, long modifiedTime, 
                   boolean readable, boolean writable, boolean executable) {
        this.name = name;
        this.path = path;
        this.type = type;
        this.size = size;
        this.modifiedTime = modifiedTime;
        this.readable = readable;
        this.writable = writable;
        this.executable = executable;
    }
    
    public String getName() {
        return name;
    }
    
    public String getPath() {
        return path;
    }
    
    public String getType() {
        return type;
    }
    
    public long getSize() {
        return size;
    }
    
    public long getModifiedTime() {
        return modifiedTime;
    }
    
    public boolean isReadable() {
        return readable;
    }
    
    public boolean isWritable() {
        return writable;
    }
    
    public boolean isExecutable() {
        return executable;
    }
    
    /**
     * 获取格式化后的文件大小
     */
    public String getFormattedSize() {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.1f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.1f MB", size / (1024.0 * 1024.0));
        } else {
            return String.format("%.1f GB", size / (1024.0 * 1024.0 * 1024.0));
        }
    }
    
    /**
     * 获取格式化后的修改时间
     */
    public String getFormattedModifiedTime() {
        LocalDateTime dateTime = LocalDateTime.ofInstant(
            Instant.ofEpochMilli(modifiedTime), ZoneId.systemDefault());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return dateTime.format(formatter);
    }
    
    @Override
    public String toString() {
        return String.format("FileInfo{name='%s', type='%s', size=%s, modified=%s}",
                name, type, getFormattedSize(), getFormattedModifiedTime());
    }
}