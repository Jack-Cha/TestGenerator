@echo off
echo ========================================
echo Java Branch Coverage Test Generator
echo (Direct Java execution - no Maven needed)
echo ========================================
echo.

REM Check if classes are compiled
if not exist "target\classes" (
    echo Error: Compiled classes not found in target\classes
    echo Please compile the project first or use an IDE
    exit /b 1
)

REM Set Maven local repository path
set M2_REPO=%USERPROFILE%\.m2\repository

REM Build classpath with required dependencies
set CP=target\classes
set CP=%CP%;%M2_REPO%\com\github\javaparser\javaparser-core\3.25.5\javaparser-core-3.25.5.jar
set CP=%CP%;%M2_REPO%\com\github\javaparser\javaparser-symbol-solver-core\3.25.5\javaparser-symbol-solver-core-3.25.5.jar

echo Running test generator...
echo Source directory: src\main\java\com\example
echo Test directory: src\test\java
echo.

java -cp "%CP%" com.testgen.Main src\main\java\com\example src\test\java

if %errorlevel% equ 0 (
    echo.
    echo ========================================
    echo Test generation completed successfully!
    echo Check: src\test\java\com\example\CalculatorTest.java
    echo ========================================
) else (
    echo.
    echo ========================================
    echo Error occurred during test generation
    echo Exit code: %errorlevel%
    echo ========================================
)

pause
