@echo off
echo ========================================
echo Java Branch Coverage Test Generator
echo ========================================
echo.

echo [1/3] Compiling project...
call mvn clean compile
if %errorlevel% neq 0 (
    echo Error: Compilation failed
    exit /b %errorlevel%
)

echo.
echo [2/3] Running analyzer on Calculator.java...
call mvn exec:java -Dexec.mainClass="com.testgen.Main" -Dexec.args="src/main/java/com/example/Calculator.java com.example Calculator src/test/java/com/example/CalculatorTest.java"

echo.
echo [3/3] Test code generated successfully!
echo Check: src/test/java/com/example/CalculatorTest.java
echo.
echo ========================================
echo Done!
echo ========================================
