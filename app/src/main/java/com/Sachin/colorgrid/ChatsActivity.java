package com.Sachin.colorgrid;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;

public class ChatsActivity extends AppCompatActivity {

    RecyclerView chatsRecyclerView;

    FloatingActionButton newChatBtn;

    ImageButton logoutBtn;

    ArrayList<RecentChat> chatList;

    RecentChatsAdapter adapter;

    DatabaseReference recentChatsRef,
            myUserRef;

    FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chats);

        // REQUEST NOTIFICATION PERMISSION
        requestNotificationPermission();

        // INIT VIEWS
        chatsRecyclerView =
                findViewById(R.id.chatsRecyclerView);

        newChatBtn =
                findViewById(R.id.newChatBtn);

        logoutBtn =
                findViewById(R.id.logoutBtn);

        // CURRENT USER
        currentUser =
                FirebaseAuth.getInstance()
                        .getCurrentUser();

        if (currentUser == null) {

            startActivity(
                    new Intent(
                            ChatsActivity.this,
                            LoginActivity.class
                    )
            );

            finish();

            return;
        }

        // FIREBASE
        FirebaseDatabase database =
                FirebaseDatabase.getInstance();

        recentChatsRef =
                database.getReference("recentChats")
                        .child(currentUser.getUid());

        myUserRef =
                database.getReference("users")
                        .child(currentUser.getUid());

        // ONLINE STATUS
        myUserRef.child("status")
                .setValue("Online");

        // CHAT LIST
        chatList =
                new ArrayList<>();

        adapter =
                new RecentChatsAdapter(
                        this,
                        chatList
                );

        chatsRecyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        chatsRecyclerView.setAdapter(adapter);

        // LOAD CHATS
        loadChats();

        // NEW CHAT
        newChatBtn.setOnClickListener(v -> {

            startActivity(
                    new Intent(
                            ChatsActivity.this,
                            UsersActivity.class
                    )
            );
        });

        // LOGOUT
        logoutBtn.setOnClickListener(v -> {

            myUserRef.child("status")
                    .setValue("Offline");

            FirebaseAuth.getInstance()
                    .signOut();

            startActivity(
                    new Intent(
                            ChatsActivity.this,
                            LoginActivity.class
                    )
            );

            finishAffinity();
        });
    }

    // LOAD RECENT CHATS
    private void loadChats() {

        recentChatsRef.addValueEventListener(
                new ValueEventListener() {

                    @Override
                    public void onDataChange(
                            @NonNull DataSnapshot snapshot) {

                        chatList.clear();

                        for (DataSnapshot data :
                                snapshot.getChildren()) {

                            RecentChat chat =
                                    data.getValue(
                                            RecentChat.class
                                    );

                            if (chat != null) {

                                chatList.add(chat);
                            }
                        }

                        // SORT LATEST FIRST
                        Collections.sort(
                                chatList,
                                (a, b) -> Long.compare(
                                        b.getTimestamp(),
                                        a.getTimestamp()
                                )
                        );

                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(
                            @NonNull DatabaseError error) {
                    }
                });
    }

    // NOTIFICATION PERMISSION
    private void requestNotificationPermission() {

        if (Build.VERSION.SDK_INT >=
                Build.VERSION_CODES.TIRAMISU) {

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{
                                Manifest.permission
                                        .POST_NOTIFICATIONS
                        },
                        101
                );
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (myUserRef != null) {

            myUserRef.child("status")
                    .setValue("Online");
        }
    }

    @Override
    protected void onPause() {
        super.onPause();

        if (myUserRef != null) {

            myUserRef.child("status")
                    .setValue("Offline");
        }
    }
}