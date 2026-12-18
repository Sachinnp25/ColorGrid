package com.Sachin.colorgrid;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class RecentChatsAdapter extends
        RecyclerView.Adapter<RecentChatsAdapter.ChatViewHolder> {

    Context context;

    ArrayList<RecentChat> chatList;

    public RecentChatsAdapter(
            Context context,
            ArrayList<RecentChat> chatList) {

        this.context = context;

        this.chatList = chatList;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view =
                LayoutInflater.from(context)
                        .inflate(
                                R.layout.item_recent_chat,
                                parent,
                                false
                        );

        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ChatViewHolder holder,
            int position) {

        RecentChat chat =
                chatList.get(position);

        holder.chatName.setText(
                chat.getName()
        );

        holder.lastMessage.setText(
                toCamelCase(
                        chat.getLastMessage()
                )
        );

        // FORMAT TIME

        String time =
                new SimpleDateFormat(
                        "hh:mm a",
                        Locale.getDefault()
                ).format(
                        new Date(
                                chat.getTimestamp()
                        )
                );

        holder.chatTime.setText(time);

        // UNREAD BADGE

        if (chat.getUnreadCount() > 0) {

            holder.unreadBadge
                    .setVisibility(View.VISIBLE);

            holder.unreadBadge
                    .setText(
                            String.valueOf(
                                    chat.getUnreadCount()
                            )
                    );

            holder.chatName.setTypeface(
                    null,
                    Typeface.BOLD
            );

            holder.lastMessage.setTypeface(
                    null,
                    Typeface.BOLD
            );

        } else {

            holder.unreadBadge
                    .setVisibility(View.GONE);

            holder.chatName.setTypeface(
                    null,
                    Typeface.NORMAL
            );

            holder.lastMessage.setTypeface(
                    null,
                    Typeface.NORMAL
            );
        }

        // OPEN CHAT

        holder.itemView.setOnClickListener(v -> {

            chat.setUnreadCount(0);

            chat.setSeen(true);

            notifyItemChanged(position);

            Intent intent =
                    new Intent(
                            context,
                            ChatActivity.class
                    );

            intent.putExtra(
                    "receiverUid",
                    chat.getUid()
            );

            intent.putExtra(
                    "receiverName",
                    chat.getName()
            );

            context.startActivity(intent);
        });

        // DELETE CHAT

        holder.itemView.setOnLongClickListener(v -> {

            new AlertDialog.Builder(context)
                    .setTitle("Delete Chat")
                    .setMessage(
                            "Remove this recent chat?"
                    )
                    .setPositiveButton(
                            "Delete",
                            (dialog, which) -> {

                                FirebaseDatabase
                                        .getInstance()
                                        .getReference(
                                                "recentChats"
                                        )
                                        .child(
                                                FirebaseAuth
                                                        .getInstance()
                                                        .getUid()
                                        )
                                        .child(
                                                chat.getUid()
                                        )
                                        .removeValue();

                                chatList.remove(position);

                                notifyItemRemoved(position);
                            })
                    .setNegativeButton(
                            "Cancel",
                            null
                    )
                    .show();

            return true;
        });
    }

    @Override
    public int getItemCount() {

        return chatList.size();
    }

    // CAMEL CASE

    private String toCamelCase(String input) {

        if (input == null || input.isEmpty()) {

            return input;
        }

        String[] words =
                input.toLowerCase().split(" ");

        StringBuilder builder =
                new StringBuilder();

        for (String word : words) {

            if (!word.isEmpty()) {

                builder.append(
                        Character.toUpperCase(
                                word.charAt(0)
                        )
                ).append(
                        word.substring(1)
                ).append(" ");
            }
        }

        return builder.toString().trim();
    }

    // VIEW HOLDER

    static class ChatViewHolder
            extends RecyclerView.ViewHolder {

        TextView chatName,
                lastMessage,
                chatTime,
                unreadBadge;

        public ChatViewHolder(
                @NonNull View itemView) {

            super(itemView);

            chatName =
                    itemView.findViewById(
                            R.id.chatName
                    );

            lastMessage =
                    itemView.findViewById(
                            R.id.lastMessage
                    );

            chatTime =
                    itemView.findViewById(
                            R.id.chatTime
                    );

            unreadBadge =
                    itemView.findViewById(
                            R.id.unreadBadge
                    );
        }
    }
}