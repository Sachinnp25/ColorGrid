package com.Sachin.colorgrid;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

public class RecoveryPinActivity extends AppCompatActivity {

    TextView statusText;

    View dot1, dot2, dot3, dot4;

    StringBuilder enteredPin =
            new StringBuilder();

    SharedPreferences preferences;

    String savedRecoveryPin = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_passcode);

        statusText =
                findViewById(R.id.statusText);

        dot1 =
                findViewById(R.id.dot1);

        dot2 =
                findViewById(R.id.dot2);

        dot3 =
                findViewById(R.id.dot3);

        dot4 =
                findViewById(R.id.dot4);

        statusText.setText(
                "Enter Recovery PIN"
        );

        preferences =
                getSharedPreferences(
                        "ColorGridSecurity",
                        MODE_PRIVATE
                );

        savedRecoveryPin =
                preferences.getString(
                        "recovery_pin",
                        ""
                );

        int[] buttons = {

                R.id.btn0, R.id.btn1, R.id.btn2,
                R.id.btn3, R.id.btn4, R.id.btn5,
                R.id.btn6, R.id.btn7, R.id.btn8,
                R.id.btn9
        };

        // NUMBER BUTTONS
        for (int id : buttons) {

            Button btn =
                    findViewById(id);

            btn.setOnClickListener(v -> {

                if (enteredPin.length() < 4) {

                    enteredPin.append(
                            btn.getText()
                                    .toString()
                                    .charAt(0)
                    );

                    updateDots();
                }

                if (enteredPin.length() == 4) {

                    verifyRecoveryPin();
                }
            });
        }

        // DELETE BUTTON
        ImageButton deleteBtn =
                findViewById(R.id.deleteBtn);

        deleteBtn.setOnClickListener(v -> {

            if (enteredPin.length() > 0) {

                enteredPin.deleteCharAt(
                        enteredPin.length() - 1
                );

                updateDots();
            }
        });
    }

    // UPDATE DOTS
    private void updateDots() {

        View[] dots = {
                dot1,
                dot2,
                dot3,
                dot4
        };

        for (int i = 0; i < 4; i++) {

            if (i < enteredPin.length()) {

                dots[i].setBackgroundResource(
                        R.drawable.dot_filled
                );

            } else {

                dots[i].setBackgroundResource(
                        R.drawable.dot_empty
                );
            }
        }
    }

    // VERIFY RECOVERY PIN
    private void verifyRecoveryPin() {

        if (enteredPin.toString()
                .equals(savedRecoveryPin)) {

            // CLEAR SECURITY
            preferences.edit()
                    .remove("grid_pattern")
                    .remove("user_passcode")
                    .remove("recovery_pin")
                    .apply();

            Toast.makeText(
                    this,
                    "Security Reset Successful",
                    Toast.LENGTH_LONG
            ).show();

            startActivity(
                    new Intent(
                            RecoveryPinActivity.this,
                            MainActivity.class
                    )
            );

            finish();

        } else {

            enteredPin.setLength(0);

            updateDots();

            statusText.setText(
                    "Wrong Recovery PIN"
            );
        }
    }
}