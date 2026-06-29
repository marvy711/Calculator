package com.example.myapplication;

import org.junit.Test;
import static org.junit.Assert.*;

public class CalculatorTest {

    @Test
    public void testAddition() {
        double result = Calculator.calculate(5.5, 4.5, "+");
        assertEquals(10.0, result, 0.0001);
    }

    @Test
    public void testSubtraction() {
        double result = Calculator.calculate(10.2, 5.1, "-");
        assertEquals(5.1, result, 0.0001);
    }

    @Test
    public void testMultiplication() {
        double result = Calculator.calculate(3.0, 4.0, "×");
        assertEquals(12.0, result, 0.0001);
    }

    @Test
    public void testDivision() {
        double result = Calculator.calculate(15.0, 3.0, "÷");
        assertEquals(5.0, result, 0.0001);
    }

    @Test
    public void testDivisionByZero() {
        double result = Calculator.calculate(15.0, 0.0, "÷");
        assertTrue(Double.isNaN(result));
    }

    @Test
    public void testPower() {
        double result = Calculator.calculate(2.0, 3.0, "^");
        assertEquals(8.0, result, 0.0001);
    }

    @Test
    public void testSin() {
        assertEquals(0.5, Calculator.sin(30.0), 0.0001);
        assertEquals(1.0, Calculator.sin(90.0), 0.0001);
        assertEquals(0.0, Calculator.sin(180.0), 0.0001);
    }

    @Test
    public void testCos() {
        assertEquals(0.5, Calculator.cos(60.0), 0.0001);
        assertEquals(1.0, Calculator.cos(0.0), 0.0001);
        assertEquals(0.0, Calculator.cos(90.0), 0.0001);
    }

    @Test
    public void testTan() {
        assertEquals(1.0, Calculator.tan(45.0), 0.0001);
        assertTrue(Double.isNaN(Calculator.tan(90.0)));
    }

    @Test
    public void testLogAndLn() {
        assertEquals(2.0, Calculator.log(100.0), 0.0001);
        assertEquals(1.0, Calculator.ln(Math.E), 0.0001);
        assertTrue(Double.isNaN(Calculator.log(-5.0)));
    }

    @Test
    public void testSqrt() {
        assertEquals(3.0, Calculator.sqrt(9.0), 0.0001);
        assertTrue(Double.isNaN(Calculator.sqrt(-1.0)));
    }

    @Test
    public void testFactorial() {
        assertEquals(120.0, Calculator.factorial(5.0), 0.0001);
        assertEquals(1.0, Calculator.factorial(0.0), 0.0001);
        assertTrue(Double.isNaN(Calculator.factorial(5.5)));
        assertTrue(Double.isNaN(Calculator.factorial(-2.0)));
    }

    @Test
    public void testFormattingInteger() {
        String result = Calculator.formatNumber(12.0);
        assertEquals("12", result);
    }

    @Test
    public void testFormattingDecimal() {
        String result = Calculator.formatNumber(12.345);
        assertEquals("12.345", result);
    }

    @Test
    public void testFormattingPrecisionIssue() {
        String result = Calculator.formatNumber(0.30000000000000004);
        assertEquals("0.3", result);
    }
}
