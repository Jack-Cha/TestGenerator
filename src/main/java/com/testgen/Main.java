package com.testgen;

import com.testgen.analyzer.JavaSourceAnalyzer;
import com.testgen.generator.JUnitTestGenerator;
import com.testgen.model.ConditionInfo;
import com.testgen.model.TestCase;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 메인 실행 클래스
 * Java 소스 파일을 분석하여 JUnit 테스트 코드를 생성
 */
public class Main {
    public static void main(String[] args) {
        if (args.length < 4) {
            System.out.println("Usage: java Main <source-file-path> <package-name> <class-name> <output-path>");
            System.out.println("Example: java Main src/main/java/com/example/Calculator.java com.example Calculator src/test/java/com/example/CalculatorTest.java");
            return;
        }

        String sourceFilePath = args[0];
        String packageName = args[1];
        String className = args[2];
        String outputPath = args[3];

        try {
            // 1. Java 소스 파일 분석
            System.out.println("=== Java 소스 분석 시작 ===");
            JavaSourceAnalyzer analyzer = new JavaSourceAnalyzer();
            analyzer.analyzeFile(sourceFilePath);

            // 분석 결과 출력
            analyzer.printAnalysisResult();

            // 2. 테스트 코드 생성
            System.out.println("\n=== JUnit 테스트 코드 생성 시작 ===");
            JUnitTestGenerator generator = new JUnitTestGenerator(packageName, className);

            Map<String, List<ConditionInfo>> methodConditions = analyzer.getMethodConditions();

            for (Map.Entry<String, List<ConditionInfo>> entry : methodConditions.entrySet()) {
                String methodName = entry.getKey();
                List<ConditionInfo> conditions = entry.getValue();

                System.out.println("\n메서드: " + methodName);

                // 테스트 케이스 생성
                List<TestCase> testCases = generator.generateTestCases(conditions);

                System.out.println("생성된 테스트 케이스:");
                testCases.forEach(tc -> System.out.println("  - " + tc.getDescription()));

                // 테스트 코드 파일 생성
                generator.generateTestCode(methodName, testCases, outputPath);
            }

            System.out.println("\n=== 완료 ===");

        } catch (FileNotFoundException e) {
            System.err.println("파일을 찾을 수 없습니다: " + sourceFilePath);
            e.printStackTrace();
        } catch (IOException e) {
            System.err.println("테스트 코드 생성 중 오류 발생");
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("예기치 않은 오류 발생");
            e.printStackTrace();
        }
    }

    /**
     * 프로그래매틱하게 사용하는 예제
     */
    public static void generateTestForFile(
            String sourceFilePath,
            String packageName,
            String className,
            String outputPath) throws IOException {

        JavaSourceAnalyzer analyzer = new JavaSourceAnalyzer();
        analyzer.analyzeFile(sourceFilePath);

        JUnitTestGenerator generator = new JUnitTestGenerator(packageName, className);

        Map<String, List<ConditionInfo>> methodConditions = analyzer.getMethodConditions();

        for (Map.Entry<String, List<ConditionInfo>> entry : methodConditions.entrySet()) {
            String methodName = entry.getKey();
            List<ConditionInfo> conditions = entry.getValue();

            List<TestCase> testCases = generator.generateTestCases(conditions);
            generator.generateTestCode(methodName, testCases, outputPath);
        }
    }
}
