package com.Sachin.colorgrid;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.view.ContextThemeWrapper;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MessageAdapter
        extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int ITEM_SENT = 1;

    private static final int ITEM_RECEIVED = 2;

    ArrayList<Message> messageList;

    String currentUserId;

    public MessageAdapter(
            ArrayList<Message> messageList,
            String currentUserId) {

        this.messageList = messageList;

        this.currentUserId = currentUserId;
    }

    @Override
    public int getItemViewType(int position) {

        Message message =
                messageList.get(position);

        if (message.getSenderId() != null
                &&
                message.getSenderId()
                        .equals(currentUserId)) {

            return ITEM_SENT;

        } else {

            return ITEM_RECEIVED;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        if (viewType == ITEM_SENT) {

            View view =
                    LayoutInflater.from(parent.getContext())
                            .inflate(
                                    R.layout.item_sent,
                                    parent,
                                    false
                            );

            return new SentViewHolder(view);

        } else {

            View view =
                    LayoutInflater.from(parent.getContext())
                            .inflate(
                                    R.layout.item_received,
                                    parent,
                                    false
                            );

            return new ReceivedViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(
            @NonNull RecyclerView.ViewHolder holder,
            int position) {

        Message message =
                messageList.get(position);

        holder.itemView.setAlpha(0f);

        holder.itemView.animate()
                .alpha(1f)
                .setDuration(180)
                .start();

        String time =
                formatTime(
                        message.getTimestamp()
                );

        // SENT MESSAGE

        if (holder instanceof SentViewHolder) {

            SentViewHolder viewHolder =
                    (SentViewHolder) holder;

            // REPLY PREVIEW

            if (message.getReplyMessage() != null
                    && !message.getReplyMessage().isEmpty()) {

                viewHolder.sentReplyLayout
                        .setVisibility(View.VISIBLE);

                viewHolder.sentReplyMessage
                        .setText(
                                message.getReplyMessage()
                        );

                if (message.getReplySender() != null
                        &&
                        message.getReplySender()
                                .equals(currentUserId)) {

                    viewHolder.sentReplySender
                            .setText("You");

                } else {

                    viewHolder.sentReplySender
                            .setText("Message");
                }

            } else {

                viewHolder.sentReplyLayout
                        .setVisibility(View.GONE);
            }

            // TEXT MESSAGE

            if (message.getMessage() != null
                    && !message.getMessage().isEmpty()) {

                viewHolder.sentMessage
                        .setVisibility(View.VISIBLE);

                String finalMessage =
                        toCamelCase(
                                message.getMessage()
                        );

                if (message.isEdited()) {

                    finalMessage =
                            finalMessage + " (edited)";
                }

                viewHolder.sentMessage
                        .setText(finalMessage);

            } else {

                viewHolder.sentMessage
                        .setVisibility(View.GONE);
            }

            // IMAGE

            if (message.getImageUrl() != null
                    && !message.getImageUrl().isEmpty()) {

                viewHolder.sentImage
                        .setVisibility(View.VISIBLE);

                Glide.with(
                                viewHolder.itemView.getContext()
                        )
                        .load(message.getImageUrl())
                        .into(viewHolder.sentImage);
                viewHolder.sentImage.setOnClickListener(v -> {

                    Context context =
                            viewHolder.itemView.getContext();

                    Intent intent =
                            new Intent(
                                    context,
                                    ImageViewerActivity.class
                            );

                    intent.putExtra(
                            "imageUrl",
                            message.getImageUrl()
                    );

                    context.startActivity(intent);
                });

            } else {

                viewHolder.sentImage
                        .setVisibility(View.GONE);
            }

            // TIME

            viewHolder.sentTime.setText(time);

            // SEEN STATUS

            if (message.isSeen()) {

                viewHolder.seenStatus
                        .setText("✓✓");

                viewHolder.seenStatus
                        .setTextColor(
                                0xFF53BDEB
                        );

            } else {

                viewHolder.seenStatus
                        .setText("✓");

                viewHolder.seenStatus
                        .setTextColor(
                                0xFFB0BEC5
                        );
            }

            // LONG PRESS MENU

            holder.itemView.setOnLongClickListener(v -> {

                Context context =
                        holder.itemView.getContext();

                Context wrapper =
                        new ContextThemeWrapper(
                                context,
                                R.style.DarkPopupMenu
                        );

                PopupMenu popupMenu =
                        new PopupMenu(
                                wrapper,
                                holder.itemView
                        );

                popupMenu.getMenu()
                        .add("Edit");

                popupMenu.getMenu()
                        .add("Delete");

                popupMenu.setOnMenuItemClickListener(item -> {

                    String title =
                            item.getTitle()
                                    .toString();

                    // EDIT

                    if (title.equals("Edit")) {

                        EditText editText =
                                new EditText(context);

                        editText.setText(
                                message.getMessage()
                        );

                        new AlertDialog.Builder(context)
                                .setTitle("Edit Message")
                                .setView(editText)
                                .setPositiveButton(
                                        "Save",
                                        (dialog, which) -> {

                                            String updated =
                                                    editText.getText()
                                                            .toString()
                                                            .trim();

                                            if (!updated.isEmpty()) {

                                                ((ChatActivity) context)
                                                        .editMessage(
                                                                message.getMessageId(),
                                                                updated
                                                        );
                                            }
                                        })
                                .setNegativeButton(
                                        "Cancel",
                                        null
                                )
                                .show();
                    }

                    // DELETE

                    else if (title.equals("Delete")) {

                        ((ChatActivity) context)
                                .deleteMessage(
                                        message.getMessageId()
                                );
                    }

                    return true;
                });

                popupMenu.show();

                return true;
            });
        }

        // RECEIVED MESSAGE

        else {

            ReceivedViewHolder viewHolder =
                    (ReceivedViewHolder) holder;

            // REPLY PREVIEW

            if (message.getReplyMessage() != null
                    && !message.getReplyMessage().isEmpty()) {

                viewHolder.receivedReplyLayout
                        .setVisibility(View.VISIBLE);

                viewHolder.receivedReplyMessage
                        .setText(
                                message.getReplyMessage()
                        );

                if (message.getReplySender() != null
                        &&
                        message.getReplySender()
                                .equals(currentUserId)) {

                    viewHolder.receivedReplySender
                            .setText("You");

                } else {

                    viewHolder.receivedReplySender
                            .setText("Message");
                }

            } else {

                viewHolder.receivedReplyLayout
                        .setVisibility(View.GONE);
            }

            // TEXT

            if (message.getMessage() != null
                    && !message.getMessage().isEmpty()) {

                viewHolder.receivedMessage
                        .setVisibility(View.VISIBLE);

                String finalMessage =
                        toCamelCase(
                                message.getMessage()
                        );

                if (message.isEdited()) {

                    finalMessage =
                            finalMessage + " (edited)";
                }

                viewHolder.receivedMessage
                        .setText(finalMessage);

            } else {

                viewHolder.receivedMessage
                        .setVisibility(View.GONE);
            }

            // IMAGE

            if (message.getImageUrl() != null
                    && !message.getImageUrl().isEmpty()) {

                viewHolder.receivedImage
                        .setVisibility(View.VISIBLE);

                Glide.with(
                                viewHolder.itemView.getContext()
                        )
                        .load(message.getImageUrl())
                        .into(viewHolder.receivedImage);
                viewHolder.receivedImage.setOnClickListener(v -> {

                    Context context =
                            viewHolder.itemView.getContext();

                    Intent intent =
                            new Intent(
                                    context,
                                    ImageViewerActivity.class
                            );

                    intent.putExtra(
                            "imageUrl",
                            message.getImageUrl()
                    );

                    context.startActivity(intent);
                });

            } else {

                viewHolder.receivedImage
                        .setVisibility(View.GONE);
            }

            // LONG PRESS MENU FOR RECEIVED MESSAGE

            holder.itemView.setOnLongClickListener(v -> {

                Context context =
                        holder.itemView.getContext();

                Context wrapper =
                        new ContextThemeWrapper(
                                context,
                                R.style.DarkPopupMenu
                        );

                PopupMenu popupMenu =
                        new PopupMenu(
                                wrapper,
                                holder.itemView
                        );

                popupMenu.getMenu()
                        .add("Delete");

                popupMenu.setOnMenuItemClickListener(item -> {

                    String title =
                            item.getTitle()
                                    .toString();

                    if (title.equals("Delete")) {

                        ((ChatActivity) context)
                                .deleteMessage(
                                        message.getMessageId()
                                );
                    }

                    return true;
                });

                popupMenu.show();

                return true;
            });

            // TIME

            viewHolder.receivedTime.setText(time);
        }
    }

    @Override
    public int getItemCount() {

        return messageList.size();
    }

    // TIME FORMAT

    private String formatTime(long timestamp) {

        SimpleDateFormat sdf =
                new SimpleDateFormat(
                        "hh:mm a",
                        Locale.getDefault()
                );

        return sdf.format(
                new Date(timestamp)
        );
    }

    // CAMEL CASE

    private String toCamelCase(String input) {

        if (input == null || input.isEmpty()) {

            return input;
        }

        String[] words =
                input.toLowerCase()
                        .split(" ");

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

        return builder.toString()
                .trim();
    }

    // SENT VIEW HOLDER

    public static class SentViewHolder
            extends RecyclerView.ViewHolder {

        TextView sentMessage,
                sentTime,
                seenStatus,
                sentReplySender,
                sentReplyMessage;

        ImageView sentImage;
        LinearLayout sentReplyLayout;

        public SentViewHolder(
                @NonNull View itemView) {

            super(itemView);

            sentMessage =
                    itemView.findViewById(
                            R.id.sentMessage
                    );

            sentTime =
                    itemView.findViewById(
                            R.id.sentTime
                    );

            seenStatus =
                    itemView.findViewById(
                            R.id.seenStatus
                    );

            sentImage =
                    itemView.findViewById(
                            R.id.sentImage
                    );

            sentReplyLayout =
                    itemView.findViewById(
                            R.id.sentReplyLayout
                    );

            sentReplySender =
                    itemView.findViewById(
                            R.id.sentReplySender
                    );

            sentReplyMessage =
                    itemView.findViewById(
                            R.id.sentReplyMessage
                    );
        }
    }

    // RECEIVED VIEW HOLDER

    public static class ReceivedViewHolder
            extends RecyclerView.ViewHolder {

        TextView receivedMessage,
                receivedTime,
                receivedReplySender,
                receivedReplyMessage;

        ImageView receivedImage;

        LinearLayout receivedReplyLayout;

        public ReceivedViewHolder(
                @NonNull View itemView) {

            super(itemView);

            receivedMessage =
                    itemView.findViewById(
                            R.id.receivedMessage
                    );

            receivedTime =
                    itemView.findViewById(
                            R.id.receivedTime
                    );

            receivedImage =
                    itemView.findViewById(
                            R.id.receivedImage
                    );

            receivedReplyLayout =
                    itemView.findViewById(
                            R.id.receivedReplyLayout
                    );

            receivedReplySender =
                    itemView.findViewById(
                            R.id.receivedReplySender
                    );

            receivedReplyMessage =
                    itemView.findViewById(
                            R.id.receivedReplyMessage
                    );
        }
    }
}