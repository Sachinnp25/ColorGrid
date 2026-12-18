package com.Sachin.colorgrid;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class MyFirebaseMessagingService
        extends FirebaseMessagingService {

    private static final String CHANNEL_ID =
            "chat_notifications";

    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);

        // OPTIONAL:
        // save token to firebase users node
    }

    @Override
    public void onMessageReceived(
            @NonNull RemoteMessage remoteMessage) {

        super.onMessageReceived(remoteMessage);

        String title = "New Message";

        String body = "You received a message";

        if (remoteMessage.getNotification() != null) {

            title =
                    remoteMessage
                            .getNotification()
                            .getTitle();

            body =
                    remoteMessage
                            .getNotification()
                            .getBody();
        }

        showNotification(title, body);
    }

    private void showNotification(
            String title,
            String message) {

        NotificationManager manager =
                (NotificationManager)
                        getSystemService(
                                Context.NOTIFICATION_SERVICE
                        );

        // CHANNEL
        if (Build.VERSION.SDK_INT >=
                Build.VERSION_CODES.O) {

            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            "Chat Notifications",
                            NotificationManager
                                    .IMPORTANCE_HIGH
                    );

            manager.createNotificationChannel(
                    channel
            );
        }

        Intent intent =
                new Intent(
                        this,
                        ChatsActivity.class
                );

        intent.addFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP
        );

        PendingIntent pendingIntent =
                PendingIntent.getActivity(
                        this,
                        0,
                        intent,
                        PendingIntent.FLAG_IMMUTABLE |
                                PendingIntent.FLAG_UPDATE_CURRENT
                );

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(
                        this,
                        CHANNEL_ID
                )
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentTitle(title)
                        .setContentText(message)
                        .setAutoCancel(true)
                        .setPriority(
                                NotificationCompat.PRIORITY_HIGH
                        )
                        .setContentIntent(pendingIntent);

        manager.notify(
                (int) System.currentTimeMillis(),
                builder.build()
        );
    }
}