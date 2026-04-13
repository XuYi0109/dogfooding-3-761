@echo off
setlocal EnableDelayedExpansion

set JAVA_HOME=%TEMP%\jdk21\jdk-21
set JAVA=%JAVA_HOME%\bin\java.exe
set JAVAC=%JAVA_HOME%\bin\javac.exe

set LIB_DIR=lib
set BUILD_DIR=build
set CLASSES_DIR=%BUILD_DIR%\classes
set REPORTS_DIR=%BUILD_DIR%\reports

rem Build classpath
set CP=
for %%f in (%LIB_DIR%\*.jar) do set CP=!CP!%%f;
set CP=%CP%%CLASSES_DIR%

echo Compiling CoverageReportGenerator...
%JAVAC% -d %CLASSES_DIR% -cp %CP% src\CoverageReportGenerator.java
if errorlevel 1 (
    echo Compilation failed!
    exit /b 1
)

echo Generating Markdown report...
%JAVA% -cp %CP% CoverageReportGenerator %REPORTS_DIR%\jacoco.xml %REPORTS_DIR%\coverage-report.md
if errorlevel 1 (
    echo Markdown report generation failed!
    exit /b 1
)

echo Markdown report generated: %REPORTS_DIR%\coverage-report.md

endlocal
