package com.Sachin.colorgrid;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.FirebaseDatabase;

public class EmailLoginActivity extends AppCompatActivity {

    EditText emailEditText,
            passwordEditText,
            nameEditText;

    Button loginBtn,
            registerBtn;

    TextView otpLoginText;

    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_email_login);

        // FIREBASE
        auth = FirebaseAuth.getInstance();

        // AUTO LOGIN
        if (auth.getCurrentUser() != null) {

            startActivity(
                    new Intent(
                            EmailLoginActivity.this,
                            MainActivity.class
                    )
            );

            finish();

            return;
        }

        // INIT VIEWS
        nameEditText =
                findViewById(R.id.nameEditText);

        emailEditText =
                findViewById(R.id.emailEditText);

        passwordEditText =
                findViewById(R.id.passwordEditText);

        loginBtn =
                findViewById(R.id.loginBtn);

        registerBtn =
                findViewById(R.id.registerBtn);

        otpLoginText =
                findViewById(R.id.otpLoginText);

        // LOGIN
        loginBtn.setOnClickListener(v -> loginUser());

        // REGISTER
        registerBtn.setOnClickListener(v -> registerUser());

        // OTP LOGIN
        otpLoginText.setOnClickListener(v -> {

            startActivity(
                    new Intent(
                            EmailLoginActivity.this,
                            LoginActivity.class
                    )
            );
        });
    }

    // LOGIN USER
    private void loginUser() {

        String email =
                emailEditText.getText()
                        .toString()
                        .trim();

        String password =
                passwordEditText.getText()
                        .toString()
                        .trim();

        if (TextUtils.isEmpty(email) ||
                TextUtils.isEmpty(password)) {

            Toast.makeText(
                    this,
                    "Enter email and password",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        auth.signInWithEmailAndPassword(
                        email,
                        password
                )

                .addOnSuccessListener(authResult -> {

                    Toast.makeText(
                            this,
                            "Login Successful",
                            Toast.LENGTH_SHORT
                    ).show();

                    startActivity(
                            new Intent(
                                    EmailLoginActivity.this,
                                    MainActivity.class
                            )
                    );

                    finish();
                })

                .addOnFailureListener(e ->

                        Toast.makeText(
                                this,
                                e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }

    // REGISTER USER
    private void registerUser() {

        String name =
                nameEditText.getText()
                        .toString()
                        .trim();

        String email =
                emailEditText.getText()
                        .toString()
                        .trim();

        String password =
                passwordEditText.getText()
                        .toString()
                        .trim();

        if (TextUtils.isEmpty(name) ||
                TextUtils.isEmpty(email) ||
                TextUtils.isEmpty(password)) {

            Toast.makeText(
                    this,
                    "Fill all fields",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (password.length() < 6) {

            Toast.makeText(
                    this,
                    "Password must be at least 6 characters",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        auth.createUserWithEmailAndPassword(
                        email,
                        password
                )

                .addOnSuccessListener(authResult -> {

                    FirebaseUser user =
                            auth.getCurrentUser();

                    if (user == null) {
                        return;
                    }

                    String uid =
                            user.getUid();

                    // SAVE USER DATA
                    User firebaseUser =
                            new User(
                                    uid,
                                    name,
                                    email,
                                    "Online"
                            );

                    FirebaseDatabase.getInstance()
                            .getReference("users")
                            .child(uid)
                            .setValue(firebaseUser);

                    Toast.makeText(
                            this,
                            "Registration Successful",
                            Toast.LENGTH_SHORT
                    ).show();

                    startActivity(
                            new Intent(
                                    EmailLoginActivity.this,
                                    MainActivity.class
                            )
                    );

                    finish();
                })

                .addOnFailureListener(e ->

                        Toast.makeText(
                                this,
                                e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }
}