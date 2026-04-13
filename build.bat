@echo off
echo 正在编译Java文件管理器...

if not exist "bin" mkdir bin

javac -d bin -sourcepath src src/com/filemanager/app/FileManagerApp.java

if %errorlevel% equ 0 (
    echo 编译成功！
    echo 编译后的类文件已保存到 bin 目录
) else (
    echo 编译失败！
    exit /b 1
)