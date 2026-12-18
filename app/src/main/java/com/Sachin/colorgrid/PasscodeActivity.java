package com.Sachin.colorgrid;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PasscodeActivity extends AppCompatActivity {

    TextView statusText;

    View dot1, dot2, dot3, dot4;

    StringBuilder enteredPin =
            new StringBuilder();

    int attempts = 0;

    boolean isLocked = false;

    // 🔐 STORAGE
    SharedPreferences preferences;

    String savedPin = "";

    String savedRecoveryPin = "";

    boolean creatingRecoveryPin = false;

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

        // 🔐 SHARED PREFERENCES
        preferences =
                getSharedPreferences(
                        "ColorGridSecurity",
                        MODE_PRIVATE
                );

        savedPin =
                preferences.getString(
                        "user_passcode",
                        ""
                );

        savedRecoveryPin =
                preferences.getString(
                        "recovery_pin",
                        ""
                );

        // FIRST TIME SETUP MESSAGE
        if (savedPin.isEmpty()) {

            statusText.setText(
                    "Let's personalize your access"
            );

        } else {

            statusText.setText(
                    "Continue where you left off"
            );
        }

        int[] buttons = {

                R.id.btn0, R.id.btn1, R.id.btn2,
                R.id.btn3, R.id.btn4, R.id.btn5,
                R.id.btn6, R.id.btn7, R.id.btn8,
                R.id.btn9
        };

        // 🔢 NUMBER BUTTONS
        for (int id : buttons) {

            Button btn =
                    findViewById(id);

            btn.setOnClickListener(v -> {

                if (isLocked) return;

                // PREMIUM TAP ANIMATION

                v.animate()
                        .scaleX(0.88f)
                        .scaleY(0.88f)
                        .alpha(0.75f)
                        .setDuration(70)
                        .withEndAction(() ->

                                v.animate()
                                        .scaleX(1f)
                                        .scaleY(1f)
                                        .alpha(1f)
                                        .setDuration(110)
                        );

                if (enteredPin.length() < 4) {

                    enteredPin.append(
                            btn.getText()
                                    .toString()
                                    .charAt(0)
                    );

                    updateDots();
                }

                // CHECK PIN

                if (enteredPin.length() == 4) {

                    checkPin();
                }
            });
        }

        // ⌫ DELETE BUTTON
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

    // 🔘 UPDATE DOTS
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

    // 🔐 CHECK PIN
    private void checkPin() {

        String pin =
                enteredPin.toString();

        // FIRST TIME LOGIN PIN SETUP
        if (savedPin.isEmpty()) {

            preferences.edit()
                    .putString(
                            "user_passcode",
                            pin
                    )
                    .apply();

            savedPin = pin;

            creatingRecoveryPin = true;

            enteredPin.setLength(0);

            updateDots();

            statusText.setText(
                    "Add a backup sequence"
            );

            Toast.makeText(
                    this,
                    "Primary sequence saved",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // CREATE RECOVERY PIN
        if (savedRecoveryPin.isEmpty()
                && creatingRecoveryPin) {

            preferences.edit()
                    .putString(
                            "recovery_pin",
                            pin
                    )
                    .apply();

            savedRecoveryPin = pin;

            Toast.makeText(
                    this,
                    "Backup sequence ready",
                    Toast.LENGTH_SHORT
            ).show();

            openChat();

            return;
        }

        // VERIFY LOGIN PIN
        if (pin.equals(savedPin)) {

            statusText.setText(
                    "Welcome back"
            );

            openChat();

        } else {

            attempts++;

            enteredPin.setLength(0);

            updateDots();

            statusText.setText(
                    "That combination didn't work"
            );

            statusText.animate()
                    .translationX(18f)
                    .setDuration(50)
                    .withEndAction(() ->

                            statusText.animate()
                                    .translationX(-18f)
                                    .setDuration(50)
                                    .withEndAction(() ->

                                            statusText.animate()
                                                    .translationX(0f)
                                                    .setDuration(50)
                                    )
                    );

            if (attempts >= 5) {

                lockUser();
            }
        }
    }

    // 🚀 OPEN CHAT
    private void openChat() {

        startActivity(
                new Intent(
                        PasscodeActivity.this,
                        ChatsActivity.class
                )
        );

        finish();
    }

    // ⏳ TEMPORARY LOCK
    private void lockUser() {

        isLocked = true;

        new CountDownTimer(
                30000,
                1000
        ) {

            @Override
            public void onTick(
                    long millisUntilFinished) {

                statusText.setText(
                        "Wait "
                                + (millisUntilFinished / 1000)
                                + "s"
                );
            }

            @Override
            public void onFinish() {

                isLocked = false;

                attempts = 0;

                statusText.setText(
                        "Continue where you left off"
                );
            }

        }.start();
    }
}