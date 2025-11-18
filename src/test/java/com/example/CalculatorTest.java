package com.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Calculator의 모든 분기를 테스트하는 자동 생성 테스트 클래스
 */
public class CalculatorTest {

    private Calculator target = new Calculator();

    @Test
    @DisplayName("number=0, isPositive=true")
    public void testEvaluateNumber_Case1() {
        // Given
        int number = 0;
        boolean isPositive = true;

        // When
        String result = target.evaluateNumber(number, isPositive);

        // Then
        assertEquals("Zero", result);
    }

    @Test
    @DisplayName("number=0, isPositive=false")
    public void testEvaluateNumber_Case2() {
        // Given
        int number = 0;
        boolean isPositive = false;

        // When
        String result = target.evaluateNumber(number, isPositive);

        // Then
        assertEquals("Zero", result);
    }

    @Test
    @DisplayName("number=-1, isPositive=true")
    public void testEvaluateNumber_Case3() {
        // Given
        int number = -1;
        boolean isPositive = true;

        // When
        String result = target.evaluateNumber(number, isPositive);

        // Then
        assertEquals("Negative", result);
    }

    @Test
    @DisplayName("number=-1, isPositive=false")
    public void testEvaluateNumber_Case4() {
        // Given
        int number = -1;
        boolean isPositive = false;

        // When
        String result = target.evaluateNumber(number, isPositive);

        // Then
        assertEquals("Negative", result);
    }

    @Test
    @DisplayName("number=1, isPositive=true")
    public void testEvaluateNumber_Case5() {
        // Given
        int number = 1;
        boolean isPositive = true;

        // When
        String result = target.evaluateNumber(number, isPositive);

        // Then
        assertEquals("Positive and valid", result);
    }

    @Test
    @DisplayName("number=1, isPositive=false")
    public void testEvaluateNumber_Case6() {
        // Given
        int number = 1;
        boolean isPositive = false;

        // When
        String result = target.evaluateNumber(number, isPositive);

        // Then
        assertEquals("Unknown", result);
    }

}
