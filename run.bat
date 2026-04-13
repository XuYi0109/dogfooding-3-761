@echo off
echo 启动Java文件管理器...

if not exist "bin" (
    echo 错误: 请先运行 build.bat 编译程序
    exit /b 1
)

java -cp bin com.filemanager.app.FileManagerApp