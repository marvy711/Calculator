package com.example.myapplication;

public class ExpressionEvaluator {
    private final String str;
    private int pos = -1;
    private int ch;
    private final boolean isDegreeMode;

    public ExpressionEvaluator(String str, boolean isDegreeMode) {
        this.str = preprocess(str);
        this.isDegreeMode = isDegreeMode;
    }

    private String preprocess(String s) {
        if (s == null) return "";
        // Normalize common operator representations
        s = s.replace("×", "*")
             .replace("÷", "/");

        // Insert implicit multiplication
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char current = s.charAt(i);
            sb.append(current);

            if (i < s.length() - 1) {
                char next = s.charAt(i + 1);
                if (isValueEnd(current) && isValueStart(next)) {
                    sb.append("*");
                }
            }
        }
        return sb.toString();
    }

    private static boolean isValueEnd(char c) {
        return Character.isDigit(c) || c == ')' || c == 'π' || c == 'e' || c == '!' || c == '%' || c == '.';
    }

    private static boolean isValueStart(char c) {
        return Character.isDigit(c) || c == '(' || c == 'π' || c == 'e' || (c >= 'a' && c <= 'z');
    }

    private void nextChar() {
        ch = (++pos < str.length()) ? str.charAt(pos) : -1;
    }

    private boolean eat(int charToEat) {
        while (ch == ' ') nextChar();
        if (ch == charToEat) {
            nextChar();
            return true;
        }
        return false;
    }

    public double parse() {
        nextChar();
        double x = parseExpression();
        // Skip spaces at the end
        while (ch == ' ') nextChar();
        if (pos < str.length()) {
            throw new RuntimeException("Unexpected: " + (char) ch);
        }
        return x;
    }

    // expression = term | expression `+` term | expression `-` term
    private double parseExpression() {
        double x = parseTerm();
        for (;;) {
            if      (eat('+')) x += parseTerm(); // addition
            else if (eat('-')) x -= parseTerm(); // subtraction
            else return x;
        }
    }

    // term = factor | term `*` factor | term `/` factor
    private double parseTerm() {
        double x = parseFactor();
        for (;;) {
            if      (eat('*')) x *= parseFactor(); // multiplication
            else if (eat('/')) {
                double divisor = parseFactor();
                if (divisor == 0) throw new ArithmeticException("Division by zero");
                x /= divisor; // division
            }
            else return x;
        }
    }

    // factor = primary | primary `^` factor
    private double parseFactor() {
        double x = parsePrimary();
        if (eat('^')) x = Math.pow(x, parseFactor()); // right-associative exponentiation
        
        // Handle postfix operators like ! or %
        while (ch == '!' || ch == '%') {
            if (eat('!')) {
                x = factorial(x);
            } else if (eat('%')) {
                x = x / 100.0;
            }
        }
        return x;
    }

    private double parsePrimary() {
        if (eat('+')) return +parsePrimary(); // unary plus
        if (eat('-')) return -parsePrimary(); // unary minus

        double x;
        int startPos = this.pos;
        if (eat('(')) { // parentheses
            x = parseExpression();
            if (!eat(')')) throw new RuntimeException("Missing closing parenthesis");
            // check for postfix operators after parenthesis, e.g. (2+3)!
            while (ch == '!' || ch == '%') {
                if (eat('!')) {
                    x = factorial(x);
                } else if (eat('%')) {
                    x = x / 100.0;
                }
            }
        } else if ((ch >= '0' && ch <= '9') || ch == '.') { // numbers
            while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
            x = Double.parseDouble(str.substring(startPos, this.pos));
            // check for postfix operators after number
            while (ch == '!' || ch == '%') {
                if (eat('!')) {
                    x = factorial(x);
                } else if (eat('%')) {
                    x = x / 100.0;
                }
            }
        } else if (ch >= 'a' && ch <= 'z' || ch == 'π') { // functions or constants
            if (ch == 'π') {
                nextChar();
                x = Math.PI;
            } else {
                while ((ch >= 'a' && ch <= 'z')) nextChar();
                String name = str.substring(startPos, this.pos);
                
                if (name.equals("pi")) {
                    x = Math.PI;
                } else if (name.equals("e")) {
                    x = Math.E;
                } else {
                    if (!eat('(')) throw new RuntimeException("Expected '(' after function: " + name);
                    double arg = parseExpression();
                    if (!eat(')')) throw new RuntimeException("Missing closing parenthesis for function " + name);
                    
                    switch (name) {
                        case "sin":
                            x = isDegreeMode ? Math.sin(Math.toRadians(arg)) : Math.sin(arg);
                            break;
                        case "cos":
                            x = isDegreeMode ? Math.cos(Math.toRadians(arg)) : Math.cos(arg);
                            break;
                        case "tan":
                            if (isDegreeMode && Math.abs(cosDegrees(arg)) < 1e-15) {
                                throw new ArithmeticException("Tangent undefined");
                            }
                            x = isDegreeMode ? Math.tan(Math.toRadians(arg)) : Math.tan(arg);
                            break;
                        case "asin":
                            double valAsin = Math.asin(arg);
                            if (Double.isNaN(valAsin)) throw new ArithmeticException("Invalid asin domain");
                            x = isDegreeMode ? Math.toDegrees(valAsin) : valAsin;
                            break;
                        case "acos":
                            double valAcos = Math.acos(arg);
                            if (Double.isNaN(valAcos)) throw new ArithmeticException("Invalid acos domain");
                            x = isDegreeMode ? Math.toDegrees(valAcos) : valAcos;
                            break;
                        case "atan":
                            double valAtan = Math.atan(arg);
                            x = isDegreeMode ? Math.toDegrees(valAtan) : valAtan;
                            break;
                        case "sinh":
                            x = Math.sinh(arg);
                            break;
                        case "cosh":
                            x = Math.cosh(arg);
                            break;
                        case "tanh":
                            x = Math.tanh(arg);
                            break;
                        case "ln":
                            if (arg <= 0) throw new ArithmeticException("Logarithm of non-positive number");
                            x = Math.log(arg);
                            break;
                        case "log":
                            if (arg <= 0) throw new ArithmeticException("Logarithm of non-positive number");
                            x = Math.log10(arg);
                            break;
                        case "sqrt":
                            if (arg < 0) throw new ArithmeticException("Square root of negative number");
                            x = Math.sqrt(arg);
                            break;
                        case "cbrt":
                            x = Math.cbrt(arg);
                            break;
                        default:
                            throw new RuntimeException("Unknown function: " + name);
                    }
                }
            }
            // check for postfix operators after function/constant
            while (ch == '!' || ch == '%') {
                if (eat('!')) {
                    x = factorial(x);
                } else if (eat('%')) {
                    x = x / 100.0;
                }
            }
        } else {
            throw new RuntimeException("Unexpected: " + (char)ch);
        }

        return x;
    }

    private double cosDegrees(double angle) {
        double result = Math.cos(Math.toRadians(angle));
        return Math.abs(result) < 1e-15 ? 0.0 : result;
    }

    private double factorial(double val) {
        if (val < 0 || val != Math.floor(val)) {
            throw new ArithmeticException("Factorial only defined for non-negative integers");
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
}
