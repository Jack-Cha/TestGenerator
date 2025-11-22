@echo off
chcp 65001 > nul
echo ========================================
echo OrderService 테스트 생성
echo ========================================
echo.

REM Eclipse 프로젝트의 bin 디렉토리 또는 Maven의 target/classes 확인
if exist "bin" (
    set CLASSES_DIR=bin
    echo Using Eclipse bin directory
) else if exist "target\classes" (
    set CLASSES_DIR=target\classes
    echo Using Maven target\classes directory
) else (
    echo Error: No compiled classes found
    echo Please compile the project in Eclipse first
    pause
    exit /b 1
)

REM Maven repository 경로
set M2_REPO=%USERPROFILE%\.m2\repository

REM JavaParser JAR 확인
if not exist "%M2_REPO%\com\github\javaparser\javaparser-symbol-solver-core\3.25.5\javaparser-symbol-solver-core-3.25.5.jar" (
    echo.
    echo Error: JavaParser library not found in Maven repository
    echo.
    echo Eclipse에서 프로젝트를 열고 다음을 실행하세요:
    echo 1. 프로젝트 우클릭 ^> Maven ^> Update Project
    echo 2. 또는 Main.java를 Eclipse에서 직접 실행하세요
    echo.
    pause
    exit /b 1
)

REM Classpath 설정
set CP=%CLASSES_DIR%
set CP=%CP%;%M2_REPO%\com\github\javaparser\javaparser-symbol-solver-core\3.25.5\javaparser-symbol-solver-core-3.25.5.jar
set CP=%CP%;%M2_REPO%\com\github\javaparser\javaparser-core\3.25.5\javaparser-core-3.25.5.jar
set CP=%CP%;%M2_REPO%\org\javassist\javassist\3.29.2-GA\javassist-3.29.2-GA.jar

echo Running TestGenerator...
echo Source: src\main\java\com\example\OrderService.java
echo Target: src\test\java
echo.

java -cp "%CP%" com.testgen.Main src\main\java\com\example\OrderService.java src\test\java

if %errorlevel% equ 0 (
    echo.
    echo ========================================
    echo ✅ 성공! 테스트가 생성되었습니다!
    echo 위치: src\test\java\com\example\OrderServiceTest.java
    echo ========================================
) else (
    echo.
    echo ========================================
    echo ❌ 오류가 발생했습니다
    echo Eclipse에서 실행하시는 것을 권장합니다
    echo ========================================
)

echo.
pause
