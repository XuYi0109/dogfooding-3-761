@echo off
setlocal EnableDelayedExpansion

echo ==========================================
echo File Manager Test Runner with JaCoCo Coverage
echo ==========================================

set JAVA_HOME=%TEMP%\jdk21\jdk-21
set JAVA=%JAVA_HOME%\bin\java.exe
set JAVAC=%JAVA_HOME%\bin\javac.exe

set LIB_DIR=lib
set SRC_DIR=src
set TEST_DIR=src\test\java
set BUILD_DIR=build
set CLASSES_DIR=%BUILD_DIR%\classes
set TEST_CLASSES_DIR=%BUILD_DIR%\test-classes
set REPORTS_DIR=%BUILD_DIR%\reports
set JACOCO_EXEC=%BUILD_DIR%\jacoco.exec

rem Create directories
if not exist %CLASSES_DIR% mkdir %CLASSES_DIR%
if not exist %TEST_CLASSES_DIR% mkdir %TEST_CLASSES_DIR%
if not exist %REPORTS_DIR% mkdir %REPORTS_DIR%

rem Build classpath
set CP=
for %%f in (%LIB_DIR%\*.jar) do set CP=!CP!%%f;
set CP=%CP%%CLASSES_DIR%;%TEST_CLASSES_DIR%

echo.
echo [1/5] Compiling source files...
%JAVAC% -d %CLASSES_DIR% -cp %CP% %SRC_DIR%\com\filemanager\util\*.java %SRC_DIR%\com\filemanager\model\*.java %SRC_DIR%\com\filemanager\core\*.java %SRC_DIR%\com\filemanager\app\*.java
if errorlevel 1 (
    echo Compilation failed!
    exit /b 1
)
echo Source compilation successful.

echo.
echo [2/5] Compiling test files...
%JAVAC% -d %TEST_CLASSES_DIR% -cp %CP% %TEST_DIR%\com\filemanager\util\*.java %TEST_DIR%\com\filemanager\model\*.java %TEST_DIR%\com\filemanager\core\*.java %TEST_DIR%\com\filemanager\app\*.java
if errorlevel 1 (
    echo Test compilation failed!
    exit /b 1
)
echo Test compilation successful.

echo.
echo [3/5] Running tests with JaCoCo agent...
set JACOCO_AGENT=-javaagent:%LIB_DIR%\jacocoagent.jar=destfile=%JACOCO_EXEC%,includes=com.filemanager.*

rem Use the standalone console launcher with explicit test classes
%JAVA% %JACOCO_AGENT% -cp %CP% org.junit.platform.console.ConsoleLauncher execute --select-package=com.filemanager --reports-dir=%REPORTS_DIR%
if errorlevel 1 (
    echo Some tests failed, but continuing to generate report...
)
echo Test execution completed.

echo.
echo [4/5] Generating JaCoCo coverage report...
%JAVA% -jar %LIB_DIR%\jacococli.jar report %JACOCO_EXEC% --classfiles %CLASSES_DIR% --sourcefiles %SRC_DIR% --html %REPORTS_DIR%\jacoco-html --xml %REPORTS_DIR%\jacoco.xml --csv %REPORTS_DIR%\jacoco.csv
if errorlevel 1 (
    echo Report generation failed!
    exit /b 1
)
echo Coverage report generated successfully.

echo.
echo [5/5] Generating Markdown coverage report...
%JAVA% -cp %CP% CoverageReportGenerator %REPORTS_DIR%\jacoco.xml %REPORTS_DIR%\coverage-report.md
if errorlevel 1 (
    echo Markdown report generation failed!
    exit /b 1
)
echo Markdown report generated successfully.

echo.
echo ==========================================
echo All tasks completed!
echo Coverage HTML report: %REPORTS_DIR%\jacoco-html\index.html
echo Coverage Markdown report: %REPORTS_DIR%\coverage-report.md
echo ==========================================

endlocal
