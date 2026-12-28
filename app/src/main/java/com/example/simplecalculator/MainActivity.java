package com.example.simplecalculator;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {
    private TextView display;
    private String current = "0", stored = "";
    private String operator = "";
    private boolean fresh = true;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18, 28, 18, 18);
        root.setBackgroundColor(Color.rgb(18, 22, 32));

        display = new TextView(this);
        display.setText("0");
        display.setTextColor(Color.WHITE);
        display.setTextSize(42);
        display.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        display.setPadding(8, 20, 8, 20);
        root.addView(display, new LinearLayout.LayoutParams(-1, 0, 1.2f));

        String[][] keys = {
            {"AC", "⌫", "%", "÷"},
            {"7", "8", "9", "×"},
            {"4", "5", "6", "−"},
            {"1", "2", "3", "+"},
            {"±", "0", ".", "="}
        };
        for (String[] row : keys) {
            LinearLayout line = new LinearLayout(this);
            line.setOrientation(LinearLayout.HORIZONTAL);
            for (String key : row) {
                Button btn = new Button(this);
                btn.setText(key);
                btn.setTextSize(22);
                btn.setAllCaps(false);
                btn.setTextColor(Color.WHITE);
                btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                    key.matches("[÷×−+=]") ? Color.rgb(245, 145, 55) : Color.rgb(48, 56, 72)));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, 0, 1);
                lp.setMargins(5, 5, 5, 5);
                line.addView(btn, lp);
                btn.setOnClickListener(v -> press(key));
            }
            root.addView(line, new LinearLayout.LayoutParams(-1, 0, 1));
        }
        setContentView(root);
    }

    private void update() { display.setText(current); }
    private void press(String k) {
        try {
            if (k.equals("AC")) { current = "0"; stored = ""; operator = ""; fresh = true; }
            else if (k.equals("⌫")) {
                if (!fresh && current.length() > 1) current = current.substring(0, current.length()-1);
                else current = "0";
            } else if (k.matches("[÷×−+]")) {
                stored = current; operator = k; fresh = true;
            } else if (k.equals("=")) {
                if (!operator.isEmpty()) {
                    double a = Double.parseDouble(stored), b = Double.parseDouble(current), result;
                    switch (operator) {
                        case "+": result = a+b; break;
                        case "−": result = a-b; break;
                        case "×": result = a*b; break;
                        default: if (b == 0) throw new ArithmeticException(); result = a/b;
                    }
                    current = format(result); operator = ""; fresh = true;
                }
            } else if (k.equals("%")) {
                current = format(Double.parseDouble(current)/100.0); fresh = true;
            } else if (k.equals("±")) {
                current = format(-Double.parseDouble(current));
            } else if (k.equals(".")) {
                if (fresh) { current = "0."; fresh = false; }
                else if (!current.contains(".")) current += ".";
            } else {
                if (fresh || current.equals("0")) { current = k; fresh = false; }
                else if (current.length() < 14) current += k;
            }
        } catch (Exception e) {
            current = "Error"; stored = ""; operator = ""; fresh = true;
        }
        update();
    }
    private String format(double n) {
        if (Double.isNaN(n) || Double.isInfinite(n)) return "Error";
        if (n == Math.rint(n) && Math.abs(n) < 1e15) return String.valueOf((long)n);
        return String.format(java.util.Locale.US, "%.8f", n).replaceAll("0+$", "").replaceAll("\\\\.$", "");
    }
}
