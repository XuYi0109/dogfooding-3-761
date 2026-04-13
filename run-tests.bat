@echo off
echo 正在运行测试并生成覆盖率报告...
echo ==============================================

set JAVA_HOME=C:\Program Files\Java\jdk-26
set PATH=%JAVA_HOME%\bin;%PATH%

if not exist "test-bin" mkdir test-bin
if not exist "coverage-report" mkdir coverage-report

echo.
echo 编译源代码...
javac -d bin -sourcepath src src/com/filemanager/app/FileManagerApp.java src/com/filemanager/core/FileManager.java src/com/filemanager/model/FileInfo.java src/com/filemanager/util/Command.java src/com/filemanager/util/CommandParser.java src/com/filemanager/util/CommandType.java

if %errorlevel% neq 0 (
    echo 源代码编译失败!
    exit /b 1
)
echo 源代码编译成功!

echo.
echo 编译测试代码...
javac -cp "bin;lib/*" -d test-bin test/com/filemanager/model/FileInfoTest.java test/com/filemanager/util/CommandTest.java test/com/filemanager/util/CommandParserTest.java test/com/filemanager/core/FileManagerTest.java test/com/filemanager/app/FileManagerAppTest.java 2>&1

if %errorlevel% neq 0 (
    echo 测试代码编译失败!
    exit /b 1
)
echo 测试代码编译成功!

echo.
echo 运行测试...
java -cp "bin;test-bin;lib/*" org.junit.platform.console.ConsoleLauncher --scan-classpath --details=verbose

echo.
echo ==============================================
echo 测试完成!
echo 覆盖率HTML报告位于: coverage-report\index.html
echo Markdown覆盖率报告: coverage-report\coverage-report.md
echo ==============================================
