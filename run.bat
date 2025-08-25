@echo off
echo Cleaning old class files...
del *.class

echo Compiling Java file...
javac FinanceTracker.java

if %errorlevel% neq 0 (
    echo Compilation failed. Please check for errors.
    pause
    exit /b
)

echo Compilation successful.
echo.
echo Running Personal Finance Tracker...
java FinanceTracker
pause