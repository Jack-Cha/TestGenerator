package com.testgen.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * if문의 조건 정보를 저장하는 클래스
 */
public class ConditionInfo {
    private String expression;
    private List<VariableCondition> variableConditions;
    private int lineNumber;

    public ConditionInfo(String expression, int lineNumber) {
        this.expression = expression;
        this.lineNumber = lineNumber;
        this.variableConditions = new ArrayList<>();
    }

    public void addVariableCondition(VariableCondition condition) {
        this.variableConditions.add(condition);
    }

    public String getExpression() {
        return expression;
    }

    public List<VariableCondition> getVariableConditions() {
        return variableConditions;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    @Override
    public String toString() {
        return "ConditionInfo{" +
                "expression='" + expression + '\'' +
                ", variableConditions=" + variableConditions +
                ", lineNumber=" + lineNumber +
                '}';
    }

    /**
     * 변수와 조건을 나타내는 내부 클래스
     */
    public static class VariableCondition {
        private String variableName;
        private String operator;
        private String value;
        private String type;

        public VariableCondition(String variableName, String operator, String value, String type) {
            this.variableName = variableName;
            this.operator = operator;
            this.value = value;
            this.type = type;
        }

        public String getVariableName() {
            return variableName;
        }

        public String getOperator() {
            return operator;
        }

        public String getValue() {
            return value;
        }

        public String getType() {
            return type;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            VariableCondition that = (VariableCondition) o;
            return Objects.equals(variableName, that.variableName);
        }

        @Override
        public int hashCode() {
            return Objects.hash(variableName);
        }

        @Override
        public String toString() {
            return "VariableCondition{" +
                    "variableName='" + variableName + '\'' +
                    ", operator='" + operator + '\'' +
                    ", value='" + value + '\'' +
                    ", type='" + type + '\'' +
                    '}';
        }
    }
}
