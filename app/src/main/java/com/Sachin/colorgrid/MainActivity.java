package com.Sachin.colorgrid;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.Collections;

public class MainActivity extends AppCompatActivity {

    private ArrayList<Integer> userInput = new ArrayList<>();

    private SharedPreferences preferences;

    private String savedPattern = "";

    String[][] categories = {

            {"❤️","Family"},
            {"🤖","AI"},
            {"📸","Photos"},
            {"⚽","Sports"},
            {"🎮","Gaming"},
            {"🎬","Movies"},
            {"📚","Study"},
            {"🛒","Shop"},
            {"💬","Chat"},
            {"🎵","Music"},
            {"✈️","Travel"},
            {"🌌","Space"},
            {"🍔","Food"},
            {"💼","Work"},
            {"🎨","Design"},
            {"🧠","Ideas"}

    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        preferences = getSharedPreferences(
                "ColorGridSecurity",
                MODE_PRIVATE
        );

        savedPattern = preferences.getString(
                "grid_pattern",
                ""
        );

        ArrayList<String[]> shuffled =
                new ArrayList<>();

        Collections.addAll(
                shuffled,
                categories
        );

        Collections.shuffle(shuffled);

        for(int i=0;i<8;i++){

            int boxNo=i+1;

            int boxId=getResources()
                    .getIdentifier(
                            "box"+boxNo,
                            "id",
                            getPackageName()
                    );

            int emojiId=getResources()
                    .getIdentifier(
                            "emoji"+boxNo,
                            "id",
                            getPackageName()
                    );

            int labelId=getResources()
                    .getIdentifier(
                            "label"+boxNo,
                            "id",
                            getPackageName()
                    );

            LinearLayout box=findViewById(boxId);

            TextView emoji=findViewById(emojiId);

            TextView label=findViewById(labelId);

            emoji.setText(
                    shuffled.get(i)[0]
            );

            label.setText(
                    shuffled.get(i)[1]
            );

            box.setTag(boxNo);

            box.setOnClickListener(v ->
                    handleTap(
                            v,
                            (int)v.getTag()
                    ));
        }

        animateCardsEntrance();

        findViewById(
                R.id.titleText
        ).setOnLongClickListener(v -> {

            if(FirebaseAuth
                    .getInstance()
                    .getCurrentUser()!=null){

                startActivity(
                        new Intent(
                                this,
                                RecoveryPinActivity.class
                        )
                );

            }else{

                Toast.makeText(
                        this,
                        "OTP verification required",
                        Toast.LENGTH_SHORT
                ).show();
            }

            return true;
        });
    }

    private void handleTap(
            View view,
            int number){

        userInput.add(number);

        if(savedPattern.isEmpty()){

            if(userInput.size()==4){

                preferences.edit()
                        .putString(
                                "grid_pattern",
                                convertPattern()
                        )
                        .apply();

                savedPattern=
                        convertPattern();

                openPasscode();
            }

            return;
        }

        String current=
                convertPattern();

        if(!savedPattern.startsWith(current)){

            userInput.clear();

            Toast.makeText(
                    this,
                    "Wrong Pattern",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if(current.equals(savedPattern)){

            userInput.clear();

            new Handler()
                    .postDelayed(
                            this::openPasscode,
                            150
                    );
        }
    }

    private String convertPattern(){

        StringBuilder builder=
                new StringBuilder();

        for(Integer i:userInput){

            builder.append(i)
                    .append("-");
        }

        return builder.toString();
    }

    private void animateCardsEntrance(){

        for(int i=1;i<=8;i++){

            int id=
                    getResources()
                            .getIdentifier(
                                    "box"+i,
                                    "id",
                                    getPackageName()
                            );

            View card=
                    findViewById(id);

            if(card!=null){

                card.setAlpha(0f);

                card.setTranslationY(60f);

                card.animate()
                        .alpha(1f)
                        .translationY(0)
                        .setDuration(300)
                        .setStartDelay(i*40L)
                        .start();
            }
        }
    }

    private void openPasscode(){

        startActivity(
                new Intent(
                        MainActivity.this,
                        PasscodeActivity.class
                )
        );

        finish();
    }
}