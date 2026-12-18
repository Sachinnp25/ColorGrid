package com.Sachin.colorgrid;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class PreviewImageActivity extends AppCompatActivity {

    ImageView previewImage;

    ImageButton backBtn, sendImageBtn;

    EditText captionBox;

    Uri imageUri;

    DatabaseReference chatRef;

    String currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_preview_image);
        setFinishOnTouchOutside(false);

        // UI
        previewImage = findViewById(R.id.previewImage);

        backBtn = findViewById(R.id.backBtn);

        sendImageBtn = findViewById(R.id.sendImageBtn);

        captionBox = findViewById(R.id.captionBox);

        // IMAGE URI
        String uriString =
                getIntent().getStringExtra("imageUri");

        imageUri = Uri.parse(uriString);

        // CURRENT USER
        currentUser =
                FirebaseAuth.getInstance()
                        .getCurrentUser()
                        .getUid();

        // FIREBASE
        String chatRoomId =
                getIntent().getStringExtra("chatRoomId");

        FirebaseDatabase database =
                FirebaseDatabase.getInstance();

        chatRef =
                database.getReference("chats")
                        .child(chatRoomId)
                        .child("messages");

        // SHOW IMAGE
        Glide.with(this)
                .load(imageUri)
                .into(previewImage);

        // BACK BUTTON
        backBtn.setOnClickListener(v -> finish());

        // SEND IMAGE
        sendImageBtn.setOnClickListener(v -> {

            uploadImageToCloudinary();

        });
    }

    // ☁️ UPLOAD IMAGE
    private void uploadImageToCloudinary() {

        Toast.makeText(
                this,
                "Uploading Image...",
                Toast.LENGTH_SHORT
        ).show();

        try {

            InputStream inputStream =
                    getContentResolver()
                            .openInputStream(imageUri);

            ByteArrayOutputStream buffer =
                    new ByteArrayOutputStream();

            int nRead;

            byte[] data = new byte[16384];

            while ((nRead = inputStream.read(data, 0, data.length)) != -1) {

                buffer.write(data, 0, nRead);
            }

            buffer.flush();

            byte[] imageBytes = buffer.toByteArray();

            String url =
                    "https://api.cloudinary.com/v1_1/dseyeljbm/image/upload";

            VolleyMultipartRequest request =
                    new VolleyMultipartRequest(
                            Request.Method.POST,
                            url,

                            response -> {

                                try {

                                    String result =
                                            new String(response.data);

                                    JSONObject jsonObject =
                                            new JSONObject(result);

                                    String imageUrl =
                                            jsonObject.getString("secure_url");

                                    // CAPTION
                                    String caption =
                                            captionBox.getText()
                                                    .toString()
                                                    .trim();

                                    // SAVE TO FIREBASE
                                    String messageId =
                                            chatRef.push().getKey();

                                    Message msg =
                                            new Message(
                                                    messageId,
                                                    currentUser,
                                                    caption,
                                                    imageUrl,
                                                    "",
                                                    false,
                                                    false,
                                                    System.currentTimeMillis()
                                            );

                                    chatRef.child(messageId)
                                            .setValue(msg);

                                    Toast.makeText(
                                            this,
                                            "Image Sent",
                                            Toast.LENGTH_SHORT
                                    ).show();

                                    finish();

                                } catch (Exception e) {

                                    Toast.makeText(
                                            this,
                                            e.getMessage(),
                                            Toast.LENGTH_SHORT
                                    ).show();
                                }
                            },

                            error -> Toast.makeText(
                                    this,
                                    error.toString(),
                                    Toast.LENGTH_SHORT
                            ).show()) {

                        @Override
                        protected java.util.Map<String, String> getParams() {

                            java.util.Map<String, String> params =
                                    new java.util.HashMap<>();

                            params.put(
                                    "upload_preset",
                                    "chat_images"
                            );

                            return params;
                        }
                        @Override
                        protected java.util.Map<String, DataPart> getByteData() {

                            java.util.Map<String, DataPart> params =
                                    new java.util.HashMap<>();

                            params.put(
                                    "file",
                                    new DataPart(
                                            "chat.jpg",
                                            imageBytes,
                                            "image/jpeg"
                                    )
                            );

                            return params;
                        }

                    };

            RequestQueue queue =
                    Volley.newRequestQueue(this);

            queue.add(request);

        } catch (IOException e) {

            Toast.makeText(
                    this,
                    e.getMessage(),
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
    @Override
    protected void onPause() {
        super.onPause();

        ChatActivity activity =
                ChatActivity.instance;

        if (activity != null) {

            activity.openingInternalActivity = true;
        }
    }
}