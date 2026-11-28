@echo off
REM ============================================================
REM  Homework2 - compile and run without any IDE.
REM  Double-click this file, or run it from cmd inside the
REM  Homework2 folder. Requires a JDK (java + javac) on the PATH.
REM ============================================================
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
  echo.
  echo [ERROR] javac was not found. Install a JDK ^(8 or newer^) and try again.
  echo         A JRE is not enough: you need the full JDK.
  echo.
  pause
  exit /b 1
)

if not exist "src\hw2\app\Main.java" (
  echo.
  echo [ERROR] src\hw2\app\Main.java was not found next to this file.
  echo         Make sure you extracted the whole Homework2 folder,
  echo         and that run.bat sits directly inside it.
  echo.
  pause
  exit /b 1
)

if not exist bin mkdir bin
dir /s /b src\*.java > bin\sources.txt

echo Compiling...
javac -encoding UTF-8 -d bin @bin\sources.txt
if errorlevel 1 (
  echo.
  echo [ERROR] Compilation failed. See the messages above.
  echo.
  pause
  exit /b 1
)

echo Compiled successfully. Starting the program...
echo.
java -cp bin hw2.app.Main

echo.
pause
