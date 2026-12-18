package com.Sachin.colorgrid;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.concurrent.TimeUnit;

public class LoginActivity extends AppCompatActivity {

    EditText phone,
            otp;

    Button sendOtp,
            verifyOtp;

    FirebaseAuth auth;

    String verificationId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // AUTO LOGIN
        auth = FirebaseAuth.getInstance();

        if (auth.getCurrentUser() != null) {

            startActivity(
                    new Intent(
                            this,
                            MainActivity.class
                    )
            );

            finish();

            return;
        }

        setContentView(R.layout.activity_login);

        // INIT VIEWS
        phone =
                findViewById(R.id.phone);

        otp =
                findViewById(R.id.otp);

        sendOtp =
                findViewById(R.id.sendOtp);

        verifyOtp =
                findViewById(R.id.verifyOtp);

        // SEND OTP
        sendOtp.setOnClickListener(v -> {

            String number =
                    phone.getText()
                            .toString()
                            .trim();

            if (!number.matches("^\\+[0-9]{10,13}$")) {

                Toast.makeText(
                        this,
                        "Enter valid phone (+91XXXXXXXXXX)",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            PhoneAuthOptions options =
                    PhoneAuthOptions.newBuilder(auth)
                            .setPhoneNumber(number)
                            .setTimeout(
                                    60L,
                                    TimeUnit.SECONDS
                            )
                            .setActivity(this)
                            .setCallbacks(callbacks)
                            .build();

            PhoneAuthProvider.verifyPhoneNumber(
                    options
            );
        });

        // VERIFY OTP
        verifyOtp.setOnClickListener(v -> {

            String code =
                    otp.getText()
                            .toString()
                            .trim();

            if (code.isEmpty()) {

                Toast.makeText(
                        this,
                        "Enter OTP",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            if (verificationId == null) {

                Toast.makeText(
                        this,
                        "OTP not sent yet",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            PhoneAuthCredential credential =
                    PhoneAuthProvider.getCredential(
                            verificationId,
                            code
                    );

            signIn(credential);
        });
    }

    // CALLBACKS
    private final PhoneAuthProvider
            .OnVerificationStateChangedCallbacks callbacks =

            new PhoneAuthProvider
                    .OnVerificationStateChangedCallbacks() {

                @Override
                public void onVerificationCompleted(
                        @NonNull PhoneAuthCredential credential) {

                    signIn(credential);
                }

                @Override
                public void onVerificationFailed(
                        @NonNull FirebaseException e) {

                    Toast.makeText(
                            LoginActivity.this,
                            "Failed: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                }

                @Override
                public void onCodeSent(
                        @NonNull String id,
                        @NonNull PhoneAuthProvider
                                .ForceResendingToken token) {

                    verificationId = id;

                    Toast.makeText(
                            LoginActivity.this,
                            "OTP Sent",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            };

    // SIGN IN
    private void signIn(
            PhoneAuthCredential credential) {

        auth.signInWithCredential(credential)

                .addOnSuccessListener(authResult -> {

                    FirebaseUser firebaseUser =
                            auth.getCurrentUser();

                    if (firebaseUser == null) {
                        return;
                    }

                    String uid =
                            firebaseUser.getUid();

                    String phoneNumber =
                            firebaseUser.getPhoneNumber();

                    String name =
                            "User";

                    // SAVE USER
                    User user =
                            new User(
                                    uid,
                                    name,
                                    phoneNumber,
                                    "Online"
                            );

                    DatabaseReference userRef =
                            FirebaseDatabase
                                    .getInstance()
                                    .getReference("users")
                                    .child(uid);

                    userRef.setValue(user);

                    // SAVE FCM TOKEN
                    FirebaseMessaging.getInstance()
                            .getToken()
                            .addOnSuccessListener(token -> {

                                userRef.child("fcmToken")
                                        .setValue(token);
                            });

                    Toast.makeText(
                            this,
                            "Login Successful",
                            Toast.LENGTH_SHORT
                    ).show();

                    startActivity(
                            new Intent(
                                    LoginActivity.this,
                                    MainActivity.class
                            )
                    );

                    finish();
                })

                .addOnFailureListener(e ->

                        Toast.makeText(
                                this,
                                "Error: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
    }
}