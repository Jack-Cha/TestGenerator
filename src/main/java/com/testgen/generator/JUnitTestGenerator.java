package com.testgen.generator;

import com.testgen.model.ConditionInfo;
import com.testgen.model.ConditionInfo.VariableCondition;
import com.testgen.model.TestCase;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

/**
 * JUnit 테스트 코드를 생성하는 클래스
 */
public class JUnitTestGenerator {
    private String packageName;
    private String className;
    private String testClassName;

    public JUnitTestGenerator(String packageName, String className) {
        this.packageName = packageName;
        this.className = className;
        this.testClassName = className + "Test";
    }

    /**
     * 메서드의 모든 조건 조합에 대한 테스트 케이스 생성
     */
    public List<TestCase> generateTestCases(List<ConditionInfo> conditions) {
        List<TestCase> testCases = new ArrayList<>();

        // if-else-if 체인별로 그룹화
        Map<String, List<ConditionInfo>> chains = groupByChain(conditions);

        // 독립적인 if문들
        List<ConditionInfo> independentConditions = getIndependentConditions(conditions);

        if (chains.isEmpty()) {
            // 체인이 없으면 기존 방식대로 처리
            return generateTestCasesLegacy(conditions);
        }

        // 각 체인에서 한 브랜치씩 선택하여 테스트 생성
        List<List<ConditionInfo>> chainCombinations = generateChainCombinations(chains);

        int caseNumber = 1;
        for (List<ConditionInfo> chainCombo : chainCombinations) {
            // 선택된 브랜치들 + 독립적인 조건들
            List<ConditionInfo> allConditions = new ArrayList<>(chainCombo);
            allConditions.addAll(independentConditions);

            // 이제 조합 생성 (체인 브랜치는 대표값만 사용)
            Map<String, Set<String>> variableValues = collectVariableValuesForChain(allConditions, chainCombo);
            List<Map<String, Object>> combinations = generateCombinations(variableValues);

            for (Map<String, Object> combination : combinations) {
                TestCase testCase = new TestCase(caseNumber++);
                combination.forEach(testCase::addVariableValue);
                testCase.setDescription(generateDescription(combination, allConditions));
                testCases.add(testCase);
            }
        }

        return testCases;
    }

    /**
     * 기존 방식의 테스트 케이스 생성 (상호 배타적 조건 없을 때)
     */
    private List<TestCase> generateTestCasesLegacy(List<ConditionInfo> conditions) {
        List<TestCase> testCases = new ArrayList<>();

        Map<String, Set<String>> variableValues = collectVariableValues(conditions);
        List<Map<String, Object>> combinations = generateCombinations(variableValues);

        int caseNumber = 1;
        for (Map<String, Object> combination : combinations) {
            TestCase testCase = new TestCase(caseNumber++);
            combination.forEach(testCase::addVariableValue);
            testCase.setDescription(generateDescription(combination, conditions));
            testCases.add(testCase);
        }

        return testCases;
    }

    /**
     * if-else-if 체인별로 조건들을 그룹화
     */
    private Map<String, List<ConditionInfo>> groupByChain(List<ConditionInfo> conditions) {
        Map<String, List<ConditionInfo>> chains = new HashMap<>();

        for (ConditionInfo condition : conditions) {
            if (condition.isMutuallyExclusive() && condition.getChainId() != null) {
                String chainId = condition.getChainId();
                chains.putIfAbsent(chainId, new ArrayList<>());
                chains.get(chainId).add(condition);
            }
        }

        return chains;
    }

    /**
     * 독립적인 if문들 추출
     */
    private List<ConditionInfo> getIndependentConditions(List<ConditionInfo> conditions) {
        List<ConditionInfo> independent = new ArrayList<>();

        for (ConditionInfo condition : conditions) {
            if (!condition.isMutuallyExclusive() || condition.getChainId() == null) {
                independent.add(condition);
            }
        }

        return independent;
    }

    /**
     * 각 체인에서 한 브랜치씩 선택하는 모든 조합 생성
     */
    private List<List<ConditionInfo>> generateChainCombinations(
            Map<String, List<ConditionInfo>> chains) {

        if (chains.isEmpty()) {
            return Arrays.asList(new ArrayList<>());
        }

        List<List<ConditionInfo>> result = new ArrayList<>();
        List<List<ConditionInfo>> chainLists = new ArrayList<>(chains.values());

        generateChainCombinationsHelper(chainLists, 0, new ArrayList<>(), result);

        return result;
    }

    /**
     * 체인 조합 생성 헬퍼 메서드
     */
    private void generateChainCombinationsHelper(
            List<List<ConditionInfo>> chains,
            int index,
            List<ConditionInfo> current,
            List<List<ConditionInfo>> result) {

        if (index == chains.size()) {
            result.add(new ArrayList<>(current));
            return;
        }

        // 현재 체인의 각 브랜치 시도
        for (ConditionInfo branch : chains.get(index)) {
            current.add(branch);
            generateChainCombinationsHelper(chains, index + 1, current, result);
            current.remove(current.size() - 1);
        }
    }

    /**
     * 각 변수에 대한 가능한 값들을 수집
     */
    private Map<String, Set<String>> collectVariableValues(List<ConditionInfo> conditions) {
        Map<String, Set<String>> variableValues = new HashMap<>();

        for (ConditionInfo condition : conditions) {
            for (VariableCondition vc : condition.getVariableConditions()) {
                String varName = vc.getVariableName();
                String value = vc.getValue();

                variableValues.putIfAbsent(varName, new LinkedHashSet<>());

                // 조건에서 사용된 값 추가
                variableValues.get(varName).add(value);

                // 경계값 및 반대 케이스 추가
                addBoundaryValues(variableValues.get(varName), vc);
            }
        }

        return variableValues;
    }

    /**
     * 체인 브랜치에 대해 대표값만 수집 (경계값 분석 최소화)
     */
    private Map<String, Set<String>> collectVariableValuesForChain(
            List<ConditionInfo> allConditions,
            List<ConditionInfo> chainBranches) {

        Map<String, Set<String>> variableValues = new HashMap<>();

        for (ConditionInfo condition : allConditions) {
            boolean isChainBranch = chainBranches.contains(condition);

            for (VariableCondition vc : condition.getVariableConditions()) {
                String varName = vc.getVariableName();
                String value = vc.getValue();

                variableValues.putIfAbsent(varName, new LinkedHashSet<>());

                if (isChainBranch) {
                    // 체인 브랜치: 대표값 1개만 추가
                    String representativeValue = getRepresentativeValue(vc);
                    variableValues.get(varName).add(representativeValue);
                } else {
                    // 독립적인 조건: 기존 방식 (경계값 포함)
                    variableValues.get(varName).add(value);
                    addBoundaryValues(variableValues.get(varName), vc);
                }
            }
        }

        return variableValues;
    }

    /**
     * 조건에 대한 대표값 생성
     */
    private String getRepresentativeValue(VariableCondition vc) {
        String type = vc.getType();
        String value = vc.getValue();
        String operator = vc.getOperator();

        if ("int".equals(type) || "long".equals(type)) {
            try {
                long num = Long.parseLong(value);
                // 연산자에 따라 대표값 선택
                switch (operator) {
                    case ">":
                        return String.valueOf(num + 1);  // N+1
                    case ">=":
                        return value;  // N
                    case "<":
                        return String.valueOf(num - 1);  // N-1
                    case "<=":
                        return value;  // N
                    case "==":
                        return value;  // N
                    case "!=":
                        return String.valueOf(num + 1);  // N+1 (다른 값)
                    default:
                        return value;
                }
            } catch (NumberFormatException e) {
                return value;
            }
        } else if ("boolean".equals(type)) {
            // boolean은 이미 대표값 (true 또는 false)
            return value.equals("true") ? "true" : "false";
        } else {
            // String이나 다른 타입은 원래 값
            return value;
        }
    }

    /**
     * 경계값 및 반대 케이스 값 추가
     */
    private void addBoundaryValues(Set<String> values, VariableCondition vc) {
        String type = vc.getType();
        String value = vc.getValue();
        String operator = vc.getOperator();

        if ("int".equals(type) || "long".equals(type)) {
            try {
                long num = Long.parseLong(value);
                values.add(String.valueOf(num - 1)); // 작은 값
                values.add(String.valueOf(num + 1)); // 큰 값

                if (operator.equals("==") || operator.equals("!=")) {
                    values.add("0"); // 기본값
                }
            } catch (NumberFormatException e) {
                // 숫자가 아닌 경우 무시
            }
        } else if ("double".equals(type)) {
            try {
                double num = Double.parseDouble(value);
                values.add(String.valueOf(num - 1.0));
                values.add(String.valueOf(num + 1.0));
            } catch (NumberFormatException e) {
                // 숫자가 아닌 경우 무시
            }
        } else if ("boolean".equals(type)) {
            values.add("true");
            values.add("false");
        } else if ("String".equals(type)) {
            values.add(value); // 원래 값
            values.add("\"\""); // 빈 문자열
            values.add("null"); // null
        }
    }

    /**
     * 모든 변수 값의 조합 생성 (카르테시안 곱)
     */
    private List<Map<String, Object>> generateCombinations(Map<String, Set<String>> variableValues) {
        List<Map<String, Object>> result = new ArrayList<>();

        List<String> variables = new ArrayList<>(variableValues.keySet());
        List<List<String>> valueLists = new ArrayList<>();

        for (String var : variables) {
            valueLists.add(new ArrayList<>(variableValues.get(var)));
        }

        generateCombinationsRecursive(variables, valueLists, 0, new HashMap<>(), result);

        return result;
    }

    /**
     * 재귀적으로 조합 생성
     */
    private void generateCombinationsRecursive(
            List<String> variables,
            List<List<String>> valueLists,
            int index,
            Map<String, Object> current,
            List<Map<String, Object>> result) {

        if (index == variables.size()) {
            result.add(new HashMap<>(current));
            return;
        }

        String variable = variables.get(index);
        List<String> values = valueLists.get(index);

        for (String value : values) {
            current.put(variable, parseValue(value));
            generateCombinationsRecursive(variables, valueLists, index + 1, current, result);
        }
    }

    /**
     * 문자열 값을 적절한 타입으로 변환
     */
    private Object parseValue(String value) {
        if ("true".equals(value)) return true;
        if ("false".equals(value)) return false;
        if ("null".equals(value)) return null;

        try {
            if (value.contains(".")) {
                return Double.parseDouble(value);
            } else {
                return Integer.parseInt(value);
            }
        } catch (NumberFormatException e) {
            // 문자열로 반환
            return value.replaceAll("^\"|\"$", ""); // 따옴표 제거
        }
    }

    /**
     * 테스트 케이스 설명 생성
     */
    private String generateDescription(Map<String, Object> combination, List<ConditionInfo> conditions) {
        StringBuilder desc = new StringBuilder();
        combination.forEach((var, val) -> {
            if (desc.length() > 0) desc.append(", ");
            desc.append(var).append("=").append(val);
        });
        return desc.toString();
    }

    /**
     * JUnit 테스트 코드 생성
     */
    public void generateTestCode(String methodName, List<TestCase> testCases, String outputPath) throws IOException {
        StringBuilder sb = new StringBuilder();

        // 패키지 및 import 문
        sb.append("package ").append(packageName).append(";\n\n");
        sb.append("import org.junit.jupiter.api.Test;\n");
        sb.append("import org.junit.jupiter.api.DisplayName;\n");
        sb.append("import static org.junit.jupiter.api.Assertions.*;\n\n");

        // 클래스 선언
        sb.append("/**\n");
        sb.append(" * ").append(className).append("의 모든 분기를 테스트하는 자동 생성 테스트 클래스\n");
        sb.append(" */\n");
        sb.append("public class ").append(testClassName).append(" {\n\n");

        // 테스트 대상 객체
        sb.append("    private ").append(className).append(" target = new ").append(className).append("();\n\n");

        // 각 테스트 케이스 생성
        for (TestCase testCase : testCases) {
            generateTestMethod(sb, methodName, testCase);
        }

        sb.append("}\n");

        // 파일 저장
        try (FileWriter writer = new FileWriter(outputPath)) {
            writer.write(sb.toString());
        }

        System.out.println("테스트 코드가 생성되었습니다: " + outputPath);
        System.out.println("총 " + testCases.size() + "개의 테스트 케이스가 생성되었습니다.");
    }

    /**
     * 개별 테스트 메서드 생성
     */
    private void generateTestMethod(StringBuilder sb, String methodName, TestCase testCase) {
        String testMethodName = "test" + capitalize(methodName) + "_Case" + testCase.getCaseNumber();

        sb.append("    @Test\n");
        sb.append("    @DisplayName(\"").append(testCase.getDescription()).append("\")\n");
        sb.append("    public void ").append(testMethodName).append("() {\n");

        // Given: 변수 설정
        sb.append("        // Given\n");
        testCase.getVariableValues().forEach((var, val) -> {
            String valueStr = formatValue(val);
            sb.append("        // ").append(var).append(" = ").append(valueStr).append("\n");
        });

        sb.append("\n");
        sb.append("        // When\n");
        sb.append("        // TODO: ").append(methodName).append(" 메서드 호출 및 결과 확인\n");
        sb.append("        // 예: boolean result = target.").append(methodName).append("(");

        // 매개변수 추가
        Iterator<Map.Entry<String, Object>> iter = testCase.getVariableValues().entrySet().iterator();
        while (iter.hasNext()) {
            Map.Entry<String, Object> entry = iter.next();
            sb.append(formatValue(entry.getValue()));
            if (iter.hasNext()) sb.append(", ");
        }
        sb.append(");\n\n");

        sb.append("        // Then\n");
        sb.append("        // TODO: 예상 결과 확인\n");
        sb.append("        // 예: assertTrue(result) 또는 assertFalse(result)\n");

        sb.append("    }\n\n");
    }

    /**
     * 값을 코드 형식으로 포맷팅
     */
    private String formatValue(Object value) {
        if (value == null) {
            return "null";
        } else if (value instanceof String) {
            return "\"" + value + "\"";
        } else if (value instanceof Character) {
            return "'" + value + "'";
        } else {
            return value.toString();
        }
    }

    /**
     * 문자열의 첫 글자를 대문자로 변환
     */
    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}
