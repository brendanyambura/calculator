package com.calculator;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

/**
 * MainActivity handles the logic for a robust Android Calculator.
 * Features include basic arithmetic, advanced functions (sqrt, square, percent),
 * field swapping, focus management, and persistent calculation history.
 */
public class MainActivity extends AppCompatActivity {

    private EditText etFirstNumber, etSecondNumber;
    private TextView tvResult, tvHistory;
    private StringBuilder historyBuilder = new StringBuilder();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // --- View Initialization ---
        etFirstNumber = findViewById(R.id.etFirstNumber);
        etSecondNumber = findViewById(R.id.etSecondNumber);
        tvResult = findViewById(R.id.tvResult);
        tvHistory = findViewById(R.id.tvHistory);

        // --- Arithmetic Button Listeners ---
        findViewById(R.id.btnAdd).setOnClickListener(v -> handleArithmetic('+'));
        findViewById(R.id.btnSubtract).setOnClickListener(v -> handleArithmetic('-'));
        findViewById(R.id.btnMultiply).setOnClickListener(v -> handleArithmetic('*'));
        findViewById(R.id.btnDivide).setOnClickListener(v -> handleArithmetic('/'));

        // --- Advanced Function Listeners ---
        findViewById(R.id.btnSqrt).setOnClickListener(v -> calculateUnary('√'));
        findViewById(R.id.btnSquare).setOnClickListener(v -> calculateUnary('²'));
        findViewById(R.id.btnPercent).setOnClickListener(v -> calculatePercent());

        // --- Utility Listeners ---
        findViewById(R.id.btnSwap).setOnClickListener(v -> swapFields());
        findViewById(R.id.btnClear).setOnClickListener(v -> clearFields());

        // --- State Restoration Logic ---
        // This ensures that when the device rotates, the user doesn't lose their 
        // calculation history or the last computed result.
        if (savedInstanceState != null) {
            String history = savedInstanceState.getString("history", "");
            historyBuilder = new StringBuilder(history);
            tvHistory.setText(history);
            
            String result = savedInstanceState.getString("result", getString(R.string.label_result));
            tvResult.setText(result);
        }
    }

    /**
     * Saves the current application state (history and result text) 
     * before the Activity is destroyed (e.g., during rotation).
     */
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("history", historyBuilder.toString());
        outState.putString("result", tvResult.getText().toString());
    }

    /**
     * Swaps the content of the two input fields gracefully.
     */
    private void swapFields() {
        String temp = etFirstNumber.getText().toString();
        etFirstNumber.setText(etSecondNumber.getText().toString());
        etSecondNumber.setText(temp);
        showToast("Fields Swapped");
    }

    /**
     * Handles basic arithmetic with focus flow management.
     */
    private void handleArithmetic(char operator) {
        String s1 = etFirstNumber.getText().toString().trim();
        String s2 = etSecondNumber.getText().toString().trim();

        // UX Improvement: If first box is filled but second is empty, 
        // move focus to encourage the user to type the second number.
        if (!s1.isEmpty() && s2.isEmpty()) {
            etSecondNumber.requestFocus();
        }

        if (s1.isEmpty() || s2.isEmpty()) {
            showToast(getString(R.string.error_empty));
            return;
        }

        try {
            double n1 = parseSafe(s1);
            double n2 = parseSafe(s2);
            double result = 0;
            String opSymbol = "";

            switch (operator) {
                case '+': result = n1 + n2; opSymbol = "+"; break;
                case '-': result = n1 - n2; opSymbol = "-"; break;
                case '*': result = n1 * n2; opSymbol = "×"; break;
                case '/':
                    if (n2 == 0) {
                        tvResult.setText(getString(R.string.error_divide_by_zero));
                        return;
                    }
                    result = n1 / n2;
                    opSymbol = "÷";
                    break;
            }

            displayResult(result, String.format(Locale.US, "%s %s %s", formatDouble(n1), opSymbol, formatDouble(n2)));
        } catch (NumberFormatException e) {
            showToast(getString(R.string.error_invalid));
        }
    }

    /**
     * Calculates unary operations (Sqrt, Square) based on active field focus.
     */
    private void calculateUnary(char type) {
        // Determine which field to use: Focused one, or default to Field 1
        EditText activeField = etSecondNumber.hasFocus() ? etSecondNumber : etFirstNumber;
        String input = activeField.getText().toString().trim();
        String fieldName = (activeField == etFirstNumber) ? "Field 1" : "Field 2";

        if (input.isEmpty()) {
            showToast(getString(R.string.error_empty) + " in " + fieldName);
            return;
        }

        try {
            double val = parseSafe(input);
            double result;
            String expression;

            if (type == '√') {
                if (val < 0) {
                    showToast(getString(R.string.error_negative_sqrt));
                    return;
                }
                result = Math.sqrt(val);
                expression = "√(" + formatDouble(val) + ")";
            } else { // Square
                result = val * val;
                expression = "(" + formatDouble(val) + ")²";
            }

            displayResult(result, expression + " [" + fieldName + "]");
        } catch (NumberFormatException e) {
            showToast(getString(R.string.error_invalid));
        }
    }

    private void calculatePercent() {
        String s1 = etFirstNumber.getText().toString().trim();
        String s2 = etSecondNumber.getText().toString().trim();

        if (s1.isEmpty()) {
            showToast(getString(R.string.error_empty));
            return;
        }

        try {
            double n1 = parseSafe(s1);
            double result;
            String expression;

            if (s2.isEmpty()) {
                result = n1 / 100.0;
                expression = formatDouble(n1) + "%";
            } else {
                double n2 = parseSafe(s2);
                result = (n1 / 100.0) * n2;
                expression = String.format(Locale.US, getString(R.string.msg_percent_of), formatDouble(n1), formatDouble(n2));
            }
            displayResult(result, expression);
        } catch (NumberFormatException e) {
            showToast(getString(R.string.error_invalid));
        }
    }

    /**
     * Defensive parsing helper to handle whitespace or incomplete decimals.
     */
    private double parseSafe(String input) throws NumberFormatException {
        if (input.equals(".") || input.equals("-")) throw new NumberFormatException();
        return Double.parseDouble(input);
    }

    private void displayResult(double result, String expression) {
        String formattedResult = formatDouble(result);
        tvResult.setText(String.format(Locale.US, "%s %s", getString(R.string.label_result), formattedResult));
        
        // Log to history: Newest entries appear at the top
        String historyEntry = expression + " = " + formattedResult + "\n";
        historyBuilder.insert(0, historyEntry);
        tvHistory.setText(historyBuilder.toString());
    }

    /**
     * Helper to format numbers cleanly: 5.0 becomes "5", 5.5 remains "5.5".
     */
    private String formatDouble(double d) {
        if (d == (long) d)
            return String.format(Locale.US, "%d", (long) d);
        else
            return String.format(Locale.US, "%s", d);
    }

    private void clearFields() {
        etFirstNumber.setText("");
        etSecondNumber.setText("");
        tvResult.setText(getString(R.string.label_result));
        historyBuilder = new StringBuilder();
        tvHistory.setText("");
        etFirstNumber.requestFocus();
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
