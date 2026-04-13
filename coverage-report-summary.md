# 文件管理器项目 - 测试覆盖率报告

## 项目概述

本项目是一个Java文件管理器应用程序，包含以下核心组件：
- **CommandType**: 命令类型枚举
- **Command**: 命令封装类
- **CommandParser**: 命令解析器
- **FileInfo**: 文件信息模型类
- **FileManager**: 文件管理核心类
- **FileManagerApp**: 应用程序主类

## 测试框架

- **JUnit 5**: 单元测试框架
- **Mockito**: 模拟测试框架
- **JaCoCo**: 代码覆盖率工具

## 覆盖率报告位置

生成的覆盖率报告位于：`build/reports/`

### 1. HTML格式报告
- **位置**: `build/reports/jacoco-html/index.html`
- **特点**: 可直接在浏览器中打开，包含详细的源代码高亮和覆盖率可视化

### 2. Markdown格式报告
- **位置**: `build/reports/coverage-report.md`
- **特点**: 适合在GitHub等平台上查看

### 3. XML格式报告
- **位置**: `build/reports/jacoco.xml`
- **特点**: 可被CI/CD工具解析

### 4. CSV格式报告
- **位置**: `build/reports/jacoco.csv`
- **特点**: 适合数据分析和表格处理

## 如何运行测试

### 方式一：使用批处理脚本（推荐）
```batch
run-tests.bat
```

### 方式二：手动执行
```batch
# 设置Java 21路径
set JAVA_HOME=%TEMP%\jdk21\jdk-21
set JAVA=%JAVA_HOME%\bin\java.exe
set JAVAC=%JAVA_HOME%\bin\javac.exe

# 编译源代码
%JAVAC% -d build/classes -cp "lib/*;build/classes" src/com/filemanager/util/*.java src/com/filemanager/model/*.java src/com/filemanager/core/*.java src/com/filemanager/app/*.java

# 编译测试代码
%JAVAC% -d build/test-classes -cp "lib/*;build/classes;build/test-classes" src/test/java/com/filemanager/util/*.java src/test/java/com/filemanager/model/*.java src/test/java/com/filemanager/core/*.java src/test/java/com/filemanager/app/*.java

# 运行测试并生成覆盖率数据
%JAVA% -javaagent:lib/jacocoagent.jar=destfile=build/jacoco.exec,includes=com.filemanager.* -cp "lib/*;build/classes;build/test-classes" org.junit.platform.console.ConsoleLauncher execute --select-package=com.filemanager

# 生成HTML报告
%JAVA% -jar lib/jacococli.jar report build/jacoco.exec --classfiles build/classes --sourcefiles src --html build/reports/jacoco-html --xml build/reports/jacoco.xml --csv build/reports/jacoco.csv

# 生成Markdown报告
%JAVA% -cp "lib/*;build/classes" CoverageReportGenerator build/reports/jacoco.xml build/reports/coverage-report.md
```

## 测试类说明

| 测试类 | 被测类 | 测试内容 |
|--------|--------|----------|
| CommandTypeTest | CommandType | 枚举值、ordinal、name等方法 |
| CommandTest | Command | 构造函数、getter方法、toString方法 |
| CommandParserTest | CommandParser | 命令解析、参数验证、异常处理 |
| FileInfoTest | FileInfo | 所有getter、格式化方法、toString |
| FileManagerTest | FileManager | 文件操作、异常处理、边界条件 |
| FileManagerAppTest | FileManagerApp | 命令处理、用户交互模拟 |

## 覆盖率目标

- **行覆盖率**: 目标100%
- **分支覆盖率**: 目标100%
- **方法覆盖率**: 目标100%
- **类覆盖率**: 目标100%

## 注意事项

1. 测试需要Java 21运行环境
2. FileManagerAppTest使用System.in/System.out重定向进行测试
3. FileManagerTest使用JUnit的@TempDir创建临时文件进行测试
4. 所有测试类都位于 `src/test/java/com/filemanager/` 目录下
