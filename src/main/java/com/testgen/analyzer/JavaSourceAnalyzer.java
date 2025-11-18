package com.testgen.analyzer;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.*;
import com.github.javaparser.ast.stmt.IfStmt;
import com.testgen.model.ConditionInfo;
import com.testgen.model.ConditionInfo.VariableCondition;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

/**
 * Java 소스 코드를 파싱하여 if문의 조건들을 분석하는 클래스
 */
public class JavaSourceAnalyzer {
    private JavaParser javaParser;
    private Map<String, List<ConditionInfo>> methodConditions;

    public JavaSourceAnalyzer() {
        this.javaParser = new JavaParser();
        this.methodConditions = new HashMap<>();
    }

    /**
     * Java 파일을 파싱하여 if문 조건들을 추출
     */
    public void analyzeFile(String filePath) throws FileNotFoundException {
        File file = new File(filePath);
        ParseResult<CompilationUnit> parseResult = javaParser.parse(file);

        if (parseResult.isSuccessful() && parseResult.getResult().isPresent()) {
            CompilationUnit cu = parseResult.getResult().get();

            // 모든 메서드를 찾아서 분석
            cu.findAll(MethodDeclaration.class).forEach(this::analyzeMethod);
        } else {
            throw new RuntimeException("Failed to parse Java file: " + filePath);
        }
    }

    /**
     * 메서드 내의 if문들을 분석
     */
    private void analyzeMethod(MethodDeclaration method) {
        String methodName = method.getNameAsString();
        List<ConditionInfo> conditions = new ArrayList<>();

        // 메서드 내의 모든 if문 찾기
        method.findAll(IfStmt.class).forEach(ifStmt -> {
            Expression condition = ifStmt.getCondition();
            int lineNumber = ifStmt.getBegin().map(pos -> pos.line).orElse(-1);

            ConditionInfo conditionInfo = new ConditionInfo(condition.toString(), lineNumber);
            extractConditions(condition, conditionInfo);
            conditions.add(conditionInfo);
        });

        if (!conditions.isEmpty()) {
            methodConditions.put(methodName, conditions);
        }
    }

    /**
     * 조건식에서 변수와 값을 추출
     */
    private void extractConditions(Expression expr, ConditionInfo conditionInfo) {
        if (expr instanceof BinaryExpr) {
            BinaryExpr binaryExpr = (BinaryExpr) expr;
            BinaryExpr.Operator operator = binaryExpr.getOperator();

            // 논리 연산자인 경우 (&&, ||)
            if (operator == BinaryExpr.Operator.AND || operator == BinaryExpr.Operator.OR) {
                extractConditions(binaryExpr.getLeft(), conditionInfo);
                extractConditions(binaryExpr.getRight(), conditionInfo);
            } else {
                // 비교 연산자인 경우
                String left = binaryExpr.getLeft().toString();
                String right = binaryExpr.getRight().toString();
                String op = operator.asString();

                // 왼쪽이 변수, 오른쪽이 값인 경우
                if (isVariable(binaryExpr.getLeft()) && isLiteral(binaryExpr.getRight())) {
                    String type = inferType(binaryExpr.getRight());
                    conditionInfo.addVariableCondition(
                        new VariableCondition(left, op, right, type)
                    );
                }
                // 오른쪽이 변수, 왼쪽이 값인 경우
                else if (isLiteral(binaryExpr.getLeft()) && isVariable(binaryExpr.getRight())) {
                    String type = inferType(binaryExpr.getLeft());
                    String reversedOp = reverseOperator(op);
                    conditionInfo.addVariableCondition(
                        new VariableCondition(right, reversedOp, left, type)
                    );
                }
                // 두 변수를 비교하는 경우
                else if (isVariable(binaryExpr.getLeft()) && isVariable(binaryExpr.getRight())) {
                    conditionInfo.addVariableCondition(
                        new VariableCondition(left, op, right, "reference")
                    );
                }
            }
        } else if (expr instanceof UnaryExpr) {
            // ! (not) 연산자 처리
            UnaryExpr unaryExpr = (UnaryExpr) expr;
            if (unaryExpr.getOperator() == UnaryExpr.Operator.LOGICAL_COMPLEMENT) {
                Expression innerExpr = unaryExpr.getExpression();
                if (isVariable(innerExpr)) {
                    conditionInfo.addVariableCondition(
                        new VariableCondition(innerExpr.toString(), "==", "false", "boolean")
                    );
                }
            }
        } else if (expr instanceof NameExpr || expr instanceof FieldAccessExpr) {
            // 단순 boolean 변수인 경우
            conditionInfo.addVariableCondition(
                new VariableCondition(expr.toString(), "==", "true", "boolean")
            );
        } else if (expr instanceof MethodCallExpr) {
            // 메서드 호출 결과를 조건으로 사용하는 경우
            MethodCallExpr methodCall = (MethodCallExpr) expr;
            conditionInfo.addVariableCondition(
                new VariableCondition(methodCall.toString(), "==", "true", "method")
            );
        } else if (expr instanceof EnclosedExpr) {
            // 괄호로 감싸진 표현식
            EnclosedExpr enclosedExpr = (EnclosedExpr) expr;
            extractConditions(enclosedExpr.getInner(), conditionInfo);
        }
    }

    /**
     * 표현식이 변수인지 확인
     */
    private boolean isVariable(Expression expr) {
        return expr instanceof NameExpr || expr instanceof FieldAccessExpr;
    }

    /**
     * 표현식이 리터럴 값인지 확인
     */
    private boolean isLiteral(Expression expr) {
        return expr instanceof LiteralExpr;
    }

    /**
     * 리터럴 값의 타입을 추론
     */
    private String inferType(Expression expr) {
        if (expr instanceof IntegerLiteralExpr) {
            return "int";
        } else if (expr instanceof DoubleLiteralExpr) {
            return "double";
        } else if (expr instanceof BooleanLiteralExpr) {
            return "boolean";
        } else if (expr instanceof StringLiteralExpr) {
            return "String";
        } else if (expr instanceof LongLiteralExpr) {
            return "long";
        } else if (expr instanceof CharLiteralExpr) {
            return "char";
        } else if (expr instanceof NullLiteralExpr) {
            return "null";
        }
        return "Object";
    }

    /**
     * 연산자를 역으로 변환 (좌우가 바뀐 경우)
     */
    private String reverseOperator(String operator) {
        switch (operator) {
            case ">": return "<";
            case "<": return ">";
            case ">=": return "<=";
            case "<=": return ">=";
            default: return operator;
        }
    }

    public Map<String, List<ConditionInfo>> getMethodConditions() {
        return methodConditions;
    }

    /**
     * 분석 결과를 출력
     */
    public void printAnalysisResult() {
        System.out.println("=== 분석 결과 ===");
        methodConditions.forEach((methodName, conditions) -> {
            System.out.println("\nMethod: " + methodName);
            conditions.forEach(condition -> {
                System.out.println("  Line " + condition.getLineNumber() + ": " + condition.getExpression());
                condition.getVariableConditions().forEach(vc -> {
                    System.out.println("    - Variable: " + vc.getVariableName() +
                                     " " + vc.getOperator() + " " + vc.getValue() +
                                     " (type: " + vc.getType() + ")");
                });
            });
        });
    }
}
