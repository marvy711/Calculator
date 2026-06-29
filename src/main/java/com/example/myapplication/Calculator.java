package com.example.myapplication;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Calculator {

    public static double calculate(double op1, double op2, String operator) {
        switch (operator) {
            case "+": return op1 + op2;
            case "-": return op1 - op2;
            case "×": return op1 * op2;
            case "÷":
                if (op2 == 0) {
                    return Double.NaN;
                }
                return op1 / op2;
            case "^": return Math.pow(op1, op2);
            default: return 0;
        }
    }

    public static double sin(double degrees) {
        double result = Math.sin(Math.toRadians(degrees));
        return Math.abs(result) < 1e-15 ? 0.0 : result;
    }

    public static double cos(double degrees) {
        double result = Math.cos(Math.toRadians(degrees));
        return Math.abs(result) < 1e-15 ? 0.0 : result;
    }

    public static double tan(double degrees) {
        double cosVal = cos(degrees);
        if (cosVal == 0.0) {
            return Double.NaN;
        }
        double result = Math.tan(Math.toRadians(degrees));
        return Math.abs(result) < 1e-15 ? 0.0 : result;
    }

    public static double log(double val) {
        if (val <= 0) return Double.NaN;
        return Math.log10(val);
    }

    public static double ln(double val) {
        if (val <= 0) return Double.NaN;
        return Math.log(val);
    }

    public static double sqrt(double val) {
        if (val < 0) return Double.NaN;
        return Math.sqrt(val);
    }

    public static double square(double val) {
        return val * val;
    }

    public static double factorial(double val) {
        if (val < 0 || val != Math.floor(val)) {
            return Double.NaN;
        }
        if (val > 170) {
            return Double.POSITIVE_INFINITY;
        }
        double result = 1.0;
        for (int i = 1; i <= (int) val; i++) {
            result *= i;
        }
        return result;
    }

    public static String formatNumber(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return "Error";
        }
        try {
            BigDecimal bd = new BigDecimal(Double.toString(value));
            bd = bd.setScale(10, RoundingMode.HALF_UP).stripTrailingZeros();
            return bd.toPlainString();
        } catch (NumberFormatException e) {
            return "Error";
        }
    }
}
