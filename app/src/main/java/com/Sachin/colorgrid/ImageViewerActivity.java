package com.Sachin.colorgrid;

import android.app.DownloadManager;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

public class ImageViewerActivity extends AppCompatActivity {

    ImageView fullImage;

    ImageButton downloadBtn;

    String imageUrl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_viewer);

        fullImage = findViewById(R.id.fullImage);

        downloadBtn = findViewById(R.id.downloadBtn);

        imageUrl = getIntent().getStringExtra("imageUrl");

        // LOAD IMAGE
        Glide.with(this)
                .load(imageUrl)
                .into(fullImage);

        // DOWNLOAD IMAGE
        downloadBtn.setOnClickListener(v -> {

            DownloadManager.Request request =
                    new DownloadManager.Request(
                            Uri.parse(imageUrl)
                    );

            request.setNotificationVisibility(
                    DownloadManager.Request
                            .VISIBILITY_VISIBLE_NOTIFY_COMPLETED
            );

            request.setDestinationInExternalPublicDir(
                    Environment.DIRECTORY_DOWNLOADS,
                    "ColorGrid_" + System.currentTimeMillis() + ".jpg"
            );

            DownloadManager manager =
                    (DownloadManager)
                            getSystemService(Context.DOWNLOAD_SERVICE);

            manager.enqueue(request);

            Toast.makeText(
                    this,
                    "Downloading Image...",
                    Toast.LENGTH_SHORT
            ).show();
        });
    }
}