@echo off
setlocal
cd /d "%~dp0"
chcp 65001 >nul
if not exist build\classes mkdir build\classes
set "target=todo.Main"
set "sources=src/main/java/todo/Main.java"
if /I "%~1"=="rtl" (
  set "target=todo.cli.RtlConsole"
  set "sources=src/main/java/todo/cli/RtlConsole.java"
)
if /I "%~1"=="test" (
  set "target=todo.Acceptance"
  set "sources=src/main/java/todo/Main.java src/test/java/todo/Acceptance.java"
)
java -m jdk.compiler/com.sun.tools.javac.Main -source 17 -target 17 -Xlint:-options -encoding UTF-8 -sourcepath "src/main/java;src/test/java" -d build/classes %sources%
if errorlevel 1 exit /b 1
java -Dfile.encoding=UTF-8 -cp build/classes %target%
exit /b %errorlevel%
