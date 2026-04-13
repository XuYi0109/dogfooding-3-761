# Java 文件管理器命令行工具

一个专业的Java命令行文件管理工具，采用标准的面向对象设计和分层架构。

## 功能特性

- 📁 **文件列表查看** - 显示目录内容，包含名称、类型、大小、修改时间
- ℹ️ **文件信息显示** - 展示文件的详细属性和权限信息
- 📋 **文件复制** - 支持文件的复制操作
- 🚚 **文件移动** - 支持文件的移动/重命名操作
- 🗑️ **文件删除** - 安全删除文件（带确认提示）
- 📂 **目录创建** - 创建新目录
- 🔒 **权限检查** - 自动检测文件读写执行权限

## 项目结构

```
file-manager/
├── src/
│   └── com/
│       └── filemanager/
│           ├── app/              # 应用程序层
│           │   └── FileManagerApp.java
│           ├── core/             # 核心业务逻辑层
│           │   └── FileManager.java
│           ├── model/            # 数据模型层
│           │   └── FileInfo.java
│           └── util/             # 工具类层
│               ├── Command.java
│               ├── CommandParser.java
│               └── CommandType.java
├── bin/                          # 编译输出目录
├── lib/                          # 依赖库目录
├── build.bat                     # 编译脚本
├── run.bat                       # 运行脚本
└── README.md                     # 项目说明文档
```

## 环境要求

- JDK 11 或更高版本
- Windows 操作系统

## 快速开始

### 1. 编译项目

**方法一：使用编译脚本**
```bash
build.bat
```

**方法二：手动编译**
```bash
javac -d bin -sourcepath src src/com/filemanager/app/FileManagerApp.java
```

### 2. 运行程序

**方法一：使用运行脚本**
```bash
run.bat
```

**方法二：手动运行**
```bash
java -cp bin com.filemanager.app.FileManagerApp
```

## 使用说明

程序启动后，您将看到命令提示符 `file-manager>`，可以输入以下命令进行操作：

| 命令 | 语法 | 说明 |
|------|------|------|
| `list` | `list [目录路径]` | 列出目录内容，不指定路径则显示当前目录 |
| `info` | `info <文件路径>` | 显示指定文件的详细信息 |
| `copy` | `copy <源文件> <目标文件>` | 复制文件到目标位置 |
| `move` | `move <源文件> <目标文件>` | 移动文件到目标位置 |
| `delete` | `delete <文件路径>` | 删除指定文件（带确认提示） |
| `mkdir` | `mkdir <目录路径>` | 创建新目录 |
| `exit` | `exit` | 退出程序 |

### 命令示例

```bash
file-manager> list                    # 列出当前目录
file-manager> list src                # 列出src目录
file-manager> info build.bat          # 查看build.bat文件信息
file-manager> copy a.txt b.txt        # 复制文件
file-manager> mkdir test              # 创建test目录
file-manager> delete test.txt         # 删除文件（需要确认）
file-manager> exit                    # 退出程序
```

## 架构设计

### 分层架构

| 层级 | 包名 | 职责 |
|------|------|------|
| 应用层 | `com.filemanager.app` | 用户交互、命令分发、程序入口 |
| 核心层 | `com.filemanager.core` | 文件操作核心业务逻辑 |
| 模型层 | `com.filemanager.model` | 数据封装、值对象 |
| 工具层 | `com.filemanager.util` | 命令解析、通用工具 |

### 核心类说明

#### 1. FileManagerApp (应用层)
- 程序主入口
- 提供命令行交互界面
- 负责命令分发和用户输入处理

#### 2. FileManager (核心层)
- 封装所有文件系统操作
- 使用Java NIO API实现高性能文件操作
- 提供完整的异常处理机制

#### 3. FileInfo (模型层)
- 封装文件的所有属性信息
- 提供格式化的大小和时间显示
- 包含文件权限信息

#### 4. CommandParser (工具层)
- 解析用户输入的命令字符串
- 命令参数验证
- 类型安全的命令转换

#### 5. Command (工具层)
- 封装命令类型和参数
- 提供统一的命令数据结构

#### 6. CommandType (工具层)
- 枚举类型定义所有支持的命令
- 确保命令类型安全

## 技术特点

- ✅ **面向对象设计** - 封装、继承、多态的完整应用
- ✅ **分层架构** - 职责清晰，便于维护和扩展
- ✅ **标准包结构** - 采用反向域名命名规范
- ✅ **异常处理** - 完善的错误处理和用户提示
- ✅ **类型安全** - 使用枚举确保命令类型安全
- ✅ **Java NIO** - 使用现代文件API，性能优异
- ✅ **格式化输出** - 友好的用户界面和表格显示
- ✅ **安全删除** - 删除操作带确认，防止误操作

## 代码规范

- 遵循Java编码规范
- 类和方法使用Javadoc注释
- 采用驼峰命名法
- 包名全部小写
- 常量全部大写

## 扩展方向

1. 增加文件搜索功能
2. 增加文件压缩/解压功能
3. 增加文件内容预览
4. 支持通配符操作
5. 增加批量操作支持
6. 增加配置文件支持

## 许可证

本项目仅供学习和参考使用。
