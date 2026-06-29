package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private TextView tvEquation;
    private TextView tvResult;
    private View rowSci1;
    private View rowSci2;
    private Button btnSciToggle;

    private String currentInput = "";
    private Double operand1 = null;
    private String pendingOperator = "";
    private boolean isOperatorClicked = false;
    private boolean isScientificMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvEquation = findViewById(R.id.tvEquation);
        tvResult = findViewById(R.id.tvResult);
        rowSci1 = findViewById(R.id.rowSci1);
        rowSci2 = findViewById(R.id.rowSci2);
        btnSciToggle = findViewById(R.id.btnSciToggle);

        // Scientific Mode Toggle
        btnSciToggle.setOnClickListener(v -> toggleScientificMode());

        // Setup digit buttons
        int[] digitButtonIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        };

        View.OnClickListener digitClickListener = v -> {
            Button b = (Button) v;
            String digit = b.getText().toString();
            onDigitPressed(digit);
        };

        for (int id : digitButtonIds) {
            findViewById(id).setOnClickListener(digitClickListener);
        }

        // Setup operator buttons
        findViewById(R.id.btnAdd).setOnClickListener(v -> onOperatorPressed("+"));
        findViewById(R.id.btnSub).setOnClickListener(v -> onOperatorPressed("-"));
        findViewById(R.id.btnMul).setOnClickListener(v -> onOperatorPressed("×"));
        findViewById(R.id.btnDiv).setOnClickListener(v -> onOperatorPressed("÷"));
        findViewById(R.id.btnPower).setOnClickListener(v -> onOperatorPressed("^"));

        // Setup scientific constants
        findViewById(R.id.btnPi).setOnClickListener(v -> onConstantPressed(Math.PI));
        findViewById(R.id.btnE).setOnClickListener(v -> onConstantPressed(Math.E));

        // Setup scientific unary operations
        findViewById(R.id.btnSin).setOnClickListener(v -> onUnaryPressed("sin"));
        findViewById(R.id.btnCos).setOnClickListener(v -> onUnaryPressed("cos"));
        findViewById(R.id.btnTan).setOnClickListener(v -> onUnaryPressed("tan"));
        findViewById(R.id.btnLog).setOnClickListener(v -> onUnaryPressed("log"));
        findViewById(R.id.btnLn).setOnClickListener(v -> onUnaryPressed("ln"));
        findViewById(R.id.btnSqrt).setOnClickListener(v -> onUnaryPressed("sqrt"));
        findViewById(R.id.btnFactorial).setOnClickListener(v -> onUnaryPressed("!"));

        // Setup standard action buttons
        findViewById(R.id.btnDot).setOnClickListener(v -> onDotPressed());
        findViewById(R.id.btnAC).setOnClickListener(v -> onClearPressed());
        findViewById(R.id.btnDel).setOnClickListener(v -> onDeletePressed());
        findViewById(R.id.btnToggleSign).setOnClickListener(v -> onToggleSignPressed());
        findViewById(R.id.btnPercent).setOnClickListener(v -> onPercentPressed());
        findViewById(R.id.btnEqual).setOnClickListener(v -> onEqualPressed());
    }

    private void toggleScientificMode() {
        isScientificMode = !isScientificMode;
        if (isScientificMode) {
            rowSci1.setVisibility(View.VISIBLE);
            rowSci2.setVisibility(View.VISIBLE);
            btnSciToggle.setText("Standard Mode");
        } else {
            rowSci1.setVisibility(View.GONE);
            rowSci2.setVisibility(View.GONE);
            btnSciToggle.setText("Scientific Mode");
        }
    }

    private void onDigitPressed(String digit) {
        if (isOperatorClicked) {
            currentInput = "";
            isOperatorClicked = false;
        }

        // Avoid multiple leading zeros
        if (currentInput.equals("0") && digit.equals("0")) {
            return;
        }
        if (currentInput.equals("0")) {
            currentInput = digit;
        } else {
            currentInput += digit;
        }
        tvResult.setText(currentInput);
    }

    private void onDotPressed() {
        if (isOperatorClicked) {
            currentInput = "0";
            isOperatorClicked = false;
        }

        if (currentInput.isEmpty()) {
            currentInput = "0.";
        } else if (!currentInput.contains(".")) {
            currentInput += ".";
        }
        tvResult.setText(currentInput);
    }

    private void onConstantPressed(double val) {
        if (isOperatorClicked) {
            isOperatorClicked = false;
        }
        currentInput = Calculator.formatNumber(val);
        tvResult.setText(currentInput);
    }

    private void onUnaryPressed(String type) {
        double inputVal;
        if (!currentInput.isEmpty()) {
            inputVal = Double.parseDouble(currentInput);
        } else if (operand1 != null) {
            inputVal = operand1;
        } else {
            inputVal = 0.0;
        }

        double res = 0.0;
        switch (type) {
            case "sin": res = Calculator.sin(inputVal); break;
            case "cos": res = Calculator.cos(inputVal); break;
            case "tan": res = Calculator.tan(inputVal); break;
            case "log": res = Calculator.log(inputVal); break;
            case "ln":  res = Calculator.ln(inputVal); break;
            case "sqrt": res = Calculator.sqrt(inputVal); break;
            case "!":   res = Calculator.factorial(inputVal); break;
        }

        if (Double.isNaN(res) || Double.isInfinite(res)) {
            tvResult.setText("Error");
            resetCalculatorState();
            return;
        }

        String formatted = Calculator.formatNumber(res);
        if (!currentInput.isEmpty()) {
            currentInput = formatted;
            tvResult.setText(currentInput);
        } else if (operand1 != null) {
            operand1 = res;
            tvResult.setText(formatted);
        } else {
            currentInput = formatted;
            tvResult.setText(currentInput);
        }
    }

    private void onOperatorPressed(String operator) {
        if (currentInput.isEmpty()) {
            if (operand1 != null) {
                pendingOperator = operator;
                tvEquation.setText(Calculator.formatNumber(operand1) + " " + pendingOperator);
            }
            return;
        }

        double val = Double.parseDouble(currentInput);
        if (operand1 == null) {
            operand1 = val;
        } else if (!pendingOperator.isEmpty()) {
            double res = Calculator.calculate(operand1, val, pendingOperator);
            if (Double.isNaN(res) || Double.isInfinite(res)) {
                tvResult.setText("Error");
                resetCalculatorState();
                return;
            }
            operand1 = res;
            tvResult.setText(Calculator.formatNumber(operand1));
        }

        pendingOperator = operator;
        isOperatorClicked = true;
        tvEquation.setText(Calculator.formatNumber(operand1) + " " + pendingOperator);
    }

    private void onEqualPressed() {
        if (pendingOperator.isEmpty() || currentInput.isEmpty()) {
            return;
        }

        double val = Double.parseDouble(currentInput);
        double res = Calculator.calculate(operand1, val, pendingOperator);
        if (Double.isNaN(res) || Double.isInfinite(res)) {
            tvResult.setText("Error");
            resetCalculatorState();
            return;
        }

        tvEquation.setText(Calculator.formatNumber(operand1) + " " + pendingOperator + " " + Calculator.formatNumber(val) + " =");
        tvResult.setText(Calculator.formatNumber(res));

        currentInput = Calculator.formatNumber(res);
        operand1 = null;
        pendingOperator = "";
        isOperatorClicked = true;
    }

    private void onClearPressed() {
        resetCalculatorState();
        tvEquation.setText("");
        tvResult.setText("0");
    }

    private void onDeletePressed() {
        if (isOperatorClicked) {
            return;
        }
        if (currentInput.length() > 0) {
            currentInput = currentInput.substring(0, currentInput.length() - 1);
            if (currentInput.isEmpty() || currentInput.equals("-")) {
                currentInput = "";
                tvResult.setText("0");
            } else {
                tvResult.setText(currentInput);
            }
        }
    }

    private void onToggleSignPressed() {
        if (currentInput.isEmpty()) {
            if (operand1 != null) {
                operand1 = -operand1;
                tvResult.setText(Calculator.formatNumber(operand1));
            }
            return;
        }

        if (currentInput.equals("0")) {
            return;
        }

        if (currentInput.startsWith("-")) {
            currentInput = currentInput.substring(1);
        } else {
            currentInput = "-" + currentInput;
        }
        tvResult.setText(currentInput);
    }

    private void onPercentPressed() {
        if (currentInput.isEmpty()) {
            if (operand1 != null) {
                operand1 = operand1 / 100.0;
                tvResult.setText(Calculator.formatNumber(operand1));
            }
            return;
        }

        double val = Double.parseDouble(currentInput) / 100.0;
        currentInput = Calculator.formatNumber(val);
        tvResult.setText(currentInput);
    }

    private void resetCalculatorState() {
        currentInput = "";
        operand1 = null;
        pendingOperator = "";
        isOperatorClicked = false;
    }
}