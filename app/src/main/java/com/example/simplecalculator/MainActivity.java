
package com.example.simplecalculator;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {
    TextView display;
    String current = "0", stored = "", operator = "";
    boolean fresh = true;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(15, 25, 15, 15);
        root.setBackgroundColor(Color.rgb(18,22,32));

        display = new TextView(this);
        display.setText("0");
        display.setTextSize(45);
        display.setTextColor(Color.WHITE);
        display.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        root.addView(display, new LinearLayout.LayoutParams(-1, 0, 1.2f));

        String[][] keys = {
            {"AC","⌫","%","÷"},
            {"7","8","9","×"},
            {"4","5","6","−"},
            {"1","2","3","+"},
            {"±","0",".","="}
        };

        for (String[] row : keys) {
            LinearLayout line = new LinearLayout(this);
            line.setOrientation(0);

            for (String key : row) {
                Button btn = new Button(this);
                btn.setText(key);
                btn.setTextSize(21);
                btn.setTextColor(Color.WHITE);
                btn.setAllCaps(false);

                int color = "+−×÷=".contains(key)
                    ? Color.rgb(245,145,55)
                    : Color.rgb(48,56,72);

                btn.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(color));

                LinearLayout.LayoutParams lp =
                    new LinearLayout.LayoutParams(0, -1, 1);

                lp.setMargins(5,5,5,5);
                line.addView(btn, lp);

                btn.setOnClickListener(v -> press(key));
            }

            root.addView(line, new LinearLayout.LayoutParams(-1,0,1));
        }

        setContentView(root);
    }

    void press(String k) {
        try {
            if (k.equals("AC")) {
                current="0"; stored=""; operator=""; fresh=true;
            }
            else if (k.equals("⌫")) {
                if (!fresh && current.length()>1)
                    current=current.substring(0,current.length()-1);
                else current="0";
            }
            else if ("+−×÷".contains(k)) {
                stored=current; operator=k; fresh=true;
            }
            else if (k.equals("=")) {
                if (!operator.isEmpty()) {
                    double a=Double.parseDouble(stored);
                    double b=Double.parseDouble(current);
                    double r;

                    switch(operator) {
                        case "+": r=a+b; break;
                        case "−": r=a-b; break;
                        case "×": r=a*b; break;
                        default:
                            if(b==0) throw new ArithmeticException();
                            r=a/b;
                    }

                    current=format(r);
                    operator="";
                    fresh=true;
                }
            }
            else if(k.equals("%")) {
                current=format(Double.parseDouble(current)/100);
                fresh=true;
            }
            else if(k.equals("±")) {
                current=format(-Double.parseDouble(current));
            }
            else if(k.equals(".")) {
                if(fresh) { current="0."; fresh=false; }
                else if(!current.contains(".")) current+=".";
            }
            else {
                if(fresh || current.equals("0")) {
                    current=k; fresh=false;
                } else if(current.length()<14) current+=k;
            }
        } catch(Exception e) {
            current="Error";
            operator="";
            stored="";
            fresh=true;
        }

        display.setText(current);
    }

    String format(double n) {
        if(!Double.isFinite(n)) return "Error";
        if(n==Math.rint(n) && Math.abs(n)<1e15)
            return String.valueOf((long)n);

        return String.format(java.util.Locale.US,"%.8f",n)
            .replaceAll("0+$","").replaceAll("\\\\.$","");
    }
}
