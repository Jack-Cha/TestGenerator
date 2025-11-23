package com.testgen.controller;

import com.testgen.Main;
import com.testgen.analyzer.JavaSourceAnalyzer;
import com.testgen.generator.JUnitTestGenerator;
import com.testgen.model.ConditionInfo;
import com.testgen.model.TestCase;

import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 웹 인터페이스를 통한 테스트 생성 컨트롤러
 */
@Controller
public class TestGeneratorController {

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("version", Main.getVersion());
        return "index";
    }

    @PostMapping("/generate")
    public String generateTest(
            @RequestParam("sourcePath") String sourcePath,
            @RequestParam("testPath") String testPath,
            Model model) {

        try {
            File sourceFile = new File(sourcePath);

            if (!sourceFile.exists()) {
                model.addAttribute("error", "소스 파일/디렉토리가 존재하지 않습니다: " + sourcePath);
                return "index";
            }

            List<File> javaFiles = new ArrayList<>();
            File sourceRoot;

            // 파일인지 디렉토리인지 확인
            if (sourceFile.isFile()) {
                if (!sourceFile.getName().endsWith(".java")) {
                    model.addAttribute("error", "Java 파일이 아닙니다: " + sourcePath);
                    return "index";
                }
                javaFiles.add(sourceFile);
                sourceRoot = sourceFile.getParentFile();
            } else if (sourceFile.isDirectory()) {
                javaFiles = findAllJavaFiles(sourceFile);
                sourceRoot = sourceFile;
            } else {
                model.addAttribute("error", "올바른 파일 또는 디렉토리가 아닙니다: " + sourcePath);
                return "index";
            }

            int successCount = 0;
            int failCount = 0;
            List<String> results = new ArrayList<>();

            for (File javaFile : javaFiles) {
                try {
                    processJavaFile(javaFile, sourceRoot, testPath);
                    successCount++;
                    results.add("성공: " + javaFile.getName());
                } catch (Exception e) {
                    failCount++;
                    results.add("실패: " + javaFile.getName() + " - " + e.getMessage());
                }
            }

            model.addAttribute("success", true);
            model.addAttribute("successCount", successCount);
            model.addAttribute("failCount", failCount);
            model.addAttribute("results", results);
            model.addAttribute("testPath", new File(testPath).getAbsolutePath());

        } catch (Exception e) {
            model.addAttribute("error", "오류 발생: " + e.getMessage());
        }

        return "index";
    }

    /**
     * 디렉토리에서 모든 .java 파일을 재귀적으로 찾기
     */
    private List<File> findAllJavaFiles(File directory) {
        List<File> javaFiles = new ArrayList<>();
        File[] files = directory.listFiles();

        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    javaFiles.addAll(findAllJavaFiles(file));
                } else if (file.getName().endsWith(".java")) {
                    javaFiles.add(file);
                }
            }
        }

        return javaFiles;
    }

    /**
     * 개별 Java 파일 처리
     */
    private void processJavaFile(File javaFile, File sourceRoot, String testDir) throws IOException {
        JavaSourceAnalyzer analyzer = new JavaSourceAnalyzer();
        analyzer.analyzeFile(javaFile.getAbsolutePath());

        Map<String, List<ConditionInfo>> methodConditions = analyzer.getMethodConditions();

        if (methodConditions.isEmpty()) {
            throw new RuntimeException("분석할 if문이 없습니다.");
        }

        String packageName = analyzer.getPackageName();
        String className = analyzer.getClassName();

        if (className.isEmpty()) {
            throw new RuntimeException("클래스를 찾을 수 없습니다.");
        }

        String packagePath = packageName.replace('.', File.separatorChar);
        String testFileName = className + "Test.java";
        String testFilePath = testDir + File.separator + packagePath + File.separator + testFileName;

        File testFile = new File(testFilePath);
        testFile.getParentFile().mkdirs();

        JUnitTestGenerator generator = new JUnitTestGenerator(packageName, className);
        Map<String, List<TestCase>> allTestCases = new HashMap<>();

        for (Map.Entry<String, List<ConditionInfo>> entry : methodConditions.entrySet()) {
            String methodName = entry.getKey();
            List<ConditionInfo> conditions = entry.getValue();
            List<TestCase> testCases = generator.generateTestCases(conditions);
            allTestCases.put(methodName, testCases);
        }

        generator.generateTestCode(allTestCases, analyzer.getMethodDeclarations(),
                                   analyzer.getPrimaryConstructor(), testFilePath);
    }

    @PostMapping("/run-test")
    public String runTest(
            @RequestParam("testPath") String testPath,
            Model model) {

        try {
            File testDir = new File(testPath);
            if (!testDir.exists() || !testDir.isDirectory()) {
                model.addAttribute("error", "테스트 디렉토리가 존재하지 않습니다: " + testPath);
                model.addAttribute("version", Main.getVersion());
                return "index";
            }

            // 테스트 클래스 찾기
            List<String> testClasses = findTestClasses(testDir, testPath);

            if (testClasses.isEmpty()) {
                model.addAttribute("error", "실행할 테스트 파일이 없습니다.");
                model.addAttribute("version", Main.getVersion());
                return "index";
            }

            // 테스트 실행
            List<String> testResults = new ArrayList<>();
            int totalTests = 0;
            int passedTests = 0;
            int failedTests = 0;

            for (String testClass : testClasses) {
                try {
                    TestExecutionSummary summary = executeTest(testClass);

                    long tests = summary.getTestsSucceededCount() + summary.getTestsFailedCount();
                    long passed = summary.getTestsSucceededCount();
                    long failed = summary.getTestsFailedCount();

                    totalTests += tests;
                    passedTests += passed;
                    failedTests += failed;

                    String className = testClass.substring(testClass.lastIndexOf('.') + 1);
                    testResults.add(String.format("%s: %d개 테스트 (성공: %d, 실패: %d)",
                        className, tests, passed, failed));

                } catch (Exception e) {
                    testResults.add("실패: " + testClass + " - " + e.getMessage());
                }
            }

            model.addAttribute("testRunSuccess", true);
            model.addAttribute("totalTests", totalTests);
            model.addAttribute("passedTests", passedTests);
            model.addAttribute("failedTests", failedTests);
            model.addAttribute("testResults", testResults);
            model.addAttribute("version", Main.getVersion());

        } catch (Exception e) {
            model.addAttribute("error", "테스트 실행 오류: " + e.getMessage());
            model.addAttribute("version", Main.getVersion());
        }

        return "index";
    }

    /**
     * 테스트 디렉토리에서 모든 테스트 클래스 찾기
     */
    private List<String> findTestClasses(File dir, String basePath) {
        List<String> testClasses = new ArrayList<>();
        File[] files = dir.listFiles();

        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    testClasses.addAll(findTestClasses(file, basePath));
                } else if (file.getName().endsWith("Test.java")) {
                    // 파일 경로를 클래스명으로 변환
                    String relativePath = file.getAbsolutePath().substring(basePath.length() + 1);
                    String className = relativePath.replace(File.separatorChar, '.')
                                                   .replace(".java", "");
                    testClasses.add(className);
                }
            }
        }

        return testClasses;
    }

    /**
     * JUnit 테스트 실행
     */
    private TestExecutionSummary executeTest(String testClassName) throws Exception {
        // 테스트 클래스 로드를 위한 ClassLoader 생성
        ClassLoader originalClassLoader = Thread.currentThread().getContextClassLoader();

        try {
            // target/test-classes를 classpath에 추가
            File testClassesDir = new File("target/test-classes");
            URL testClassesUrl = testClassesDir.toURI().toURL();
            URLClassLoader classLoader = new URLClassLoader(
                new URL[]{testClassesUrl},
                originalClassLoader
            );

            Thread.currentThread().setContextClassLoader(classLoader);

            // 테스트 클래스 로드
            Class<?> testClass = classLoader.loadClass(testClassName);

            LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(DiscoverySelectors.selectClass(testClass))
                .build();

            Launcher launcher = LauncherFactory.create();
            SummaryGeneratingListener listener = new SummaryGeneratingListener();

            launcher.registerTestExecutionListeners(listener);
            launcher.execute(request);

            return listener.getSummary();

        } finally {
            // ClassLoader 복원
            Thread.currentThread().setContextClassLoader(originalClassLoader);
        }
    }
}
