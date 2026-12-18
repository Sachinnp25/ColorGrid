package com.Sachin.colorgrid;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.ChildEventListener;
import com.vanniktech.emoji.EmojiPopup;

import java.util.ArrayList;

import it.xabaras.android.recyclerview.swipedecorator.RecyclerViewSwipeDecorator;

public class ChatActivity extends AppCompatActivity {

    RecyclerView chatRecyclerView;

    EditText messageEditText;

    ImageButton sendBtn,
            imageBtn,
            emojiBtn,
            closeReplyBtn,
            clearChatBtn;

    ImageView profileImage;

    TextView userName,
            userStatus,
            replySender,
            replyMessage;

    LinearLayout replyLayout;

    ArrayList<Message> messageList;

    MessageAdapter adapter;

    DatabaseReference chatRef,
            typingRef,
            receiverRef,
            receiverTypingRef,
            myUserRef,
            recentChatsRef;

    String senderUid,
            receiverUid,
            receiverName,
            chatRoomId;

    String replyingMessage = "";

    String replyingSender = "";
    String currentUserStatus = "Offline";

    ActivityResultLauncher<String> imagePickerLauncher;

    EmojiPopup emojiPopup;


    boolean shouldLock = false;
    boolean isExiting = false;
    boolean openingInternalActivity = false;
    public static ChatActivity instance;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        instance = this;

        setContentView(R.layout.activity_chat);

        senderUid =
                FirebaseAuth.getInstance()
                        .getUid();

        receiverUid =
                getIntent()
                        .getStringExtra("receiverUid");

        receiverName =
                getIntent()
                        .getStringExtra("receiverName");

        if (senderUid.compareTo(receiverUid) < 0) {

            chatRoomId =
                    senderUid + "_" + receiverUid;

        } else {

            chatRoomId =
                    receiverUid + "_" + senderUid;
        }

        // INIT VIEWS

        chatRecyclerView =
                findViewById(R.id.chatRecyclerView);

        messageEditText =
                findViewById(R.id.messageEditText);

        sendBtn =
                findViewById(R.id.sendBtn);

        imageBtn =
                findViewById(R.id.imageBtn);

        emojiBtn =
                findViewById(R.id.emojiBtn);

        profileImage =
                findViewById(R.id.profileImage);

        userName =
                findViewById(R.id.userName);

        userStatus =
                findViewById(R.id.userStatus);

        replyLayout =
                findViewById(R.id.replyLayout);

        replySender =
                findViewById(R.id.replySender);

        replyMessage =
                findViewById(R.id.replyMessage);

        closeReplyBtn =
                findViewById(R.id.closeReplyBtn);

        clearChatBtn =
                findViewById(R.id.clearChatBtn);

        userName.setText(receiverName);

        closeReplyBtn.setOnClickListener(v -> {

            replyLayout.setVisibility(View.GONE);

            replyingMessage = "";

            replyingSender = "";
        });

        emojiPopup =
                new EmojiPopup(
                        findViewById(android.R.id.content),
                        messageEditText
                );

        FirebaseDatabase database =
                FirebaseDatabase.getInstance();

        recentChatsRef =
                database.getReference("recentChats");

        myUserRef =
                database.getReference("users")
                        .child(senderUid);

        myUserRef.child("status")
                .setValue("Online");

        chatRef =
                database.getReference("chats")
                        .child(chatRoomId)
                        .child("messages");

        typingRef =
                database.getReference("typing")
                        .child(chatRoomId)
                        .child(senderUid);

        receiverRef =
                database.getReference("users")
                        .child(receiverUid);

        receiverTypingRef =
                database.getReference("typing")
                        .child(chatRoomId)
                        .child(receiverUid);

        messageList =
                new ArrayList<>();

        adapter =
                new MessageAdapter(
                        messageList,
                        senderUid
                );

        LinearLayoutManager manager =
                new LinearLayoutManager(this);

        manager.setStackFromEnd(true);

        chatRecyclerView.setLayoutManager(manager);

        chatRecyclerView.setAdapter(adapter);

        enableSwipeReply();

        loadMessages();

        loadReceiverStatus();

        loadTypingStatus();

        sendBtn.setOnClickListener(v -> {

            String text =
                    messageEditText.getText()
                            .toString()
                            .trim();

            if (!text.isEmpty()) {

                String messageId =
                        chatRef.push().getKey();

                Message message =
                        new Message(
                                messageId,
                                senderUid,
                                text,
                                "",
                                "",
                                false,
                                false,
                                System.currentTimeMillis()
                        );

                message.setReplyMessage(replyingMessage);

                message.setReplySender(replyingSender);

                chatRef.child(messageId)
                        .setValue(message);

                saveRecentChat(text);

                messageEditText.setText("");

                typingRef.setValue(false);

                replyLayout.setVisibility(View.GONE);

                replyingMessage = "";

                replyingSender = "";
            }
        });
        clearChatBtn.setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle("Clear Chat")
                    .setMessage(
                            "Clear chat only for you?"
                    )
                    .setPositiveButton(
                            "Clear",
                            (dialog, which) -> {

                                getSharedPreferences(
                                        "EchoPrefs",
                                        MODE_PRIVATE
                                )
                                        .edit()
                                        .putBoolean(
                                                "chat_cleared_" + chatRoomId,
                                                true

                                        )
                                        .apply();

                                messageList.clear();

                                adapter.notifyDataSetChanged();

                                Toast.makeText(
                                        this,
                                        "Chat Cleared",
                                        Toast.LENGTH_SHORT
                                ).show();
                            })
                    .setNegativeButton(
                            "Cancel",
                            null
                    )
                    .show();
        });

        messageEditText.addTextChangedListener(
                new TextWatcher() {

                    @Override
                    public void beforeTextChanged(
                            CharSequence s,
                            int start,
                            int count,
                            int after) {
                    }

                    @Override
                    public void onTextChanged(
                            CharSequence s,
                            int start,
                            int before,
                            int count) {

                        typingRef.setValue(
                                s.length() > 0
                        );
                    }

                    @Override
                    public void afterTextChanged(
                            Editable s) {
                    }
                });

        imagePickerLauncher =
                registerForActivityResult(
                        new ActivityResultContracts.GetContent(),
                        uri -> {

                            if (uri != null) {

                                Intent intent =
                                        new Intent(
                                                ChatActivity.this,
                                                PreviewImageActivity.class
                                        );

                                intent.putExtra(
                                        "imageUri",
                                        uri.toString()
                                );

                                intent.putExtra(
                                        "chatRoomId",
                                        chatRoomId
                                );
                                openingInternalActivity = true;
                                startActivity(intent);
                            }
                        });

        imageBtn.setOnClickListener(v -> {

            openingInternalActivity = true;

            imagePickerLauncher.launch("image/*");
        });

        emojiBtn.setOnClickListener(v -> {

            emojiPopup.toggle();
        });
    }
    private void saveRecentChat(String lastMessage) {

        long timestamp =
                System.currentTimeMillis();

        RecentChat senderChat =
                new RecentChat(
                        receiverUid,
                        receiverName,
                        lastMessage,
                        timestamp,
                        0,
                        true
                );

        recentChatsRef
                .child(senderUid)
                .child(receiverUid)
                .setValue(senderChat);

        RecentChat receiverChat =
                new RecentChat(
                        senderUid,
                        "User",
                        lastMessage,
                        timestamp,
                        1,
                        false
                );

        recentChatsRef
                .child(receiverUid)
                .child(senderUid)
                .setValue(receiverChat);
    }

    private void loadReceiverStatus() {

        receiverRef.addValueEventListener(
                new ValueEventListener() {

                    @Override
                    public void onDataChange(
                            @NonNull DataSnapshot snapshot) {

                        String status =
                                snapshot.child("status")
                                        .getValue(String.class);

                        if (status != null) {

                            currentUserStatus = status;
                            userStatus.setText(status);
                        }
                    }

                    @Override
                    public void onCancelled(
                            @NonNull DatabaseError error) {
                    }
                });
    }

    private void loadTypingStatus() {

        receiverTypingRef.addValueEventListener(
                new ValueEventListener() {

                    @Override
                    public void onDataChange(
                            @NonNull DataSnapshot snapshot) {

                        Boolean typing =
                                snapshot.getValue(Boolean.class);

                        if (typing != null && typing) {

                            userStatus.setText("Typing...");

                        } else {

                            userStatus.setText(currentUserStatus);
                        }
                    }

                    @Override
                    public void onCancelled(
                            @NonNull DatabaseError error) {
                    }
                });
    }

    private void loadMessages() {
        if (getSharedPreferences(
                "EchoPrefs",
                MODE_PRIVATE
        ).getBoolean(
                "chat_cleared_" + chatRoomId,
                false
        )) {

            messageList.clear();

            adapter.notifyDataSetChanged();

            return;
        }

        chatRef.addChildEventListener(
                new ChildEventListener() {

                    @Override
                    public void onChildAdded(
                            @NonNull DataSnapshot snapshot,
                            String previousChildName) {

                        Message message =
                                snapshot.getValue(
                                        Message.class
                                );

                        if (message == null) {
                            return;
                        }
                        getSharedPreferences(
                                "EchoPrefs",
                                MODE_PRIVATE
                        )
                                .edit()
                                .remove(
                                        "chat_cleared_" + chatRoomId
                                )
                                .apply();
                        messageList.add(message);

                        adapter.notifyItemInserted(
                                messageList.size() - 1
                        );

                        chatRecyclerView.scrollToPosition(
                                messageList.size() - 1
                        );

                        // SEEN STATUS

                        if (message.getSenderId() != null
                                &&
                                !message.getSenderId()
                                        .equals(senderUid)) {

                            snapshot.getRef()
                                    .child("seen")
                                    .setValue(true);
                        }
                    }

                    @Override
                    public void onChildChanged(
                            @NonNull DataSnapshot snapshot,
                            String previousChildName) {

                        Message updatedMessage =
                                snapshot.getValue(
                                        Message.class
                                );

                        if (updatedMessage == null) {
                            return;
                        }

                        for (int i = 0;
                             i < messageList.size();
                             i++) {

                            Message oldMessage =
                                    messageList.get(i);

                            if (oldMessage.getMessageId()
                                    .equals(
                                            updatedMessage.getMessageId()
                                    )) {

                                messageList.set(
                                        i,
                                        updatedMessage
                                );

                                adapter.notifyItemChanged(i);

                                break;
                            }
                        }
                    }

                    @Override
                    public void onChildRemoved(
                            @NonNull DataSnapshot snapshot) {

                        Message removedMessage =
                                snapshot.getValue(
                                        Message.class
                                );

                        if (removedMessage == null) {
                            return;
                        }

                        for (int i = 0;
                             i < messageList.size();
                             i++) {

                            if (messageList.get(i)
                                    .getMessageId()
                                    .equals(
                                            removedMessage.getMessageId()
                                    )) {

                                messageList.remove(i);

                                adapter.notifyItemRemoved(i);

                                break;
                            }
                        }
                    }

                    @Override
                    public void onChildMoved(
                            @NonNull DataSnapshot snapshot,
                            String previousChildName) {
                    }

                    @Override
                    public void onCancelled(
                            @NonNull DatabaseError error) {
                    }
                });
    }

    private String getReplyPreview(Message message) {

        if (message.getMessage() != null
                && !message.getMessage().isEmpty()) {

            return message.getMessage();
        }

        if (message.getImageUrl() != null
                && !message.getImageUrl().isEmpty()) {

            return "📷 Photo";
        }

        return "Message";
    }

    private void enableSwipeReply() {

        ItemTouchHelper.SimpleCallback simpleCallback =
                new ItemTouchHelper.SimpleCallback(
                        0,
                        ItemTouchHelper.RIGHT
                ) {

                    @Override
                    public boolean onMove(
                            @NonNull RecyclerView recyclerView,
                            @NonNull RecyclerView.ViewHolder viewHolder,
                            @NonNull RecyclerView.ViewHolder target) {

                        return false;
                    }

                    @Override
                    public void onSwiped(
                            @NonNull RecyclerView.ViewHolder viewHolder,
                            int direction) {

                        int position =
                                viewHolder.getAdapterPosition();

                        Message message =
                                messageList.get(position);

                        setReplyMessage(
                                getReplyPreview(message),
                                message.getSenderId()
                        );

                        adapter.notifyItemChanged(position);
                    }

                    @Override
                    public float getSwipeThreshold(
                            @NonNull RecyclerView.ViewHolder viewHolder) {

                        return 0.08f;
                    }

                    @Override
                    public float getSwipeEscapeVelocity(
                            float defaultValue) {

                        return 30f;
                    }

                    @Override
                    public float getSwipeVelocityThreshold(
                            float defaultValue) {

                        return 30f;
                    }

                    @Override
                    public void onChildDraw(
                            @NonNull android.graphics.Canvas c,
                            @NonNull RecyclerView recyclerView,
                            @NonNull RecyclerView.ViewHolder viewHolder,
                            float dX,
                            float dY,
                            int actionState,
                            boolean isCurrentlyActive) {

                        float limitedDX =
                                Math.min(dX, 180);

                        new RecyclerViewSwipeDecorator.Builder(
                                c,
                                recyclerView,
                                viewHolder,
                                limitedDX,
                                dY,
                                actionState,
                                isCurrentlyActive
                        )
                                .addSwipeRightBackgroundColor(
                                        Color.parseColor("#1F2C34")
                                )
                                .addSwipeRightActionIcon(
                                        android.R.drawable.ic_menu_revert
                                )
                                .create()
                                .decorate();

                        super.onChildDraw(
                                c,
                                recyclerView,
                                viewHolder,
                                limitedDX,
                                dY,
                                actionState,
                                isCurrentlyActive
                        );
                    }
                };

        new ItemTouchHelper(simpleCallback)
                .attachToRecyclerView(chatRecyclerView);
    }

    public void setReplyMessage(
            String message,
            String sender) {

        replyLayout.setVisibility(View.VISIBLE);

        replyMessage.setText(message);

        if (sender.equals(senderUid)) {

            replySender.setText("You");

        } else {

            replySender.setText(receiverName);
        }

        replyingMessage = message;

        replyingSender = sender;
    }

    public void editMessage(
            String messageId,
            String updatedMessage) {

        chatRef.child(messageId)
                .child("message")
                .setValue(updatedMessage);

        chatRef.child(messageId)
                .child("edited")
                .setValue(true);
    }

    @Override
    public void onBackPressed() {

        isExiting = true;

        shouldLock = false;

        getOnBackPressedDispatcher().onBackPressed();
    }
    public void deleteMessage(
            String messageId) {

        if (messageId == null) {
            return;
        }

        // DELETE FOR BOTH USERS

        chatRef.child(messageId)
                .removeValue()
                .addOnSuccessListener(unused -> {

                    Toast.makeText(
                            ChatActivity.this,
                            "Message deleted",
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (myUserRef != null) {

            myUserRef.child("status")
                    .setValue("Online");
        }

        if (openingInternalActivity) {

            openingInternalActivity = false;

            return;
        }

        if (shouldLock) {

            shouldLock = false;

            Intent intent =
                    new Intent(
                            ChatActivity.this,
                            MainActivity.class
                    );

            startActivity(intent);
            finish();
        }
    }


    @Override
    protected void onPause() {
        super.onPause();

        if (!openingInternalActivity
                && !isExiting) {

            shouldLock = true;
        }

        if (myUserRef != null) {

            myUserRef.child("status")
                    .setValue("Offline");
        }

        if (typingRef != null) {

            typingRef.setValue(false);
        }
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (typingRef != null) {

            typingRef.setValue(false);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (typingRef != null) {

            typingRef.setValue(false);
        }

    }
}