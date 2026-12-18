package com.Sachin.colorgrid;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class UsersAdapter extends
        RecyclerView.Adapter<UsersAdapter.UserViewHolder> {

    Context context;

    ArrayList<User> userList;

    public UsersAdapter(
            Context context,
            ArrayList<User> userList) {

        this.context = context;

        this.userList = userList;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view =
                LayoutInflater.from(context)
                        .inflate(
                                R.layout.item_user,
                                parent,
                                false
                        );

        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull UserViewHolder holder,
            int position) {

        User user =
                userList.get(position);

        // SAFE NAME

        String name =
                user.getName();

        if (name == null || name.isEmpty()) {

            name = "User";
        }

        holder.userNameText.setText(name);

        // SAFE PHONE

        String phone =
                user.getPhone();

        if (phone == null || phone.isEmpty()) {

            phone = "No Number";
        }

        holder.userPhoneText.setText(phone);

        // OPEN PRIVATE CHAT

        String finalName = name;

        holder.itemView.setOnClickListener(v -> {

            if (user.getUid() == null) {
                return;
            }

            Intent intent =
                    new Intent(
                            context,
                            ChatActivity.class
                    );

            intent.putExtra(
                    "receiverUid",
                    user.getUid()
            );

            intent.putExtra(
                    "receiverName",
                    finalName
            );

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {

        return userList.size();
    }

    // VIEW HOLDER

    static class UserViewHolder
            extends RecyclerView.ViewHolder {

        TextView userNameText,
                userPhoneText;

        public UserViewHolder(
                @NonNull View itemView) {

            super(itemView);

            userNameText =
                    itemView.findViewById(
                            R.id.userNameText
                    );

            userPhoneText =
                    itemView.findViewById(
                            R.id.userPhoneText
                    );
        }
    }
}