package com.Sachin.colorgrid;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class UsersActivity extends AppCompatActivity {

    RecyclerView usersRecyclerView;

    ArrayList<User> userList;

    UsersAdapter adapter;

    FirebaseAuth auth;

    FirebaseUser firebaseUser;

    DatabaseReference usersRef;

    ImageButton logoutBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_users);

        // INIT
        auth = FirebaseAuth.getInstance();

        firebaseUser = auth.getCurrentUser();

        usersRecyclerView =
                findViewById(R.id.usersRecyclerView);

        logoutBtn =
                findViewById(R.id.logoutBtn);

        // LOGOUT
        logoutBtn.setOnClickListener(v -> {

            FirebaseAuth.getInstance().signOut();

            Intent intent =
                    new Intent(
                            UsersActivity.this,
                            EmailLoginActivity.class
                    );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);

            finish();
        });

        // RECYCLER VIEW
        usersRecyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        userList = new ArrayList<>();

        adapter = new UsersAdapter(
                this,
                userList
        );

        usersRecyclerView.setAdapter(adapter);

        // FIREBASE
        usersRef = FirebaseDatabase.getInstance()
                .getReference()
                .child("users");

        loadUsers();
    }

    // LOAD USERS
    private void loadUsers() {

        usersRef.addValueEventListener(
                new ValueEventListener() {

                    @Override
                    public void onDataChange(
                            @NonNull DataSnapshot snapshot
                    ) {

                        userList.clear();

                        if (firebaseUser == null) {
                            return;
                        }

                        for (DataSnapshot dataSnapshot :
                                snapshot.getChildren()) {

                            User user =
                                    dataSnapshot.getValue(
                                            User.class
                                    );

                            // NULL SAFETY

                            if (user == null) {
                                continue;
                            }

                            if (user.getUid() == null) {
                                continue;
                            }

                            // SKIP CURRENT USER

                            if (user.getUid()
                                    .equals(firebaseUser.getUid())) {

                                continue;
                            }

                            // DEFAULT VALUES

                            if (user.getName() == null
                                    || user.getName().isEmpty()) {

                                user.setName("User");
                            }

                            if (user.getStatus() == null
                                    || user.getStatus().isEmpty()) {

                                user.setStatus("Offline");
                            }

                            userList.add(user);
                        }

                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(
                            @NonNull DatabaseError error
                    ) {
                    }
                }
        );
    }
}