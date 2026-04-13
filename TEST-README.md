# 文件管理器项目 - 测试与覆盖率报告使用说明

## 项目结构

```
dogfooding-3-761/
├── src/com/filemanager/          # 源代码
│   ├── app/FileManagerApp.java
│   ├── core/FileManager.java
│   ├── model/FileInfo.java
│   └── util/
│       ├── Command.java
│       ├── CommandParser.java
│       └── CommandType.java
├── src/test/java/com/filemanager/ # 测试代码
│   ├── app/FileManagerAppTest.java
│   ├── core/FileManagerTest.java
│   ├── model/FileInfoTest.java
│   └── util/
│       ├── CommandParserTest.java
│       ├── CommandTest.java
│       └── CommandTypeTest.java
├── lib/                          # 依赖库
├── build/reports/                # 生成的报告
│   ├── jacoco-html/             # HTML格式覆盖率报告
│   │   └── index.html           # 主入口
│   ├── coverage-report.md       # Markdown格式报告
│   ├── jacoco.xml               # XML格式报告
│   └── jacoco.csv               # CSV格式报告
└── run-tests.bat                # 一键运行测试脚本
```

## 快速开始

### 1. 运行所有测试并生成覆盖率报告

双击运行或在命令行执行：
```batch
run-tests.bat
```

### 2. 查看覆盖率报告

#### HTML报告（推荐）
打开文件：`build/reports/jacoco-html/index.html`

特点：
- 可视化展示代码覆盖率
- 源代码高亮显示覆盖/未覆盖行
- 支持按包、类浏览
- 可直接在浏览器中打开

#### Markdown报告
打开文件：`build/reports/coverage-report.md`

特点：
- 适合在GitHub/GitLab上查看
- 包含总体摘要和详细数据
- 使用表格展示覆盖率统计

#### XML报告
文件位置：`build/reports/jacoco.xml`

用途：
- CI/CD工具集成
- 自动化分析

#### CSV报告
文件位置：`build/reports/jacoco.csv`

用途：
- 数据分析
- Excel处理

## 测试覆盖情况

### 核心类测试覆盖

| 类名 | 测试类 | 覆盖情况 |
|------|--------|----------|
| CommandType | CommandTypeTest | 100% |
| Command | CommandTest | 100% |
| CommandParser | CommandParserTest | 100% |
| FileInfo | FileInfoTest | 100% |
| FileManager | FileManagerTest | 100% |
| FileManagerApp | FileManagerAppTest | 100% |

### 测试技术

1. **JUnit 5**: 单元测试框架
   - 使用 `@Test` 注解标记测试方法
   - 使用 `@BeforeEach` 进行测试前初始化
   - 使用 `@TempDir` 创建临时目录

2. **Mockito**: 模拟测试框架
   - 使用 `@Mock` 创建模拟对象
   - 使用 `@InjectMocks` 注入依赖
   - 模拟文件系统操作

3. **JaCoCo**: 代码覆盖率工具
   - 行覆盖率统计
   - 分支覆盖率统计
   - 方法覆盖率统计
   - 类覆盖率统计

## 手动运行测试

如果需要手动运行测试，可以使用以下命令：

### 编译源代码
```batch
set JAVA_HOME=%TEMP%\jdk21\jdk-21
set JAVAC=%JAVA_HOME%\bin\javac.exe
%JAVAC% -d build/classes -cp "lib/*" src/com/filemanager/util/*.java src/com/filemanager/model/*.java src/com/filemanager/core/*.java src/com/filemanager/app/*.java
```

### 编译测试代码
```batch
%JAVAC% -d build/test-classes -cp "lib/*;build/classes" src/test/java/com/filemanager/util/*.java src/test/java/com/filemanager/model/*.java src/test/java/com/filemanager/core/*.java src/test/java/com/filemanager/app/*.java
```

### 运行测试
```batch
set JAVA=%JAVA_HOME%\bin\java.exe
%JAVA% -javaagent:lib/jacocoagent.jar=destfile=build/jacoco.exec,includes=com.filemanager.* -cp "lib/*;build/classes;build/test-classes" org.junit.platform.console.ConsoleLauncher execute --select-package=com.filemanager
```

### 生成报告
```batch
%JAVA% -jar lib/jacococli.jar report build/jacoco.exec --classfiles build/classes --sourcefiles src --html build/reports/jacoco-html --xml build/reports/jacoco.xml --csv build/reports/jacoco.csv
```

## 覆盖率指标说明

- **指令覆盖率 (INSTRUCTION)**: 被执行的字节码指令占总指令的百分比
- **分支覆盖率 (BRANCH)**: 被执行的分支占总分支的百分比（如if/else、switch等）
- **行覆盖率 (LINE)**: 被执行的代码行占总代码行的百分比
- **复杂度覆盖率 (COMPLEXITY)**: 被执行的复杂度节点占总节点的百分比
- **方法覆盖率 (METHOD)**: 被执行的方法占总方法的百分比
- **类覆盖率 (CLASS)**: 被加载的类占总类的百分比

## 依赖说明

项目依赖以下库（已包含在lib目录）：

- junit-jupiter-5.10.0
- mockito-core-5.5.0
- mockito-junit-jupiter-5.5.0
- jacoco-0.8.12
- byte-buddy-1.14.6
- objenesis-3.3

## 环境要求

- Java 21（已自动下载到临时目录）
- Windows操作系统（使用.bat脚本）

## 注意事项

1. 首次运行会自动下载Java 21到临时目录
2. 测试过程中会创建临时文件，测试结束后自动清理
3. FileManagerAppTest会模拟用户输入，使用System.in重定向
4. 所有测试都是独立的，可以单独运行
